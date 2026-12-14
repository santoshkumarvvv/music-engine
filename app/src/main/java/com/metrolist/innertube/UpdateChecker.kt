package com.metrolist.innertube

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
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
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.URI
import java.util.Locale
import java.util.concurrent.TimeUnit

@Serializable
data class GitHubReleaseResponse(
    @SerialName("tag_name") val tagName: String,
    @SerialName("assets") val assets: List<GitHubReleaseAsset> = emptyList(),
)

@Serializable
data class GitHubReleaseAsset(
    @SerialName("name") val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    @SerialName("size") val size: Long = 0L,
)

data class UpdateInfo(
    val latestVersion: String,
    val downloadUrl: String,
    val sizeBytes: Long = 0L,
) {
    val sizeMegabytesLabel: String
        get() = if (sizeBytes > 0L) {
            String.format(Locale.US, "%.1f MB", sizeBytes.toDouble() / (1024.0 * 1024.0))
        } else {
            ""
        }
}

sealed interface InAppUpdateState {
    data object Hidden : InAppUpdateState

    data class Downloading(
        val info: UpdateInfo,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : InAppUpdateState

    data class ReadyToInstall(
        val info: UpdateInfo,
        val apkFile: File,
    ) : InAppUpdateState

    data class Installing(
        val info: UpdateInfo,
    ) : InAppUpdateState

    data class Error(
        val info: UpdateInfo,
        val message: String,
    ) : InAppUpdateState
}

/**
 * Periodic WorkManager worker that checks GitHub latest release every 6 hours in the background
 * and persists any newer version so the in-app popup card displays immediately without
 * DownloadManager, notification shade, browser, or external file manager.
 */
class UpdateCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            UpdateChecker.checkInBackgroundAndPersist(applicationContext)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(UpdateChecker.TAG, "Background 6h update check failed: ${e.message}")
            Result.retry()
        }
    }
}

/**
 * Handles in-app PackageInstaller session callbacks (launching the confirmation sheet directly
 * from the active app context) and cleanly restarts Mikasa on the new version upon
 * ACTION_MY_PACKAGE_REPLACED.
 */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                UpdateChecker.onPackageReplaced(context.applicationContext)
            }
            UpdateChecker.ACTION_INSTALL_STATUS -> {
                val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
                when (status) {
                    PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                        val confirmIntent = extractConfirmIntent(intent)
                        if (confirmIntent != null) {
                            UpdateChecker.launchConfirmationInApp(context, confirmIntent)
                        } else {
                            UpdateChecker.onInstallFailed("Unable to launch in-app installer confirmation.")
                        }
                    }
                    PackageInstaller.STATUS_SUCCESS -> {
                        UpdateChecker.onInstallSucceeded(context.applicationContext)
                    }
                    PackageInstaller.STATUS_FAILURE_ABORTED -> {
                        UpdateChecker.onInstallAborted(context.applicationContext)
                    }
                    else -> {
                        val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                            ?: "Installation failed (code $status)."
                        UpdateChecker.onInstallFailed(msg)
                    }
                }
            }
        }
    }

    private fun extractConfirmIntent(intent: Intent): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
    }
}

object UpdateChecker {
    internal const val TAG = "UpdateChecker"
    const val REPO_OWNER = "santoshkumarvvv"
    const val REPO_NAME = "music-engine"
    const val ACTION_INSTALL_STATUS = "com.metrolist.innertube.action.IN_APP_UPDATE_INSTALL_STATUS"

    private const val PERIODIC_WORK_NAME = "mikasa_in_app_update_check_6h"
    private const val CHECK_INTERVAL_HOURS = 6L
    private const val PREFS_NAME = "mikasa_in_app_updater"
    private const val KEY_PENDING_VERSION = "pending_version"
    private const val KEY_PENDING_URL = "pending_url"
    private const val KEY_PENDING_SIZE = "pending_size"
    private const val KEY_RESTART_PENDING = "restart_after_install"
    private const val MAX_REDIRECTS = 5
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val BUFFER_SIZE_BYTES = 16 * 1024

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val jsonClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                },
            )
        }
    }

    private val _updateState = MutableStateFlow<InAppUpdateState>(InAppUpdateState.Hidden)
    val updateState: StateFlow<InAppUpdateState> = _updateState.asStateFlow()

    @Volatile
    private var foregroundActivityRef: WeakReference<Activity>? = null
    private var checkJob: Job? = null
    private var downloadJob: Job? = null
    private var activeUpdateInfo: UpdateInfo? = null

    fun attachActivity(activity: Activity) {
        foregroundActivityRef = WeakReference(activity)
    }

    fun detachActivity(activity: Activity) {
        if (foregroundActivityRef?.get() === activity) {
            foregroundActivityRef = null
        }
    }

    fun schedulePeriodicCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
            CHECK_INTERVAL_HOURS,
            TimeUnit.HOURS,
        )
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun checkOnAppStart(
        context: Context,
        owner: String = REPO_OWNER,
        repo: String = REPO_NAME,
        currentVersion: String = BuildConfig.VERSION_NAME,
    ) {
        val appCtx = context.applicationContext
        schedulePeriodicCheck(appCtx)
        cleanupOutdatedApks(appCtx, currentVersion)

        // Immediately surface any update already discovered by the 6-hour WorkManager background check
        val persisted = readPersistedUpdate(appCtx)
        if (persisted != null) {
            if (isNewerVersion(persisted.latestVersion, currentVersion)) {
                surfaceUpdateAndDownload(appCtx, persisted)
            } else {
                clearPersistedUpdate(appCtx)
            }
        }

        if (checkJob?.isActive == true) return
        checkJob = scope.launch {
            try {
                val remote = checkForUpdate(owner, repo, currentVersion)
                if (remote != null) {
                    persistUpdate(appCtx, remote)
                    surfaceUpdateAndDownload(appCtx, remote)
                } else {
                    clearPersistedUpdate(appCtx)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "App-start update check failed: ${e.message}")
            }
        }
    }

    internal suspend fun checkInBackgroundAndPersist(
        context: Context,
        owner: String = REPO_OWNER,
        repo: String = REPO_NAME,
        currentVersion: String = BuildConfig.VERSION_NAME,
    ) {
        val remote = checkForUpdate(owner, repo, currentVersion)
        if (remote != null) {
            persistUpdate(context, remote)
            if (foregroundActivityRef?.get() != null) {
                withContext(Dispatchers.Main.immediate) {
                    surfaceUpdateAndDownload(context.applicationContext, remote)
                }
            }
        } else {
            clearPersistedUpdate(context)
        }
    }

    suspend fun checkForUpdate(
        owner: String = REPO_OWNER,
        repo: String = REPO_NAME,
        currentSavedVersion: String = BuildConfig.VERSION_NAME,
    ): UpdateInfo? = withContext(Dispatchers.IO) {
        val release: GitHubReleaseResponse = jsonClient.get(
            "https://api.github.com/repos/$owner/$repo/releases/latest",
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
            sizeBytes = apkAsset.size,
        )
    }

    fun retryDownload(context: Context) {
        val info = activeUpdateInfo ?: readPersistedUpdate(context.applicationContext) ?: return
        startInAppDownload(context.applicationContext, info, forceRedownload = true)
    }

    fun dismissPopup() {
        if (_updateState.value is InAppUpdateState.Installing) return
        downloadJob?.cancel()
        downloadJob = null
        _updateState.value = InAppUpdateState.Hidden
    }

    private fun surfaceUpdateAndDownload(appCtx: Context, info: UpdateInfo) {
        activeUpdateInfo = info
        val targetApk = getTargetApkFile(appCtx, info.latestVersion)
        val hasCompleteApk = targetApk.exists() &&
            targetApk.length() > 0L &&
            (info.sizeBytes <= 0L || targetApk.length() == info.sizeBytes)

        if (hasCompleteApk) {
            _updateState.value = InAppUpdateState.ReadyToInstall(
                info = info.copy(sizeBytes = targetApk.length()),
                apkFile = targetApk,
            )
            return
        }

        val current = _updateState.value
        if (current is InAppUpdateState.Downloading && current.info.latestVersion == info.latestVersion) {
            return
        }
        startInAppDownload(appCtx, info, forceRedownload = false)
    }

    fun startInAppDownload(
        context: Context,
        info: UpdateInfo,
        forceRedownload: Boolean = false,
    ) {
        val appCtx = context.applicationContext
        activeUpdateInfo = info
        downloadJob?.cancel()
        downloadJob = scope.launch {
            val targetFile = getTargetApkFile(appCtx, info.latestVersion)
            val partFile = File(targetFile.parentFile, "${targetFile.name}.part")
            if (!forceRedownload && targetFile.exists() && targetFile.length() > 0L &&
                (info.sizeBytes <= 0L || targetFile.length() == info.sizeBytes)
            ) {
                _updateState.value = InAppUpdateState.ReadyToInstall(
                    info = info.copy(sizeBytes = targetFile.length()),
                    apkFile = targetFile,
                )
                return@launch
            }

            _updateState.value = InAppUpdateState.Downloading(
                info = info,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = info.sizeBytes,
            )

            try {
                val finalSize = withContext(Dispatchers.IO) {
                    if (partFile.exists()) partFile.delete()
                    if (targetFile.exists()) targetFile.delete()
                    streamApkToFile(
                        downloadUrl = info.downloadUrl,
                        destination = partFile,
                        expectedSizeBytes = info.sizeBytes,
                    ) { downloaded, total ->
                        val effectiveTotal = if (total > 0L) total else info.sizeBytes
                        val fraction = if (effectiveTotal > 0L) {
                            (downloaded.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        _updateState.value = InAppUpdateState.Downloading(
                            info = if (effectiveTotal > 0L && info.sizeBytes <= 0L) {
                                info.copy(sizeBytes = effectiveTotal)
                            } else {
                                info
                            },
                            progress = fraction,
                            downloadedBytes = downloaded,
                            totalBytes = effectiveTotal,
                        )
                    }
                    if (!partFile.exists() || partFile.length() <= 0L) {
                        throw IllegalStateException("Downloaded APK is empty.")
                    }
                    if (!partFile.renameTo(targetFile)) {
                        partFile.copyTo(targetFile, overwrite = true)
                        partFile.delete()
                    }
                    targetFile.length()
                }
                val resolvedInfo = info.copy(sizeBytes = finalSize)
                activeUpdateInfo = resolvedInfo
                persistUpdate(appCtx, resolvedInfo)
                _updateState.value = InAppUpdateState.ReadyToInstall(
                    info = resolvedInfo,
                    apkFile = targetFile,
                )
            } catch (e: CancellationException) {
                if (partFile.exists()) partFile.delete()
                throw e
            } catch (e: Exception) {
                if (partFile.exists()) partFile.delete()
                Log.e(TAG, "In-app APK download failed: ${e.message}", e)
                _updateState.value = InAppUpdateState.Error(
                    info = info,
                    message = e.message?.takeIf { it.isNotBlank() } ?: "Download failed. Tap Retry to try again.",
                )
            }
        }
    }

    private fun streamApkToFile(
        downloadUrl: String,
        destination: File,
        expectedSizeBytes: Long,
        onProgress: (downloaded: Long, total: Long) -> Unit,
    ) {
        var currentUrl = downloadUrl
        var redirects = 0
        var connection: HttpURLConnection? = null
        try {
            while (true) {
                val conn = (URI(currentUrl).toURL().openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("User-Agent", "Mikasa-Music-Updater")
                    setRequestProperty("Accept", "application/octet-stream")
                }
                val code = conn.responseCode
                if (code in setOf(
                        HttpURLConnection.HTTP_MOVED_PERM,
                        HttpURLConnection.HTTP_MOVED_TEMP,
                        HttpURLConnection.HTTP_SEE_OTHER,
                        307,
                        308,
                    )
                ) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank() || redirects >= MAX_REDIRECTS) {
                        throw IllegalStateException("Too many redirects while downloading update.")
                    }
                    currentUrl = URI(currentUrl).resolve(location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) {
                    conn.disconnect()
                    throw IllegalStateException("Server returned HTTP $code.")
                }
                connection = conn
                break
            }

            val activeConn = connection ?: throw IllegalStateException("Connection failed.")
            val headerLength = activeConn.contentLengthLong
            val totalBytes = when {
                headerLength > 0L -> headerLength
                expectedSizeBytes > 0L -> expectedSizeBytes
                else -> -1L
            }

            activeConn.inputStream.use { input ->
                FileOutputStream(destination).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE_BYTES)
                    var downloaded = 0L
                    var lastReportedBytes = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (downloaded - lastReportedBytes >= 65_536L ||
                            (totalBytes > 0L && downloaded >= totalBytes)
                        ) {
                            lastReportedBytes = downloaded
                            onProgress(downloaded, totalBytes)
                        }
                    }
                    output.flush()
                    onProgress(downloaded, totalBytes)
                }
            }
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Launches the Android PackageInstaller session directly from within Mikasa's app context
     * (no DownloadManager, no notification shade, no browser, no external file manager).
     * After installation completes, ACTION_MY_PACKAGE_REPLACED cleanly restarts Mikasa on the new version.
     */
    fun installDownloadedApk(context: Context) {
        val state = _updateState.value as? InAppUpdateState.ReadyToInstall ?: return
        val apkFile = state.apkFile
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            _updateState.value = InAppUpdateState.Error(state.info, "Downloaded file missing. Tap Retry.")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permissionIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            )
            val hostActivity = (context as? Activity) ?: foregroundActivityRef?.get()
            if (hostActivity != null && !hostActivity.isFinishing) {
                hostActivity.startActivity(permissionIntent)
            } else {
                permissionIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(permissionIntent)
            }
            return
        }

        val appCtx = context.applicationContext
        markRestartPending(appCtx, true)
        _updateState.value = InAppUpdateState.Installing(state.info)

        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    commitPackageInstallerSession(appCtx, apkFile)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "PackageInstaller session failed, falling back to in-context installer: ${e.message}")
                val fallbackLaunched = launchInContextFileProviderInstall(context, apkFile)
                if (!fallbackLaunched) {
                    markRestartPending(appCtx, false)
                    _updateState.value = InAppUpdateState.Error(
                        info = state.info,
                        message = e.message?.takeIf { it.isNotBlank() } ?: "Could not launch installer.",
                    )
                }
            }
        }
    }

    private fun commitPackageInstallerSession(appCtx: Context, apkFile: File) {
        val packageInstaller = appCtx.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(appCtx.packageName)
            setSize(apkFile.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }
        val sessionId = packageInstaller.createSession(params)
        var session: PackageInstaller.Session? = null
        try {
            session = packageInstaller.openSession(sessionId)
            FileInputStream(apkFile).use { input ->
                session.openWrite("mikasa_update.apk", 0L, apkFile.length()).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE_BYTES)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                    }
                    session.fsync(output)
                }
            }

            val callbackIntent = Intent(appCtx, UpdateInstallReceiver::class.java).apply {
                action = ACTION_INSTALL_STATUS
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_MUTABLE
                } else {
                    0
                }
            val pendingIntent = PendingIntent.getBroadcast(
                appCtx,
                sessionId,
                callbackIntent,
                flags,
            )
            session.commit(pendingIntent.intentSender)
        } catch (e: Exception) {
            runCatching { session?.abandon() }
            throw e
        } finally {
            runCatching { session?.close() }
        }
    }

    private fun launchInContextFileProviderInstall(context: Context, apkFile: File): Boolean {
        return runCatching {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.FileProvider",
                apkFile,
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val hostActivity = (context as? Activity) ?: foregroundActivityRef?.get()
            if (hostActivity != null && !hostActivity.isFinishing) {
                hostActivity.startActivity(installIntent)
            } else {
                installIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(installIntent)
            }
            true
        }.getOrDefault(false)
    }

    internal fun launchConfirmationInApp(context: Context, confirmIntent: Intent) {
        val hostActivity = foregroundActivityRef?.get()
        if (hostActivity != null && !hostActivity.isFinishing && !hostActivity.isDestroyed) {
            hostActivity.runOnUiThread {
                runCatching {
                    hostActivity.startActivity(confirmIntent)
                }.onFailure { err ->
                    onInstallFailed(err.message ?: "Failed to open installer confirmation.")
                }
            }
        } else {
            runCatching {
                confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(confirmIntent)
            }.onFailure { err ->
                onInstallFailed(err.message ?: "Failed to open installer confirmation.")
            }
        }
    }

    internal fun onInstallSucceeded(appCtx: Context) {
        clearPersistedUpdate(appCtx)
        markRestartPending(appCtx, false)
        getUpdateDirectory(appCtx).listFiles()?.forEach { it.delete() }
        _updateState.value = InAppUpdateState.Hidden
        relaunchAppClean(appCtx)
    }

    internal fun onInstallAborted(appCtx: Context) {
        markRestartPending(appCtx, false)
        val info = activeUpdateInfo ?: readPersistedUpdate(appCtx)
        if (info != null) {
            val apk = getTargetApkFile(appCtx, info.latestVersion)
            if (apk.exists() && apk.length() > 0L) {
                _updateState.value = InAppUpdateState.ReadyToInstall(info, apk)
                return
            }
        }
        _updateState.value = InAppUpdateState.Hidden
    }

    internal fun onInstallFailed(message: String) {
        val info = activeUpdateInfo
        if (info != null) {
            _updateState.value = InAppUpdateState.Error(info, message)
        } else {
            _updateState.value = InAppUpdateState.Hidden
        }
    }

    internal fun onPackageReplaced(appCtx: Context) {
        val shouldRestart = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_RESTART_PENDING, false)
        clearPersistedUpdate(appCtx)
        markRestartPending(appCtx, false)
        getUpdateDirectory(appCtx).listFiles()?.forEach { it.delete() }
        if (shouldRestart) {
            relaunchAppClean(appCtx)
        }
    }

    private fun relaunchAppClean(appCtx: Context) {
        val launchIntent = appCtx.packageManager.getLaunchIntentForPackage(appCtx.packageName) ?: return
        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP,
        )
        runCatching { appCtx.startActivity(launchIntent) }
    }

    private fun getUpdateDirectory(appCtx: Context): File =
        File(appCtx.getExternalFilesDir(null), "update").apply { mkdirs() }

    private fun getTargetApkFile(appCtx: Context, version: String): File =
        File(getUpdateDirectory(appCtx), "mikasa-$version.apk")

    private fun cleanupOutdatedApks(appCtx: Context, currentVersion: String) {
        getUpdateDirectory(appCtx).listFiles()?.forEach { file ->
            if (file.name.endsWith(".part")) {
                file.delete()
                return@forEach
            }
            val version = Regex("^mikasa-(.+?)\\.apk$").find(file.name)?.groupValues?.getOrNull(1)
            if (version != null && !isNewerVersion(version, currentVersion)) {
                file.delete()
            }
        }
    }

    private fun persistUpdate(appCtx: Context, info: UpdateInfo) {
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_PENDING_VERSION, info.latestVersion)
            .putString(KEY_PENDING_URL, info.downloadUrl)
            .putLong(KEY_PENDING_SIZE, info.sizeBytes)
            .apply()
    }

    private fun readPersistedUpdate(appCtx: Context): UpdateInfo? {
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val version = prefs.getString(KEY_PENDING_VERSION, null) ?: return null
        val url = prefs.getString(KEY_PENDING_URL, null) ?: return null
        val size = prefs.getLong(KEY_PENDING_SIZE, 0L)
        return UpdateInfo(latestVersion = version, downloadUrl = url, sizeBytes = size)
    }

    private fun clearPersistedUpdate(appCtx: Context) {
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(KEY_PENDING_VERSION)
            .remove(KEY_PENDING_URL)
            .remove(KEY_PENDING_SIZE)
            .apply()
    }

    private fun markRestartPending(appCtx: Context, pending: Boolean) {
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_RESTART_PENDING, pending)
            .apply()
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.removePrefix("v").trim().split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = current.removePrefix("v").trim().split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
