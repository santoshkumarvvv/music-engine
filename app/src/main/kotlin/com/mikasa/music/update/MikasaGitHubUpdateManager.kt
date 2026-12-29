/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.mikasa.music.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mikasa.music.BuildConfig
import com.mikasa.music.R
import com.mikasa.music.constants.CheckForUpdatesKey
import com.mikasa.music.utils.UpdateNetworkPolicy
import com.mikasa.music.utils.UpdateNetworkStatus
import com.mikasa.music.utils.dataStore
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import timber.log.Timber

data class GitHubUpdateRelease(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val downloadUrl: String,
)

sealed interface GitHubUpdateUiState {
    data object Hidden : GitHubUpdateUiState

    data class Available(val release: GitHubUpdateRelease) : GitHubUpdateUiState

    data class Downloading(
        val release: GitHubUpdateRelease,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : GitHubUpdateUiState

    data class ReadyToInstall(
        val release: GitHubUpdateRelease,
        val apkFile: File,
        val needsInstallPermission: Boolean,
    ) : GitHubUpdateUiState

    data class Error(
        val release: GitHubUpdateRelease,
        val message: String,
    ) : GitHubUpdateUiState
}

/**
 * GitHub-Releases based in-app updater for sideloaded installs.
 *
 * - Hits `GET /repos/santoshkumarvvv/music-engine/releases/latest`, compares
 *   `tag_name` against the locally installed `PackageInfo.versionName`.
 * - Auto-checks are throttled to once every [CHECK_INTERVAL_MILLIS] (12 hours),
 *   persisted in SharedPreferences so the throttle survives process death.
 * - Installs obtained from Google Play (`com.android.vending`) are skipped:
 *   Play Core (`MikasaUpdateManager`) already owns that path, and showing the
 *   sideload dialog on top of it would double-prompt the user. The Play Core
 *   code itself is untouched.
 * - This is intentionally separate from the legacy `engine.UpdateChecker`
 *   (still used for manual checks from Settings) so the automatic onStart
 *   check does not fire on every launch.
 */
object MikasaGitHubUpdateManager {

    private const val TAG = "MikasaGitHubUpdater"
    private const val RELEASES_LATEST_URL =
        "https://api.github.com/repos/santoshkumarvvv/music-engine/releases/latest"
    private const val PREFS_NAME = "mikasa_github_updater"
    private const val KEY_LAST_CHECK_MS = "last_check_ms"
    private const val KEY_DISMISSED_TAG = "dismissed_tag"
    private const val NOTIFICATION_CHANNEL_ID = "mikasa_updates"
    private const val NOTIFICATION_ID = 4201

    const val CHECK_INTERVAL_MILLIS: Long = 12L * 60L * 60L * 1000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isChecking = AtomicBoolean(false)

    private val _state = MutableStateFlow<GitHubUpdateUiState>(GitHubUpdateUiState.Hidden)
    val state: StateFlow<GitHubUpdateUiState> = _state.asStateFlow()

    /**
     * Entry point called from `MainActivity.onStart()`. No-ops when throttled,
     * when a Play Core update flow owns the prompt, or when a check/download
     * is already running. Never throws.
     */
    fun checkOnStart(context: Context, force: Boolean = false) {
        try {
            val appContext = context.applicationContext
            if (isInstalledFromPlayStore(appContext)) {
                Timber.tag(TAG).d("Installed from Play Store; Play Core owns updates, skipping GitHub check")
                return
            }
            if (!force && isThrottled(appContext)) return
            if (_state.value !is GitHubUpdateUiState.Hidden) return
            if (!isChecking.compareAndSet(false, true)) return

            scope.launch {
                try {
                    if (!force) {
                        // Respect the Check for updates toggle (UpdaterSettings).
                        val updatesEnabled = runCatching {
                            appContext.dataStore.data.first()[CheckForUpdatesKey] ?: true
                        }.getOrDefault(true)
                        if (!updatesEnabled) {
                            Timber.tag(TAG).d("Updates disabled in settings; skipping GitHub check")
                            return@launch
                        }
                        // Network policy: do not even probe the API
                        // without a validated internet connection.
                        if (UpdateNetworkPolicy.currentStatus(appContext) ==
                            UpdateNetworkStatus.NO_CONNECTION
                        ) {
                            Timber.tag(TAG).d("No validated network; skipping GitHub check")
                            return@launch
                        }
                    }
                    val release = fetchLatestRelease(appContext)
                    // Record the check even when no update exists: the 12h
                    // throttle is about API calls, not about prompts.
                    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis())
                        .apply()
                    if (release != null && _state.value is GitHubUpdateUiState.Hidden) {
                        val dismissedTag = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                            .getString(KEY_DISMISSED_TAG, null)
                        if (release.tagName != dismissedTag) {
                            _state.value = GitHubUpdateUiState.Available(release)
                        }
                    }
                } catch (t: Throwable) {
                    Timber.tag(TAG).w(t, "GitHub update check failed; will retry on a later launch")
                } finally {
                    isChecking.set(false)
                }
            }
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "GitHub update check could not start")
        }
    }

    fun dismiss() {
        val current = _state.value
        if (current is GitHubUpdateUiState.Available) {
            // Remember the dismissed tag so "बाद में" does not re-nag every 12h
            // for the very same release; a newer tag will prompt again.
            // The host activity context is available via the dialog; the
            // persisted tag is written in dismiss(context) below.
            _state.value = GitHubUpdateUiState.Hidden
        } else if (current is GitHubUpdateUiState.Error) {
            _state.value = GitHubUpdateUiState.Hidden
        }
    }

    fun dismiss(context: Context) {
        val current = _state.value
        if (current is GitHubUpdateUiState.Available) {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_DISMISSED_TAG, current.release.tagName)
                .apply()
        }
        dismiss()
    }

    fun startDownload(context: Context) {
        val current = _state.value
        val release = when (current) {
            is GitHubUpdateUiState.Available -> current.release
            is GitHubUpdateUiState.Error -> current.release
            else -> return
        }
        val appContext = context.applicationContext
        _state.value = GitHubUpdateUiState.Downloading(
            release = release,
            progressPercent = 0,
            downloadedBytes = 0L,
            totalBytes = -1L,
        )
        ensureNotificationChannel(appContext)

        scope.launch {
            try {
                val apkFile = downloadApk(appContext, release) { percent, downloaded, total ->
                    _state.value = GitHubUpdateUiState.Downloading(release, percent, downloaded, total)
                    showProgressNotification(appContext, release, percent)
                }
                val needsPerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !appContext.packageManager.canRequestPackageInstalls()
                _state.value = GitHubUpdateUiState.ReadyToInstall(release, apkFile, needsPerm)
                cancelProgressNotification(appContext)
                openInstaller(appContext, apkFile)
            } catch (t: Throwable) {
                Timber.tag(TAG).e(t, "APK download failed")
                cancelProgressNotification(appContext)
                _state.value = GitHubUpdateUiState.Error(
                    release = release,
                    message = t.message ?: "Download failed",
                )
            }
        }
    }

    fun installNow(context: Context) {
        val current = _state.value as? GitHubUpdateUiState.ReadyToInstall ?: return
        val appContext = context.applicationContext
        if (!current.apkFile.exists()) {
            _state.value = GitHubUpdateUiState.Available(current.release)
            startDownload(appContext)
            return
        }
        openInstaller(appContext, current.apkFile)
    }

    private fun isThrottled(context: Context): Boolean {
        val lastCheck = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_CHECK_MS, 0L)
        if (lastCheck <= 0L) return false
        val elapsed = System.currentTimeMillis() - lastCheck
        return elapsed in 0 until CHECK_INTERVAL_MILLIS
    }

    private fun isInstalledFromPlayStore(context: Context): Boolean {
        return try {
            val pm = context.packageManager
            val installer: String? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(context.packageName)
            }
            installer == "com.android.vending"
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Could not determine install source; assuming sideload")
            false
        }
    }

    private fun localVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
                ?: BuildConfig.VERSION_NAME
        } catch (t: PackageManager.NameNotFoundException) {
            BuildConfig.VERSION_NAME
        }
    }

    /** Newer-version test on dotted numeric versions ("v1.0.111" > "1.0.110"). */
    fun isNewerVersion(latest: String, current: String): Boolean {
        fun parts(raw: String): List<Int> {
            val base = raw.trim().removePrefix("v").trim()
                .substringBefore('-').substringBefore('+')
            return base.split(".").map { it.toIntOrNull() ?: 0 }
        }
        val latestParts = parts(latest)
        val currentParts = parts(current)
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private suspend fun fetchLatestRelease(context: Context): GitHubUpdateRelease? =
        withContext(Dispatchers.IO) {
            val connection = (URL(RELEASES_LATEST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Mikasa-Android-Updater")
                connectTimeout = 15_000
                readTimeout = 15_000
            }
            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    Timber.tag(TAG).w("GitHub releases/latest returned HTTP %d", code)
                    return@withContext null
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                parseLatestRelease(body, localVersionName(context))
            } finally {
                connection.disconnect()
            }
        }

    // Extracted from the network call so the mapping is unit-testable without HTTP.
    internal fun parseLatestRelease(json: String, currentVersionName: String): GitHubUpdateRelease? {
        val root = JSONObject(json)
        val tagName = root.optString("tag_name").trim()
        if (tagName.isBlank()) return null
        if (!isNewerVersion(tagName, currentVersionName)) return null

        val assets = root.optJSONArray("assets") ?: return null
        var fallbackUrl: String? = null
        var downloadUrl: String? = null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            val url = asset.optString("browser_download_url")
            if (url.isBlank()) continue
            if (name.endsWith(".apk", ignoreCase = true)) {
                if (fallbackUrl == null) fallbackUrl = url
                if (name.equals("app-release.apk", ignoreCase = true)) {
                    downloadUrl = url
                    break
                }
            }
        }
        val resolvedUrl = downloadUrl ?: fallbackUrl ?: return null
        return GitHubUpdateRelease(
            tagName = tagName,
            versionName = tagName.removePrefix("v"),
            releaseNotes = root.optString("body").trim(),
            downloadUrl = resolvedUrl,
        )
    }

    private suspend fun downloadApk(
        context: Context,
        release: GitHubUpdateRelease,
        onProgress: (percent: Int, downloaded: Long, total: Long) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val partFile = File(updatesDir, "mikasa-${release.versionName}.apk.part")
        val targetFile = File(updatesDir, "mikasa-${release.versionName}.apk")
        if (partFile.exists()) partFile.delete()

        val connection = (URL(release.downloadUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mikasa-Android-Updater")
            connectTimeout = 30_000
            readTimeout = 60_000
            instanceFollowRedirects = true
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            val totalBytes = connection.contentLength.toLong()
            var downloaded = 0L
            var lastPercent = -1
            connection.inputStream.use { input ->
                FileOutputStream(partFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val percent = if (totalBytes > 0L) {
                            ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        if (percent != lastPercent) {
                            lastPercent = percent
                            onProgress(percent, downloaded, totalBytes)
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
        } finally {
            connection.disconnect()
        }
    }

    private fun openInstaller(context: Context, apkFile: File) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                val current = _state.value
                if (current is GitHubUpdateUiState.ReadyToInstall) {
                    _state.value = current.copy(needsInstallPermission = true)
                }
                return
            }
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            _state.value = GitHubUpdateUiState.Hidden
        } catch (t: Throwable) {
            Timber.tag(TAG).e(t, "Failed to open APK installer")
            val current = _state.value
            if (current is GitHubUpdateUiState.ReadyToInstall) {
                _state.value = GitHubUpdateUiState.Error(
                    release = current.release,
                    message = t.message ?: "Unable to open Android installer",
                )
            }
        }
    }

    private fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        try {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(NOTIFICATION_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    context.getString(R.string.github_update_notification_channel),
                    NotificationManager.IMPORTANCE_LOW,
                )
                manager.createNotificationChannel(channel)
            }
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Could not create update notification channel")
        }
    }

    private fun showProgressNotification(context: Context, release: GitHubUpdateRelease, percent: Int) {
        try {
            val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(context.getString(R.string.github_update_notification_title))
                .setContentText(release.versionName)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setProgress(100, percent.coerceIn(0, 100), percent <= 0)
                .build()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.notify(NOTIFICATION_ID, notification)
        } catch (t: Throwable) {
            // POST_NOTIFICATIONS may be denied on Android 13+; progress in the
            // dialog remains the primary signal, so this must never crash.
            Timber.tag(TAG).w(t, "Could not post download progress notification")
        }
    }

    private fun cancelProgressNotification(context: Context) {
        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.cancel(NOTIFICATION_ID)
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Could not cancel download progress notification")
        }
    }
}

@Composable
fun MikasaGitHubUpdateDialog() {
    val state by MikasaGitHubUpdateManager.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    when (val current = state) {
        GitHubUpdateUiState.Hidden -> return

        is GitHubUpdateUiState.Available -> {
            AlertDialog(
                onDismissRequest = { MikasaGitHubUpdateManager.dismiss(context) },
                title = { Text(text = stringResource(R.string.github_update_title)) },
                text = {
                    Column {
                        Text(
                            text = stringResource(
                                R.string.github_update_message,
                                current.release.versionName,
                            ),
                        )
                        if (current.release.releaseNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = current.release.releaseNotes, maxLines = 6)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { MikasaGitHubUpdateManager.startDownload(context) }) {
                        Text(text = stringResource(R.string.github_update_confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { MikasaGitHubUpdateManager.dismiss(context) }) {
                        Text(text = stringResource(R.string.github_update_dismiss))
                    }
                },
            )
        }

        is GitHubUpdateUiState.Downloading -> {
            AlertDialog(
                onDismissRequest = { /* download continues via notification */ },
                title = { Text(text = stringResource(R.string.github_update_title)) },
                text = {
                    Column {
                        Text(
                            text = stringResource(
                                R.string.github_update_downloading,
                                current.progressPercent,
                            ),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (current.totalBytes > 0L) {
                            LinearProgressIndicator(
                                progress = { (current.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                },
                confirmButton = {},
            )
        }

        is GitHubUpdateUiState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = { MikasaGitHubUpdateManager.dismiss(context) },
                title = { Text(text = stringResource(R.string.github_update_title)) },
                text = {
                    Text(
                        text = stringResource(
                            R.string.github_update_message,
                            current.release.versionName,
                        ),
                    )
                },
                confirmButton = {
                    TextButton(onClick = { MikasaGitHubUpdateManager.installNow(context) }) {
                        Text(text = stringResource(R.string.github_update_install))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { MikasaGitHubUpdateManager.dismiss(context) }) {
                        Text(text = stringResource(R.string.github_update_dismiss))
                    }
                },
            )
        }

        is GitHubUpdateUiState.Error -> {
            AlertDialog(
                onDismissRequest = { MikasaGitHubUpdateManager.dismiss(context) },
                title = { Text(text = stringResource(R.string.github_update_title)) },
                text = {
                    Column {
                        Text(
                            text = stringResource(
                                R.string.github_update_message,
                                current.release.versionName,
                            ),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = current.message)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { MikasaGitHubUpdateManager.startDownload(context) }) {
                        Text(text = stringResource(R.string.github_update_retry))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { MikasaGitHubUpdateManager.dismiss(context) }) {
                        Text(text = stringResource(R.string.github_update_dismiss))
                    }
                },
            )
        }
    }
}
