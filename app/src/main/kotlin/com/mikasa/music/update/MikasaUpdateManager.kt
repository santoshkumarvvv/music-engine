package com.mikasa.music.update

import android.app.Activity
import android.content.Context
import android.content.IntentSender
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult as PlayActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import timber.log.Timber

/**
 * Handles Google Play Core In-App Updates for Mikasa.
 *
 * Defaults to [AppUpdateType.IMMEDIATE] so users installed from Google Play or
 * Play Console internal/open testing tracks stay up to date in one tap. Also
 * supports [AppUpdateType.FLEXIBLE] as a fallback when immediate updates are
 * not allowed for a given release, completing installation once downloaded.
 *
 * On sideloaded APKs (not owned by Google Play or when Play Store is absent),
 * update checks fail gracefully and are skipped with zero crashes.
 */
class MikasaUpdateManager(context: Context) {

    companion object {
        const val UPDATE_REQUEST_CODE = 1100
        private const val TAG = "MikasaUpdateManager"
        private const val PREFS_NAME = "mikasa_play_update"
        private const val KEY_DISMISSED_VERSION_CODE = "dismissed_version_code"
    }

    private val appContext = context.applicationContext

    private val appUpdateManager: AppUpdateManager? by lazy {
        try {
            AppUpdateManagerFactory.create(appContext)
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Play Core AppUpdateManager unavailable; skipping in-app updates")
            null
        }
    }

    private var activeUpdateType: Int? = null
    private var isListenerRegistered: Boolean = false
    private var isUpdateFlowLaunched: Boolean = false
    private var isCheckInFlight: Boolean = false
    private var userDismissedSession: Boolean = false
    private var lastPromptedVersionCode: Int? = null

    private val installStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.PENDING -> {
                Timber.tag(TAG).d("Play Core update pending download")
            }

            InstallStatus.DOWNLOADING -> {
                val downloaded = state.bytesDownloaded()
                val total = state.totalBytesToDownload()
                Timber.tag(TAG).d("Play Core update downloading: %d / %d bytes", downloaded, total)
            }

            InstallStatus.DOWNLOADED -> {
                Timber.tag(TAG).i("Play Core update downloaded; triggering completeUpdate()")
                completeUpdate()
            }

            InstallStatus.INSTALLING -> {
                Timber.tag(TAG).i("Play Core update installing")
            }

            InstallStatus.INSTALLED -> {
                Timber.tag(TAG).i("Play Core update installed")
                isUpdateFlowLaunched = false
                unregisterListener()
            }

            InstallStatus.FAILED -> {
                Timber.tag(TAG).w("Play Core update install failed (errorCode=%d)", state.installErrorCode())
                isUpdateFlowLaunched = false
                unregisterListener()
            }

            InstallStatus.CANCELED -> {
                Timber.tag(TAG).w("Play Core update install canceled")
                isUpdateFlowLaunched = false
            }

            else -> Unit
        }
    }

    /**
     * Checks Google Play for available updates and starts the appropriate flow.
     *
     * @param activity Host activity used to launch Play Store's update UI.
     * @param preferredType Preferred flow ([AppUpdateType.IMMEDIATE] by default).
     * @param isResumeCheck Set true when called from [Activity.onResume] so already-downloaded
     *   or in-progress immediate updates resume cleanly without nagging after explicit dismissal.
     */
    @Suppress("DEPRECATION")
    fun checkForUpdate(
        activity: Activity,
        preferredType: Int = AppUpdateType.IMMEDIATE,
        isResumeCheck: Boolean = false,
        ignoreDismissed: Boolean = false,
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            Timber.tag(TAG).d("Skipping update check: host activity is finishing/destroyed")
            return
        }
        if (isCheckInFlight || isUpdateFlowLaunched) {
            return
        }

        val manager = appUpdateManager ?: return
        isCheckInFlight = true

        try {
            manager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    isCheckInFlight = false
                    handleAppUpdateInfo(
                        activity = activity,
                        manager = manager,
                        appUpdateInfo = appUpdateInfo,
                        preferredType = preferredType,
                        isResumeCheck = isResumeCheck,
                        ignoreDismissed = ignoreDismissed,
                    )
                }
                .addOnFailureListener { error ->
                    isCheckInFlight = false
                    logSkippedOrFailedCheck(error)
                }
        } catch (t: Throwable) {
            isCheckInFlight = false
            logSkippedOrFailedCheck(t)
        }
    }

    fun clearDismissedVersion() {
        userDismissedSession = false
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_DISMISSED_VERSION_CODE)
            .apply()
    }

    @Suppress("DEPRECATION")
    private fun handleAppUpdateInfo(
        activity: Activity,
        manager: AppUpdateManager,
        appUpdateInfo: AppUpdateInfo,
        preferredType: Int,
        isResumeCheck: Boolean,
        ignoreDismissed: Boolean,
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }

        // Complete any flexible update that finished downloading while backgrounded.
        if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
            Timber.tag(TAG).i("Previously downloaded flexible update detected; completing install")
            completeUpdate()
            return
        }

        when (appUpdateInfo.updateAvailability()) {
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                Timber.tag(TAG).i("Resuming in-progress IMMEDIATE update flow")
                launchUpdateFlow(
                    activity = activity,
                    manager = manager,
                    appUpdateInfo = appUpdateInfo,
                    updateType = AppUpdateType.IMMEDIATE,
                )
            }

            UpdateAvailability.UPDATE_AVAILABLE -> {
                if (isUpdateFlowLaunched) {
                    Timber.tag(TAG).d("Update flow already launched; skipping duplicate prompt")
                    return
                }
                val availableVersion = appUpdateInfo.availableVersionCode()
                val dismissedVersion = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getInt(KEY_DISMISSED_VERSION_CODE, -1)
                if (!ignoreDismissed && (userDismissedSession || (dismissedVersion > 0 && availableVersion <= dismissedVersion))) {
                    Timber.tag(TAG).d("Update prompt (versionCode=%d) already dismissed; skipping duplicate prompt", availableVersion)
                    return
                }

                val selectedType = resolveUpdateType(appUpdateInfo, preferredType)
                if (selectedType == null) {
                    Timber.tag(TAG).w("Update available (versionCode=%d) but neither IMMEDIATE nor FLEXIBLE is allowed", availableVersion)
                    return
                }

                Timber.tag(TAG).i(
                    "Update available (versionCode=%d, type=%s)",
                    availableVersion,
                    if (selectedType == AppUpdateType.IMMEDIATE) "IMMEDIATE" else "FLEXIBLE",
                )
                lastPromptedVersionCode = availableVersion
                launchUpdateFlow(
                    activity = activity,
                    manager = manager,
                    appUpdateInfo = appUpdateInfo,
                    updateType = selectedType,
                )
            }

            UpdateAvailability.UPDATE_NOT_AVAILABLE -> {
                Timber.tag(TAG).d("No Play Store update available")
            }

            else -> {
                Timber.tag(TAG).d("Play Store update availability unknown (%d)", appUpdateInfo.updateAvailability())
            }
        }
    }

    private fun resolveUpdateType(appUpdateInfo: AppUpdateInfo, preferredType: Int): Int? {
        return when (preferredType) {
            AppUpdateType.IMMEDIATE -> when {
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                else -> null
            }

            AppUpdateType.FLEXIBLE -> when {
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                else -> null
            }

            else -> null
        }
    }

    @Suppress("DEPRECATION")
    private fun launchUpdateFlow(
        activity: Activity,
        manager: AppUpdateManager,
        appUpdateInfo: AppUpdateInfo,
        updateType: Int,
    ) {
        if (updateType == AppUpdateType.FLEXIBLE) {
            registerListenerIfNeeded(manager)
        }

        try {
            val started = manager.startUpdateFlowForResult(
                appUpdateInfo,
                updateType,
                activity,
                UPDATE_REQUEST_CODE,
            )
            activeUpdateType = updateType
            isUpdateFlowLaunched = started
            if (!started) {
                Timber.tag(TAG).w("startUpdateFlowForResult returned false (type=%d)", updateType)
            }
        } catch (e: IntentSender.SendIntentException) {
            isUpdateFlowLaunched = false
            Timber.tag(TAG).w(e, "Failed to launch Play Core update IntentSender")
        } catch (t: Throwable) {
            isUpdateFlowLaunched = false
            logSkippedOrFailedCheck(t)
        }
    }

    /**
     * Handles the activity result from Play Core's update flow.
     *
     * @return true if [requestCode] belonged to [MikasaUpdateManager].
     */
    fun handleActivityResult(activity: Activity, requestCode: Int, resultCode: Int): Boolean {
        if (requestCode != UPDATE_REQUEST_CODE) {
            return false
        }

        isUpdateFlowLaunched = false

        when (resultCode) {
            Activity.RESULT_OK -> {
                Timber.tag(TAG).i("User accepted Play Core in-app update (type=%s)", activeUpdateType)
                clearDismissedVersion()
            }

            Activity.RESULT_CANCELED -> {
                Timber.tag(TAG).w("User dismissed Play Core in-app update (versionCode=%s)", lastPromptedVersionCode)
                userDismissedSession = true
                lastPromptedVersionCode?.let { dismissedCode ->
                    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_DISMISSED_VERSION_CODE, dismissedCode)
                        .apply()
                }
            }

            PlayActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                Timber.tag(TAG).e("Play Core in-app update flow failed (RESULT_IN_APP_UPDATE_FAILED)")
                unregisterListener()
            }

            else -> {
                Timber.tag(TAG).w("Unexpected Play Core update resultCode=%d", resultCode)
            }
        }

        return true
    }

    /**
     * Triggers installation of a downloaded update package.
     */
    fun completeUpdate() {
        val manager = appUpdateManager ?: return
        try {
            manager.completeUpdate()
                .addOnSuccessListener {
                    Timber.tag(TAG).i("completeUpdate() invoked successfully")
                }
                .addOnFailureListener { error ->
                    Timber.tag(TAG).w(error, "completeUpdate() failed")
                }
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Exception while calling completeUpdate()")
        }
    }

    private fun registerListenerIfNeeded(manager: AppUpdateManager) {
        if (isListenerRegistered) return
        try {
            manager.registerListener(installStateListener)
            isListenerRegistered = true
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Failed to register Play Core InstallStateUpdatedListener")
        }
    }

    fun unregisterListener() {
        if (!isListenerRegistered) return
        try {
            appUpdateManager?.unregisterListener(installStateListener)
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Failed to unregister Play Core InstallStateUpdatedListener")
        } finally {
            isListenerRegistered = false
        }
    }

    private fun logSkippedOrFailedCheck(error: Throwable) {
        if (error is InstallException) {
            when (error.errorCode) {
                InstallErrorCode.ERROR_APP_NOT_OWNED,
                InstallErrorCode.ERROR_PLAY_STORE_NOT_FOUND,
                InstallErrorCode.ERROR_API_NOT_AVAILABLE,
                InstallErrorCode.ERROR_INSTALL_UNAVAILABLE,
                -> {
                    Timber.tag(TAG).i(
                        "In-app update skipped (code=%d — likely sideloaded APK or Play Store unavailable)",
                        error.errorCode,
                    )
                    return
                }
            }
        }
        Timber.tag(TAG).w(error, "Play Core in-app update check failed safely; continuing without crash")
    }
}
