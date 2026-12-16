package com.metrolist.music.utils

import android.app.Activity
import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.datastore.preferences.core.edit
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.metrolist.innertube.BuildConfig
import com.metrolist.music.constants.LastUpdateCheckKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber
import java.io.File

sealed interface InAppUpdateUiState {
    data object Hidden : InAppUpdateUiState

    data class Available(
        val versionLabel: String,
        val isPlayCore: Boolean,
    ) : InAppUpdateUiState

    data class Downloading(
        val progressPercent: Int?,
        val isPlayCore: Boolean,
    ) : InAppUpdateUiState

    data class ReadyToInstall(
        val isPlayCore: Boolean,
    ) : InAppUpdateUiState
}

/**
 * Coordinates Google Play Core flexible in-app updates with automatic fallback to [Updater]
 * (while preserving [com.metrolist.innertube.UpdateChecker] untouched) when Play Core is unavailable.
 */
class PlayCoreUpdateCoordinator(
    private val activity: Activity,
    private val scope: CoroutineScope,
) {
    private val appContext: Context = activity.applicationContext
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(appContext)
    private val httpClient by lazy { OkHttpClient() }

    private val _uiState = MutableStateFlow<InAppUpdateUiState>(InAppUpdateUiState.Hidden)
    val uiState: StateFlow<InAppUpdateUiState> = _uiState.asStateFlow()

    private var playUpdateInfo: AppUpdateInfo? = null
    private var fallbackDownloadUrl: String? = null
    private var fallbackVersionName: String? = null
    private var fallbackDownloadJob: Job? = null
    private var dismissedInSession = false

    private val installStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.PENDING,
            InstallStatus.DOWNLOADING -> {
                val total = state.totalBytesToDownload()
                val pct = if (total > 0L) ((state.bytesDownloaded() * 100L) / total).toInt().coerceIn(0, 100) else null
                _uiState.value = InAppUpdateUiState.Downloading(progressPercent = pct, isPlayCore = true)
            }
            InstallStatus.DOWNLOADED -> {
                _uiState.value = InAppUpdateUiState.ReadyToInstall(isPlayCore = true)
                completePlayCoreUpdate()
            }
            InstallStatus.INSTALLED -> {
                _uiState.value = InAppUpdateUiState.Hidden
            }
            InstallStatus.FAILED,
            InstallStatus.CANCELED -> {
                val info = playUpdateInfo
                _uiState.value = if (!dismissedInSession && info != null) {
                    InAppUpdateUiState.Available(
                        versionLabel = info.availableVersionCode().toString(),
                        isPlayCore = true,
                    )
                } else {
                    InAppUpdateUiState.Hidden
                }
            }
            else -> Unit
        }
    }

    init {
        runCatching { appUpdateManager.registerListener(installStateListener) }
            .onFailure { Timber.tag("InAppUpdate").w(it, "Failed to register Play Core install listener") }
    }

    fun checkForUpdates(
        enabled: Boolean,
        onLatestVersionName: (String) -> Unit,
    ) {
        if (!enabled) {
            onLatestVersionName(BuildConfig.VERSION_NAME)
            return
        }
        runCatching {
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    playUpdateInfo = info
                    when {
                        info.installStatus() == InstallStatus.DOWNLOADED -> {
                            _uiState.value = InAppUpdateUiState.ReadyToInstall(isPlayCore = true)
                            completePlayCoreUpdate()
                        }
                        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                            if (!dismissedInSession) {
                                _uiState.value = InAppUpdateUiState.Available(
                                    versionLabel = "v${info.availableVersionCode()}",
                                    isPlayCore = true,
                                )
                            }
                        }
                        else -> Unit
                    }
                }
                .addOnFailureListener { error ->
                    Timber.tag("InAppUpdate").i(error, "Play Core unavailable, using Updater fallback")
                    checkFallbackUpdater(onLatestVersionName)
                }
        }.onFailure { error ->
            Timber.tag("InAppUpdate").i(error, "Play Core init unavailable, using Updater fallback")
            checkFallbackUpdater(onLatestVersionName)
        }
    }

    private fun checkFallbackUpdater(onLatestVersionName: (String) -> Unit) {
        scope.launch {
            val lastCheckAt = withContext(Dispatchers.IO) { appContext.dataStore.get(LastUpdateCheckKey, 0L) }
            if (System.currentTimeMillis() - lastCheckAt <= Updater.CHECK_INTERVAL_MILLIS) {
                return@launch
            }
            withContext(Dispatchers.IO) {
                Updater.checkForAnyUpdate(forceRefresh = false)
                    .onSuccess { (releaseInfo, hasUpdate) ->
                        appContext.dataStore.edit { prefs ->
                            prefs[LastUpdateCheckKey] = System.currentTimeMillis()
                        }
                        val info = releaseInfo ?: return@onSuccess
                        onLatestVersionName(info.versionName)
                        val isNewer = Updater.FORCE_UPDATE_ANNOUNCEMENT_FOR_TESTING ||
                            (hasUpdate && Updater.compareVersions(BuildConfig.VERSION_NAME, info.tagName) < 0)
                        if (!isNewer) return@onSuccess
                        val url = Updater.getDownloadUrlForCurrentVariant(info) ?: return@onSuccess
                        fallbackDownloadUrl = url
                        fallbackVersionName = info.versionName
                        if (!dismissedInSession) {
                            _uiState.value = InAppUpdateUiState.Available(
                                versionLabel = info.versionName,
                                isPlayCore = false,
                            )
                        }
                    }
                    .onFailure {
                        Timber.tag("InAppUpdate").w(it, "Fallback update check failed")
                    }
            }
        }
    }

    fun startFlexibleUpdate(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        when (val current = _uiState.value) {
            is InAppUpdateUiState.ReadyToInstall -> {
                if (current.isPlayCore) {
                    completePlayCoreUpdate()
                } else {
                    _uiState.value = InAppUpdateUiState.Hidden
                }
            }
            is InAppUpdateUiState.Available -> {
                if (current.isPlayCore) {
                    val info = playUpdateInfo ?: return
                    val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                    runCatching {
                        appUpdateManager.startUpdateFlowForResult(info, launcher, options)
                    }.onFailure {
                        Timber.tag("InAppUpdate").w(it, "Failed to launch Play Core flexible update")
                    }
                } else {
                    startBackgroundFallbackUpdate()
                }
            }
            else -> Unit
        }
    }

    private fun startBackgroundFallbackUpdate() {
        val url = fallbackDownloadUrl ?: return
        val version = fallbackVersionName ?: "update"
        if (fallbackDownloadJob?.isActive == true) return
        fallbackDownloadJob = scope.launch {
            _uiState.value = InAppUpdateUiState.Downloading(progressPercent = 0, isPlayCore = false)
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val req = Request.Builder().url(url).build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) error("HTTP ${resp.code}")
                        val body = resp.body ?: error("Empty response")
                        val total = body.contentLength()
                        val outDir = File(appContext.cacheDir, "inapp_updates").apply { mkdirs() }
                        val target = File(outDir, "mikasa-$version.apk")
                        body.byteStream().use { input ->
                            target.outputStream().use { output ->
                                val buf = ByteArray(16 * 1024)
                                var readTotal = 0L
                                while (true) {
                                    val n = input.read(buf)
                                    if (n < 0) break
                                    output.write(buf, 0, n)
                                    readTotal += n
                                    if (total > 0L) {
                                        val pct = ((readTotal * 100L) / total).toInt().coerceIn(0, 100)
                                        _uiState.value = InAppUpdateUiState.Downloading(
                                            progressPercent = pct,
                                            isPlayCore = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }.isSuccess
            }
            _uiState.value = if (ok) {
                InAppUpdateUiState.ReadyToInstall(isPlayCore = false)
            } else {
                InAppUpdateUiState.Hidden
            }
        }
    }

    fun onResume() {
        runCatching {
            appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
                playUpdateInfo = info
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    _uiState.value = InAppUpdateUiState.ReadyToInstall(isPlayCore = true)
                    completePlayCoreUpdate()
                }
            }
        }
    }

    private fun completePlayCoreUpdate() {
        runCatching {
            appUpdateManager.completeUpdate()
                .addOnSuccessListener {
                    _uiState.value = InAppUpdateUiState.Hidden
                }
                .addOnFailureListener {
                    Timber.tag("InAppUpdate").w(it, "Play Core completeUpdate failed")
                }
        }
    }

    fun dismiss() {
        dismissedInSession = true
        _uiState.value = InAppUpdateUiState.Hidden
    }

    fun dispose() {
        fallbackDownloadJob?.cancel()
        runCatching { appUpdateManager.unregisterListener(installStateListener) }
    }
}
