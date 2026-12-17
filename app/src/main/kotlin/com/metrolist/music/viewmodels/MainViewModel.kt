package com.metrolist.music.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.music.utils.AppUpdateChecker
import com.metrolist.music.utils.AppUpdateRelease
import com.metrolist.music.utils.AppUpdateUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val appUpdateChecker: AppUpdateChecker,
) : ViewModel() {

    val updateState: StateFlow<AppUpdateUiState> = appUpdateChecker.state
    val latestVersionName: StateFlow<String> = appUpdateChecker.latestVersionName
    val isCheckingUpdates: StateFlow<Boolean> = appUpdateChecker.isChecking

    init {
        viewModelScope.launch {
            delay(2_500L)
            appUpdateChecker.checkForUpdates(manual = false)
        }
    }

    fun checkForUpdatesManually() {
        viewModelScope.launch {
            appUpdateChecker.checkForUpdates(manual = true)
        }
    }

    fun downloadUpdate(release: AppUpdateRelease) {
        appUpdateChecker.startDownload(release)
    }

    fun installUpdate() {
        appUpdateChecker.installOrRequestPermission()
    }

    fun remindMeLater() {
        appUpdateChecker.remindMeLater()
    }

    fun dismissError() {
        appUpdateChecker.dismissError()
    }

    fun onHostResume() {
        appUpdateChecker.onHostResume()
    }
}
