/** Metrolist Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package com.metrolist.music.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.metrolist.innertube.BuildConfig
import com.metrolist.innertube.R
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.constants.CheckForUpdatesKey
import com.metrolist.music.constants.MainTopGradientKey
import com.metrolist.music.constants.OptionalNotificationsEnabled
import com.metrolist.music.constants.PlayerBackgroundStyle
import com.metrolist.music.constants.PlayerBackgroundStyleKey
import com.metrolist.music.constants.UpdateNotificationsEnabledKey
import com.metrolist.music.models.MediaMetadata
import com.metrolist.music.ui.component.IrideFolioPrimaryButton
import com.metrolist.music.ui.component.IridePageBackButton
import com.metrolist.music.ui.component.IridePageFrame
import com.metrolist.music.ui.component.IrideSwitch
import com.metrolist.music.ui.component.Material3SettingsGroup
import com.metrolist.music.ui.component.Material3SettingsItem
import com.metrolist.music.ui.component.TopScreenGradientBackground
import com.metrolist.music.ui.component.gestureNavigationEnabled
import com.metrolist.music.utils.AppUpdateChecker
import com.metrolist.music.utils.AppUpdateUiState
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import com.metrolist.music.viewmodels.MainViewModel
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdaterScreen(navController: NavController) {
    val mainViewModel: MainViewModel = hiltViewModel()
    val (checkForUpdates) = rememberPreference(CheckForUpdatesKey, true)
    val (updateNotifications, onUpdateNotificationsChange) =
        rememberPreference(UpdateNotificationsEnabledKey, true)

    val isChecking by mainViewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val latestVersion by mainViewModel.latestVersionName.collectAsStateWithLifecycle()
    val updateState by mainViewModel.updateState.collectAsStateWithLifecycle()
    val updateAvailable = AppUpdateChecker.isRemoteNewer(BuildConfig.VERSION_NAME, latestVersion)

    val settingsScrollState = rememberScrollState()
    val mainTopGradient by rememberPreference(MainTopGradientKey, defaultValue = true)
    val playerBackgroundStyle by
        rememberEnumPreference(
            PlayerBackgroundStyleKey,
            defaultValue = PlayerBackgroundStyle.BETTER_ANIMATED_GRADIENT,
        )
    val playerConnection = LocalPlayerConnection.current
    val mediaMetadata by
        remember(playerConnection) {
            playerConnection?.mediaMetadata ?: MutableStateFlow<MediaMetadata?>(null)
        }.collectAsStateWithLifecycle()

    IridePageFrame(
        title = stringResource(R.string.updater),
        scrollState = settingsScrollState,
        navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
        modifier = Modifier.fillMaxSize(),
        background = {
            if (mainTopGradient) {
                TopScreenGradientBackground(
                    mediaMetadata = mediaMetadata,
                    playerBackgroundStyle = playerBackgroundStyle,
                )
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .windowInsetsPadding(
                            LocalPlayerAwareWindowInsets.current
                                .only(WindowInsetsSides.Horizontal)
                        )
                        .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(
                    Modifier.windowInsetsPadding(
                        LocalPlayerAwareWindowInsets.current
                            .only(WindowInsetsSides.Top)
                    )
                )

                Spacer(Modifier.height(4.dp))

                Material3SettingsGroup(
                    title = stringResource(R.string.current_version),
                    items =
                        listOf(
                            Material3SettingsItem(
                                title = {
                                    Text(
                                        stringResource(
                                            R.string.version_format,
                                            BuildConfig.VERSION_NAME,
                                        )
                                    )
                                },
                                description = {
                                    val arch = BuildConfig.ARCHITECTURE
                                    val variant = if (BuildConfig.CAST_AVAILABLE) "GMS" else "FOSS"
                                    Text("$arch - $variant")
                                },
                            )
                        ),
                )

                Spacer(Modifier.height(16.dp))

                if (OptionalNotificationsEnabled && checkForUpdates) {
                    Material3SettingsGroup(
                        title = stringResource(R.string.update_settings),
                        items =
                            listOf(
                                Material3SettingsItem(
                                    title = {
                                        Text(stringResource(R.string.update_notifications))
                                    },
                                    icon = painterResource(R.drawable.notification),
                                    trailingContent = {
                                        IrideSwitch(
                                            checked = updateNotifications,
                                            onCheckedChange = onUpdateNotificationsChange,
                                        )
                                    },
                                    onClick = {
                                        onUpdateNotificationsChange(!updateNotifications)
                                    },
                                )
                            ),
                    )
                    Spacer(Modifier.height(16.dp))
                }

                Material3SettingsGroup(
                    title = stringResource(R.string.check_for_updates_title),
                    items =
                        listOf(
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.refresh),
                                title = {
                                    if (isChecking) {
                                        Text(stringResource(R.string.checking_for_updates))
                                    } else {
                                        Text(
                                            stringResource(
                                                R.string.latest_version_format,
                                                latestVersion,
                                            )
                                        )
                                    }
                                },
                                trailingContent = {
                                    if (isChecking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.padding(end = 16.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else if (updateAvailable) {
                                        Icon(
                                            painter = painterResource(R.drawable.download),
                                            contentDescription =
                                                stringResource(R.string.update_available_title),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                },
                                onClick = { if (!isChecking) mainViewModel.checkForUpdatesManually() },
                            )
                        ),
                )

                if (updateState is AppUpdateUiState.ReadyToInstall) {
                    Spacer(Modifier.height(16.dp))
                    IrideFolioPrimaryButton(
                        onClick = { mainViewModel.installUpdate() },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    ) {
                        Text(stringResource(R.string.update_action_install))
                    }
                } else if (updateState is AppUpdateUiState.Available) {
                    val rel = (updateState as AppUpdateUiState.Available).release
                    Spacer(Modifier.height(16.dp))
                    IrideFolioPrimaryButton(
                        onClick = { mainViewModel.downloadUpdate(rel) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    ) {
                        Text(stringResource(R.string.update_action_download))
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
