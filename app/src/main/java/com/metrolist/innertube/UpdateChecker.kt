package com.metrolist.innertube

import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context as AndroidContext
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.widget.TextView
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class GitHubReleaseResponse(
    @SerialName("tag_name") val tagName: String,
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
)

object UpdateChecker {
    private const val DEFAULT_OWNER = "santoshkumarvvv"
    private const val DEFAULT_REPO = "music-engine"

    @Volatile
    private var isChecking = false

    @Volatile
    private var isDialogShowing = false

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
        )
    }

    fun downloadAndInstallApk(
        context: AndroidContext,
        downloadUrl: String,
        fileName: String = "app-release.apk",
    ): Long {
        val targetFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (targetFile.exists()) {
            targetFile.delete()
        }

        val request = DownloadManager.Request(Uri.parse(downloadUrl))
            .setTitle("Downloading Mikasa Update")
            .setDescription(fileName)
            .setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val downloadManager = context.getSystemService(AndroidContext.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = downloadManager.enqueue(request)

        val onCompleteReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: AndroidContext, intent: Intent) {
                val completedId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                if (completedId == downloadId) {
                    ctx.unregisterReceiver(this)
                    installApkInstant(ctx, targetFile)
                }
            }
        }

        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(onCompleteReceiver, filter, AndroidContext.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(onCompleteReceiver, filter)
        }

        return downloadId
    }

    fun installApkInstant(context: AndroidContext, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permissionIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(permissionIntent)
            return
        }

        val apkUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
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
        if (activity.isFinishing || activity.isDestroyed || isChecking || isDialogShowing) return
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

                if (updateInfo != null && !isDialogShowing) {
                    isDialogShowing = true
                    val dialog = AlertDialog.Builder(
                        activity,
                        android.R.style.Theme_DeviceDefault_Dialog_Alert,
                    )
                        .setTitle("Update Available · v${updateInfo.latestVersion}")
                        .setMessage("A newer version is required for ad-free playback and security.")
                        .setCancelable(false)
                        .setPositiveButton("Update Now", null)
                        .create()

                    dialog.setCanceledOnTouchOutside(false)
                    dialog.setOnShowListener {
                        val density = activity.resources.displayMetrics.density
                        dialog.window?.setBackgroundDrawable(
                            GradientDrawable().apply {
                                setColor(Color.parseColor("#121212"))
                                cornerRadius = 20f * density
                                setStroke((1f * density).toInt().coerceAtLeast(1), Color.parseColor("#262626"))
                            }
                        )
                        val titleId = activity.resources.getIdentifier("alertTitle", "id", "android")
                        if (titleId != 0) {
                            dialog.findViewById<TextView>(titleId)?.setTextColor(Color.WHITE)
                        }
                        dialog.findViewById<TextView>(android.R.id.message)?.setTextColor(Color.parseColor("#CCCCCC"))
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                            setTextColor(Color.WHITE)
                            setOnClickListener {
                                Toast.makeText(
                                    activity,
                                    "Downloading Mikasa v${updateInfo.latestVersion}...",
                                    Toast.LENGTH_SHORT,
                                ).show()
                                downloadAndInstallApk(activity.applicationContext, updateInfo.downloadUrl)
                            }
                        }
                    }
                    dialog.setOnDismissListener {
                        isDialogShowing = false
                    }
                    dialog.show()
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
