/** Metrolist Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package com.metrolist.innertube.ui.screens.settings

import com.metrolist.innertube.ui.component.IrideFolioPrimaryButton
import com.metrolist.innertube.ui.component.IrideFolioSecondaryButton

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.metrolist.innertube.LocalDatabase
import com.metrolist.innertube.LocalPlayerAwareWindowInsets
import com.metrolist.innertube.LocalPlayerConnection
import com.metrolist.innertube.R
import com.metrolist.innertube.constants.DisableScreenshotKey
import com.metrolist.innertube.constants.AdvancedModeKey
import com.metrolist.innertube.constants.MainTopGradientKey
import com.metrolist.innertube.constants.PauseListenHistoryKey
import com.metrolist.innertube.constants.PauseSearchHistoryKey
import com.metrolist.innertube.constants.PlayerBackgroundStyle
import com.metrolist.innertube.constants.PlayerBackgroundStyleKey
import com.metrolist.innertube.models.MediaMetadata
import com.metrolist.innertube.ui.component.DefaultDialog
import com.metrolist.innertube.ui.component.gestureNavigationEnabled
import com.metrolist.innertube.ui.component.IridePageBackButton
import com.metrolist.innertube.ui.component.IridePageFrame
import com.metrolist.innertube.ui.component.IrideSwitch
import com.metrolist.innertube.ui.component.Material3SettingsGroup
import com.metrolist.innertube.ui.component.Material3SettingsItem
import com.metrolist.innertube.ui.component.TopScreenGradientBackground
import com.metrolist.innertube.utils.rememberEnumPreference
import com.metrolist.innertube.utils.rememberPreference
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettings(navController: NavController) {
    val database = LocalDatabase.current
    val (advancedMode, _) = rememberPreference(AdvancedModeKey, false)
    val (pauseListenHistory, onPauseListenHistoryChange) =
        rememberPreference(
            key = PauseListenHistoryKey,
            defaultValue = false,
        )
    val (pauseSearchHistory, onPauseSearchHistoryChange) =
        rememberPreference(
            key = PauseSearchHistoryKey,
            defaultValue = false,
        )
    val (disableScreenshot, onDisableScreenshotChange) =
        rememberPreference(
            key = DisableScreenshotKey,
            defaultValue = false,
        )

    var showClearListenHistoryDialog by remember {
        mutableStateOf(false)
    }

    if (showClearListenHistoryDialog) {
        DefaultDialog(
            onDismiss = { showClearListenHistoryDialog = false },
            content = {
                Text(
                    text = stringResource(R.string.clear_listen_history_confirm),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            },
            buttons = {
                IrideFolioSecondaryButton(onClick = { showClearListenHistoryDialog = false }) {
                    Text(text = stringResource(android.R.string.cancel))
                }

                IrideFolioPrimaryButton(
                    onClick = {
                        showClearListenHistoryDialog = false
                        database.query {
                            clearListenHistory()
                        }
                    }
                ) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
        )
    }

    var showClearSearchHistoryDialog by remember {
        mutableStateOf(false)
    }

    if (showClearSearchHistoryDialog) {
        DefaultDialog(
            onDismiss = { showClearSearchHistoryDialog = false },
            content = {
                Text(
                    text = stringResource(R.string.clear_search_history_confirm),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            },
            buttons = {
                IrideFolioSecondaryButton(onClick = { showClearSearchHistoryDialog = false }) {
                    Text(text = stringResource(android.R.string.cancel))
                }

                IrideFolioPrimaryButton(
                    onClick = {
                        showClearSearchHistoryDialog = false
                        database.query {
                            clearSearchHistory()
                        }
                    }
                ) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
        )
    }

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
            }
            .collectAsStateWithLifecycle()

    IridePageFrame(
        title = stringResource(R.string.privacy),
        scrollState = settingsScrollState,
        navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
        modifier = Modifier.fillMaxSize(),
        background = {
            if (mainTopGradient) {
                TopScreenGradientBackground(
                    mediaMetadata = mediaMetadata,
                    playerBackground = playerBackgroundStyle,
                )
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier.windowInsetsPadding(
                        LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 16.dp)
            ) {
                Material3SettingsGroup(
                    title = stringResource(R.string.listen_history),
                    items =
                        listOf(
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.history),
                                title = { Text(stringResource(R.string.pause_listen_history)) },
                                trailingContent = {
                                    IrideSwitch(
                                        checked = pauseListenHistory,
                                        onCheckedChange = onPauseListenHistoryChange,
                                        thumbContent = {
                                            Icon(
                                                painter =
                                                    painterResource(
                                                        id =
                                                            if (pauseListenHistory) R.drawable.check
                                                            else R.drawable.close
                                                    ),
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.size(
                                                        androidx.compose.material3.SwitchDefaults
                                                            .IconSize
                                                    ),
                                            )
                                        },
                                    )
                                },
                                onClick = { onPauseListenHistoryChange(!pauseListenHistory) },
                            ),
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.delete_history),
                                title = { Text(stringResource(R.string.clear_listen_history)) },
                                onClick = { showClearListenHistoryDialog = true },
                            ),
                        ),
                )

                if (advancedMode) {
                Spacer(modifier = Modifier.height(27.dp))
                Material3SettingsGroup(
                    title = stringResource(R.string.search_history),
                    items =
                        listOf(
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.search_off),
                                title = { Text(stringResource(R.string.pause_search_history)) },
                                trailingContent = {
                                    IrideSwitch(
                                        checked = pauseSearchHistory,
                                        onCheckedChange = onPauseSearchHistoryChange,
                                        thumbContent = {
                                            Icon(
                                                painter =
                                                    painterResource(
                                                        id =
                                                            if (pauseSearchHistory) R.drawable.check
                                                            else R.drawable.close
                                                    ),
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.size(
                                                        androidx.compose.material3.SwitchDefaults
                                                            .IconSize
                                                    ),
                                            )
                                        },
                                    )
                                },
                                onClick = { onPauseSearchHistoryChange(!pauseSearchHistory) },
                            ),
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.clear_all),
                                title = { Text(stringResource(R.string.clear_search_history)) },
                                onClick = { showClearSearchHistoryDialog = true },
                            ),
                        ),
                )
                }

                Spacer(modifier = Modifier.height(27.dp))

                Material3SettingsGroup(
                    title = stringResource(R.string.settings_section_system_short),
                    items =
                        listOf(
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.screenshot),
                                title = { Text(stringResource(R.string.disable_screenshot)) },
                                description = {
                                    Text(stringResource(R.string.disable_screenshot_desc))
                                },
                                trailingContent = {
                                    IrideSwitch(
                                        checked = disableScreenshot,
                                        onCheckedChange = onDisableScreenshotChange,
                                        thumbContent = {
                                            Icon(
                                                painter =
                                                    painterResource(
                                                        id =
                                                            if (disableScreenshot) R.drawable.check
                                                            else R.drawable.close
                                                    ),
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.size(
                                                        androidx.compose.material3.SwitchDefaults
                                                            .IconSize
                                                    ),
                                            )
                                        },
                                    )
                                },
                                onClick = { onDisableScreenshotChange(!disableScreenshot) },
                            )
                        ),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
