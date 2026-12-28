package com.mikasa.engine

import com.mikasa.music.BuildConfig

import android.app.Activity
import android.content.Context as AndroidContext
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
data class GitHubReleaseResponse(
    @SerialName("tag_name") val tagName: String,
    @SerialName("body") val body: String? = null,
    @SerialName("assets") val assets: List<GitHubReleaseAsset> = emptyList(),
)

@Serializable
data class GitHubReleaseAsset(
    @SerialName("name") val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
)

data class UpdateInfo(
    val latestVersion: String,
    val downloadUrl: String,
    val changelogLine: String,
)

sealed interface UpdateModalState {
    data object Hidden : UpdateModalState

    data class Available(
        val updateInfo: UpdateInfo,
    ) : UpdateModalState

    data class Downloading(
        val updateInfo: UpdateInfo,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateModalState

    data class ReadyToInstall(
        val updateInfo: UpdateInfo,
        val apkFile: File,
        val needsInstallPermission: Boolean,
    ) : UpdateModalState

    data class Error(
        val updateInfo: UpdateInfo,
        val message: String,
    ) : UpdateModalState
}

object UpdateChecker {
    private const val DEFAULT_OWNER = "santoshkumarvvv"
    private const val DEFAULT_REPO = "music-engine"
    private const val FALLBACK_CHANGELOG = "Includes playback fixes, stability improvements, and performance updates."

    @Volatile
    private var isChecking = false

    private val updaterScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var downloadJob: Job? = null

    private val _modalState = MutableStateFlow<UpdateModalState>(UpdateModalState.Hidden)
    val modalState: StateFlow<UpdateModalState> = _modalState.asStateFlow()

    private val jsonClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }
    }

    private val downloadHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun checkForUpdate(
        owner: String,
        repo: String,
        currentSavedVersion: String,
    ): UpdateInfo? = withContext(Dispatchers.IO) {
        val release: GitHubReleaseResponse = jsonClient.get(
            "https://api.github.com/repos/$owner/$repo/releases/latest"
        ) {
            header(HttpHeaders.Accept, "application/vnd.github+json")
            header(HttpHeaders.UserAgent, "Mikasa-Music-Updater")
        }.body()

        val normalizedLatest = release.tagName.removePrefix("v").trim()
        val normalizedCurrent = currentSavedVersion.removePrefix("v").trim()
        if (!isNewerVersion(normalizedLatest, normalizedCurrent)) {
            return@withContext null
        }

        val apkAsset = release.assets.firstOrNull {
            it.name.equals("app-release.apk", ignoreCase = true) ||
                it.name.endsWith(".apk", ignoreCase = true)
        } ?: return@withContext null

        UpdateInfo(
            latestVersion = normalizedLatest,
            downloadUrl = apkAsset.browserDownloadUrl,
            changelogLine = extractSingleLineChangelog(release.body),
        )
    }

    private fun extractSingleLineChangelog(body: String?): String {
        val candidate = body
            ?.lineSequence()
            ?.map { it.trim() }
            ?.map { it.removePrefix("-").removePrefix("*").removePrefix("#").trim() }
            ?.firstOrNull { line ->
                line.isNotBlank() &&
                    !line.startsWith("http://", ignoreCase = true) &&
                    !line.startsWith("https://", ignoreCase = true) &&
                    !line.startsWith("Direct APK", ignoreCase = true) &&
                    !line.startsWith("Mikasa Release", ignoreCase = true)
            }
        return candidate?.takeIf { it.isNotBlank() } ?: FALLBACK_CHANGELOG
    }

    fun startDownload(context: AndroidContext) {
        val current = _modalState.value
        val updateInfo = when (current) {
            is UpdateModalState.Available -> current.updateInfo
            is UpdateModalState.Error -> current.updateInfo
            else -> return
        }
        if (downloadJob?.isActive == true) return

        val appContext = context.applicationContext
        _modalState.value = UpdateModalState.Downloading(
            updateInfo = updateInfo,
            progressPercent = 0,
            downloadedBytes = 0L,
            totalBytes = -1L,
        )

        downloadJob = updaterScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val updatesDir = File(appContext.cacheDir, "updates").apply { mkdirs() }
                    val partFile = File(updatesDir, "app-release.apk.part")
                    val targetFile = File(updatesDir, "app-release.apk")
                    if (partFile.exists()) partFile.delete()
                    if (targetFile.exists()) targetFile.delete()

                    val request = Request.Builder()
                        .url(updateInfo.downloadUrl)
                        .header("User-Agent", "Mikasa-Music-Updater")
                        .build()

                    downloadHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            error("HTTP ${response.code}")
                        }
                        val body = response.body ?: error("Empty download response")
                        val totalBytes = body.contentLength()
                        var downloaded = 0L
                        var lastReportedPercent = -1

                        body.byteStream().use { input ->
                            FileOutputStream(partFile).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    downloaded += read
                                    val pct = if (totalBytes > 0L) {
                                        ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                    } else {
                                        0
                                    }
                                    if (pct != lastReportedPercent) {
                                        lastReportedPercent = pct
                                        _modalState.value = UpdateModalState.Downloading(
                                            updateInfo = updateInfo,
                                            progressPercent = pct,
                                            downloadedBytes = downloaded,
                                            totalBytes = totalBytes,
                                        )
                                    }
                                }
                                output.flush()
                            }
                        }

                        if (!partFile.renameTo(targetFile)) {
                            partFile.copyTo(targetFile, overwrite = true)
                            partFile.delete()
                        }
                        targetFile
                    }
                }
            }

            result.onSuccess { targetFile ->
                val needsPerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !appContext.packageManager.canRequestPackageInstalls()
                _modalState.value = UpdateModalState.ReadyToInstall(
                    updateInfo = updateInfo,
                    apkFile = targetFile,
                    needsInstallPermission = needsPerm,
                )
                installApkInstant(appContext, targetFile)
            }.onFailure { error ->
                _modalState.value = UpdateModalState.Error(
                    updateInfo = updateInfo,
                    message = error.message ?: "Download failed",
                )
            }
        }
    }

    fun installPendingApk(context: AndroidContext) {
        val current = _modalState.value as? UpdateModalState.ReadyToInstall ?: return
        if (!current.apkFile.exists()) {
            _modalState.value = UpdateModalState.Available(current.updateInfo)
            startDownload(context)
            return
        }
        installApkInstant(context, current.apkFile)
    }

    fun onHostResume(context: AndroidContext) {
        val current = _modalState.value as? UpdateModalState.ReadyToInstall ?: return
        if (!current.needsInstallPermission) return
        val canInstall = Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
        if (canInstall && current.apkFile.exists()) {
            _modalState.value = current.copy(needsInstallPermission = false)
            installApkInstant(context, current.apkFile)
        }
    }

    fun installApkInstant(context: AndroidContext, apkFile: File) {
        val appContext = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            val permissionIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(permissionIntent)
            return
        }

        val apkUri: Uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            apkFile,
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(installIntent)
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = current.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    fun checkOnLaunch(
        context: AndroidContext,
        owner: String = DEFAULT_OWNER,
        repo: String = DEFAULT_REPO,
        currentSavedVersion: String = BuildConfig.VERSION_NAME,
        showUpToDateToast: Boolean = false,
    ) {
        val activity = context.findActivity() ?: return
        if (activity.isFinishing || activity.isDestroyed || isChecking) return
        if (_modalState.value !is UpdateModalState.Hidden) return
        isChecking = true

        val scope = (activity as? LifecycleOwner)?.lifecycleScope
            ?: CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        scope.launch {
            try {
                val updateInfo = runCatching {
                    checkForUpdate(
                        owner = owner,
                        repo = repo,
                        currentSavedVersion = currentSavedVersion,
                    )
                }.getOrNull()

                if (activity.isFinishing || activity.isDestroyed) return@launch

                if (updateInfo != null) {
                    if (_modalState.value is UpdateModalState.Hidden) {
                        _modalState.value = UpdateModalState.Available(updateInfo)
                    }
                } else if (showUpToDateToast) {
                    val currentClean = currentSavedVersion.removePrefix("v").trim()
                    Toast.makeText(
                        activity,
                        "Mikasa is up to date (v$currentClean)",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            } finally {
                isChecking = false
            }
        }
    }

    private tailrec fun AndroidContext.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
