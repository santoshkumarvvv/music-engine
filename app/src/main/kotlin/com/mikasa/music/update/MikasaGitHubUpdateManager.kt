package com.mikasa.music.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.mikasa.music.ui.component.MikasaFolio
import com.mikasa.music.ui.component.MikasaFolioDialog
import com.mikasa.music.ui.component.MikasaFolioPrimaryButton
import com.mikasa.music.ui.component.MikasaFolioSecondaryButton
import com.mikasa.music.ui.theme.FolioShape
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily
import com.mikasa.music.ui.theme.SatoshiFontFamily
import com.mikasa.music.ui.theme.fillSubtle
import com.mikasa.music.ui.theme.strokeHairline
import com.mikasa.music.ui.theme.textPrimary
import com.mikasa.music.ui.theme.textSecondary
import com.mikasa.music.ui.utils.formatFileSize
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
                        if (force || release.tagName != dismissedTag) {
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

private fun formatDisplayVersion(versionName: String): String {
    val trimmed = versionName.trim()
    return if (trimmed.startsWith("v", ignoreCase = true)) trimmed else "v$trimmed"
}

@Composable
private fun UpdateVersionHero(
    versionName: String,
    accentColor: Color = MaterialTheme.colorScheme.textPrimary,
    subtitle: String? = null,
) {
    val currentDisplay = formatDisplayVersion(BuildConfig.VERSION_NAME)
    val nextDisplay = formatDisplayVersion(versionName)
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .clip(FolioShape(8.dp))
                .background(MaterialTheme.colorScheme.fillSubtle)
                .border(1.dp, MaterialTheme.colorScheme.strokeHairline, FolioShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.github_update_title).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = IBMPlexMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        val heroScale = remember(nextDisplay) { Animatable(0.88f) }
        val heroAlpha = remember(nextDisplay) { Animatable(0f) }
        LaunchedEffect(nextDisplay) {
            heroAlpha.animateTo(1f, animationSpec = tween(durationMillis = 220))
        }
        LaunchedEffect(nextDisplay) {
            heroScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        Text(
            text = nextDisplay,
            modifier = Modifier.graphicsLayer {
                scaleX = heroScale.value
                scaleY = heroScale.value
                alpha = heroAlpha.value
            },
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = SatoshiFontFamily,
                fontSize = 44.sp,
                lineHeight = 48.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.3).sp,
            ),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle ?: "$currentDisplay  ->  $nextDisplay",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = IBMPlexMonoFontFamily,
            ),
            color = MaterialTheme.colorScheme.textSecondary,
        )
    }
}

@Composable
fun MikasaGitHubUpdateDialog() {
    val state by MikasaGitHubUpdateManager.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    when (val current = state) {
        GitHubUpdateUiState.Hidden -> return

        is GitHubUpdateUiState.Available -> {
            MikasaFolioDialog(
                onDismissRequest = { MikasaGitHubUpdateManager.dismiss(context) },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Column(modifier = Modifier.padding(MikasaFolio.DialogContentPadding)) {
                    UpdateVersionHero(versionName = current.release.versionName)
                    if (current.release.releaseNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp)
                                .clip(FolioShape(14.dp))
                                .background(MaterialTheme.colorScheme.fillSubtle)
                                .border(1.dp, MaterialTheme.colorScheme.strokeHairline, FolioShape(14.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = current.release.releaseNotes.trim(),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = IBMPlexMonoFontFamily,
                                    lineHeight = 18.sp,
                                ),
                                color = MaterialTheme.colorScheme.textPrimary.copy(alpha = 0.9f),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(MikasaFolio.DialogActionsTopSpacing))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing),
                    ) {
                        MikasaFolioSecondaryButton(
                            onClick = { MikasaGitHubUpdateManager.dismiss(context) },
                        ) {
                            Text(text = stringResource(R.string.github_update_dismiss))
                        }
                        MikasaFolioPrimaryButton(
                            onClick = { MikasaGitHubUpdateManager.startDownload(context) },
                        ) {
                            Text(text = stringResource(R.string.github_update_confirm))
                        }
                    }
                }
            }
        }

        is GitHubUpdateUiState.Downloading -> {
            MikasaFolioDialog(
                onDismissRequest = { /* download continues via notification */ },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                ),
            ) {
                Column(modifier = Modifier.padding(MikasaFolio.DialogContentPadding)) {
                    UpdateVersionHero(
                        versionName = current.release.versionName,
                        subtitle = stringResource(R.string.github_update_downloading, current.progressPercent),
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = "${current.progressPercent}%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = SatoshiFontFamily,
                                fontWeight = FontWeight.Black,
                            ),
                            color = MaterialTheme.colorScheme.textPrimary,
                        )
                        if (current.totalBytes > 0L) {
                            Text(
                                text = "${formatFileSize(current.downloadedBytes)} / ${formatFileSize(current.totalBytes)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = IBMPlexMonoFontFamily,
                                ),
                                color = MaterialTheme.colorScheme.textSecondary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (current.totalBytes > 0L) {
                        LinearProgressIndicator(
                            progress = { (current.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.textPrimary,
                            trackColor = MaterialTheme.colorScheme.fillSubtle,
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.textPrimary,
                            trackColor = MaterialTheme.colorScheme.fillSubtle,
                        )
                    }
                }
            }
        }

        is GitHubUpdateUiState.ReadyToInstall -> {
            MikasaFolioDialog(
                onDismissRequest = { MikasaGitHubUpdateManager.dismiss(context) },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Column(modifier = Modifier.padding(MikasaFolio.DialogContentPadding)) {
                    UpdateVersionHero(
                        versionName = current.release.versionName,
                        subtitle = stringResource(R.string.github_update_message, current.release.versionName),
                    )
                    Spacer(modifier = Modifier.height(MikasaFolio.DialogActionsTopSpacing))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing),
                    ) {
                        MikasaFolioSecondaryButton(
                            onClick = { MikasaGitHubUpdateManager.dismiss(context) },
                        ) {
                            Text(text = stringResource(R.string.github_update_dismiss))
                        }
                        MikasaFolioPrimaryButton(
                            onClick = { MikasaGitHubUpdateManager.installNow(context) },
                        ) {
                            Text(text = stringResource(R.string.github_update_install))
                        }
                    }
                }
            }
        }

        is GitHubUpdateUiState.Error -> {
            MikasaFolioDialog(
                onDismissRequest = { MikasaGitHubUpdateManager.dismiss(context) },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Column(modifier = Modifier.padding(MikasaFolio.DialogContentPadding)) {
                    UpdateVersionHero(
                        versionName = current.release.versionName,
                        accentColor = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FolioShape(12.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f), FolioShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = current.message,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = IBMPlexMonoFontFamily,
                            ),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(modifier = Modifier.height(MikasaFolio.DialogActionsTopSpacing))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(MikasaFolio.DialogActionSpacing),
                    ) {
                        MikasaFolioSecondaryButton(
                            onClick = { MikasaGitHubUpdateManager.dismiss(context) },
                        ) {
                            Text(text = stringResource(R.string.github_update_dismiss))
                        }
                        MikasaFolioPrimaryButton(
                            onClick = { MikasaGitHubUpdateManager.startDownload(context) },
                        ) {
                            Text(text = stringResource(R.string.github_update_retry))
                        }
                    }
                }
            }
        }
    }
}
