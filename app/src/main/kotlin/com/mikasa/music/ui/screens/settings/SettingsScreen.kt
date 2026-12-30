/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.ui.screens.settings

import android.app.Activity
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.iride.innertube.utils.parseCookieString
import com.mikasa.music.BuildConfig
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.R
import com.mikasa.music.constants.AccountChannelHandleKey
import com.mikasa.music.constants.AccountEmailKey
import com.mikasa.music.constants.AccountNameKey
import com.mikasa.music.constants.AccountPhotoUrlKey
import com.mikasa.music.constants.AdvancedModeKey
import com.mikasa.music.constants.InnerTubeCookieKey
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.IrideFolio
import com.mikasa.music.ui.component.IrideFolioMenuAction
import com.mikasa.music.ui.component.IrideFolioPrimaryButton
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily
import com.mikasa.music.ui.theme.fillSubtle
import com.mikasa.music.ui.theme.strokeCard
import com.mikasa.music.ui.theme.textPrimary
import com.mikasa.music.ui.theme.textSecondary
import com.mikasa.music.ui.utils.rememberReducedMotion
import com.mikasa.music.update.GitHubUpdateUiState
import com.mikasa.music.update.MikasaGitHubUpdateManager
import com.mikasa.music.utils.rememberPreference
import com.mikasa.music.viewmodels.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    latestVersionName: String,
    @Suppress("UNUSED_PARAMETER") activity: Activity,
    @Suppress("UNUSED_PARAMETER") snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val hasAndroidAuto = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo("com.google.android.projection.gearhead", 0)
            true
        }.getOrDefault(false)
    }

    val (advancedMode, onAdvancedModeChange) = rememberPreference(AdvancedModeKey, false)
    val (accountEmail, _) = rememberPreference(AccountEmailKey, "")
    val (accountChannelHandle, _) = rememberPreference(AccountChannelHandleKey, "")
    val (innerTubeCookie, _) = rememberPreference(InnerTubeCookieKey, "")
    val isLoggedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }
    val (accountNamePref, _) = rememberPreference(AccountNameKey, "")
    val (accountPhotoUrlPref, _) = rememberPreference(AccountPhotoUrlKey, "")

    val homeViewModel: HomeViewModel = hiltViewModel()
    val accountNameFlow by homeViewModel.accountName.collectAsState()
    val accountImageUrlFlow by homeViewModel.accountImageUrl.collectAsState()

    val accountName = if (accountNameFlow != "Guest") accountNameFlow else accountNamePref
    val accountImageUrl: String? = if (isLoggedIn) {
        accountImageUrlFlow ?: accountPhotoUrlPref.takeIf { it.isNotEmpty() }
    } else {
        null
    }

    val githubUpdateState by MikasaGitHubUpdateManager.state.collectAsStateWithLifecycle()
    val pendingGitHubTag = (githubUpdateState as? GitHubUpdateUiState.Available)?.release?.tagName
    val remoteVersionBadge = pendingGitHubTag
        ?: latestVersionName.takeIf {
            BuildConfig.UPDATER_AVAILABLE &&
                it.isNotBlank() &&
                MikasaGitHubUpdateManager.isNewerVersion(it, BuildConfig.VERSION_NAME)
        }

    val reducedMotion = rememberReducedMotion()
    val listState = rememberLazyListState()
    val gesturesEnabled = gestureNavigationEnabled()
    val insets = LocalPlayerAwareWindowInsets.current

    val navigate: (String) -> Unit = { route ->
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    IridePageLayout(
        titleRes = R.string.settings,
        state = listState,
        listModifier = Modifier.windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal)),
        contentHorizontalPadding = IrideFolio.HorizontalPadding,
        navigationIcon = if (gesturesEnabled) null else ({
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = stringResource(R.string.back),
                )
            }
        }),
        showTopBar = !gesturesEnabled,
        bottomPadding = insets.asPaddingValues().calculateBottomPadding() + 20.dp,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        menuSections = listOf(
            listOf(
                IrideFolioMenuAction(
                    label = stringResource(
                        if (advancedMode) R.string.disable_advanced_settings
                        else R.string.enable_advanced_settings,
                    ),
                    onClick = { onAdvancedModeChange(!advancedMode) },
                ),
            ),
        ),
    ) {
        if (remoteVersionBadge != null) {
            item(key = "available_update") {
                SettingsLink(
                    icon = R.drawable.update,
                    highlighted = true,
                    label = stringResource(R.string.settings_outdated),
                    detail = stringResource(R.string.settings_update_to, remoteVersionBadge),
                    onClick = {
                        if (pendingGitHubTag != null) {
                            MikasaGitHubUpdateManager.startDownload(context)
                        } else {
                            navigate(AppRoutes.SETTINGS_UPDATER)
                        }
                    },
                )
            }
        }

        item(key = "account_profile") {
            AccountProfileHeader(
                isLoggedIn = isLoggedIn,
                accountImageUrl = accountImageUrl,
                accountName = accountName.takeIf { it.isNotBlank() }
                    ?: accountChannelHandle.takeIf { it.isNotEmpty() }
                    ?: accountEmail.takeIf { it.isNotEmpty() },
                onAccount = { navigate(AppRoutes.SETTINGS_MY_ACCOUNT) },
                onLogin = { navigate("login") },
            )
        }

        item(key = "settings_mosaic") {
            SettingsMosaic(
                reducedMotion = reducedMotion,
                navigate = navigate,
            )
        }

        item(key = "settings_footer_grid") {
            SettingsFooter(
                onAi = { navigate(AppRoutes.SETTINGS_AI) },
                onPrivacy = { navigate(AppRoutes.SETTINGS_PRIVACY) },
                onAbout = { navigate(AppRoutes.SETTINGS_ABOUT) },
                onUpdater = { navigate(AppRoutes.SETTINGS_UPDATER) },
            )
        }

        item(key = "settings_secondary_links") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsLink(
                    icon = R.drawable.equalizer,
                    label = stringResource(R.string.equalizer),
                    detail = stringResource(R.string.settings_equalizer_desc),
                    onClick = { navigate(AppRoutes.SETTINGS_EQUALIZER) },
                )
                SettingsLink(
                    icon = R.drawable.backup,
                    label = stringResource(R.string.backup_restore),
                    detail = stringResource(R.string.settings_backup_restore_desc),
                    onClick = { navigate(AppRoutes.SETTINGS_BACKUP_RESTORE) },
                )
                SettingsLink(
                    icon = R.drawable.integration,
                    label = stringResource(R.string.integrations),
                    detail = stringResource(R.string.settings_integrations_desc),
                    onClick = { navigate(AppRoutes.SETTINGS_INTEGRATIONS) },
                )
                SettingsLink(
                    icon = R.drawable.graphic_eq,
                    label = stringResource(R.string.settings_engine_tools),
                    detail = stringResource(R.string.settings_engine_tools_desc),
                    onClick = { navigate(AppRoutes.ENGINE_SETTINGS) },
                )
                if (hasAndroidAuto && advancedMode) {
                    SettingsLink(
                        icon = R.drawable.ic_android_auto,
                        label = stringResource(R.string.android_auto),
                        onClick = { navigate(AppRoutes.SETTINGS_ANDROID_AUTO) },
                    )
                }
                SettingsLink(
                    icon = R.drawable.ic_iride_arrow_up_right,
                    label = stringResource(R.string.settings_github_source),
                    detail = stringResource(R.string.settings_github_source_desc),
                    onClick = {
                        uriHandler.openUri("https://github.com/santoshkumarvvv/music-engine/releases")
                    },
                )
            }
        }

        if (advancedMode) {
            item(key = "advanced_mode_banner") {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsCardSurface()
                        .padding(14.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.info),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.advanced_mode_banner),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                        color = MaterialTheme.colorScheme.textSecondary,
                    )
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && advancedMode) {
            item(key = "settings_version_footer") {
                Text(
                    text = "Mikasa v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IBMPlexMonoFontFamily),
                    color = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsLink(
    @DrawableRes icon: Int,
    label: String,
    detail: String? = null,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = null,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            )
            .settingsCardSurface()
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (highlighted) colors.primary else colors.textSecondary,
            modifier = Modifier.size(22.dp),
        )
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = settingsTitleStyle().copy(fontSize = 16.sp, letterSpacing = (-0.3).sp),
                color = colors.textPrimary,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .align(Alignment.CenterVertically),
            )
            if (!detail.isNullOrBlank()) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                    color = colors.textSecondary,
                    modifier = Modifier.align(Alignment.CenterVertically),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SettingsFooter(
    onAi: () -> Unit,
    onPrivacy: () -> Unit,
    onAbout: () -> Unit,
    onUpdater: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val twoColumns = maxWidth >= 280.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsFooterRow(
                twoColumns = twoColumns,
                start = { modifier ->
                    SettingsFooterLink(
                        modifier = modifier,
                        icon = R.drawable.ic_iride_quote,
                        label = stringResource(R.string.lyrics_translation),
                        accent = Color(0xFFEE58D7),
                        onClick = onAi,
                    )
                },
                end = { modifier ->
                    SettingsFooterLink(
                        modifier = modifier,
                        icon = R.drawable.security,
                        label = stringResource(R.string.privacy),
                        accent = Color(0xFF00CFCE),
                        onClick = onPrivacy,
                    )
                },
            )
            SettingsFooterRow(
                twoColumns = twoColumns,
                start = { modifier ->
                    SettingsFooterLink(
                        modifier = modifier,
                        icon = R.drawable.info,
                        label = stringResource(R.string.about),
                        accent = Color(0xFF7285FF),
                        onClick = onAbout,
                    )
                },
                end = { modifier ->
                    SettingsFooterLink(
                        modifier = modifier,
                        icon = R.drawable.update,
                        label = stringResource(R.string.updater),
                        accent = Color(0xFFFF4C70),
                        onClick = onUpdater,
                    )
                },
            )
        }
    }
}

@Composable
private fun SettingsFooterRow(
    twoColumns: Boolean,
    start: @Composable (Modifier) -> Unit,
    end: @Composable (Modifier) -> Unit,
) {
    if (twoColumns) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            start(Modifier.weight(0.55f).fillMaxHeight())
            end(Modifier.weight(0.45f).fillMaxHeight())
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            start(Modifier.fillMaxWidth())
            end(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SettingsFooterLink(
    modifier: Modifier,
    @DrawableRes icon: Int,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clickable(
                interactionSource = null,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            )
            .settingsCardSurface(),
    ) {
        Box(Modifier.matchParentSize()) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .wrapContentSize(Alignment.TopEnd, unbounded = true)
                    .offset(x = 10.dp, y = (-17).dp)
                    .size(54.dp),
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 14.dp, end = 12.dp, top = 36.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = settingsTitleStyle().copy(fontSize = 15.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AccountProfileHeader(
    isLoggedIn: Boolean,
    accountImageUrl: String?,
    accountName: String?,
    onAccount: () -> Unit,
    onLogin: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = null,
                indication = ripple(),
                role = Role.Button,
                onClick = onAccount,
            )
            .settingsCardSurface()
            .heightIn(min = 76.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val avatarModifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.fillSubtle)
            .border(1.dp, MaterialTheme.colorScheme.strokeCard, CircleShape)
        if (isLoggedIn && !accountImageUrl.isNullOrBlank()) {
            AsyncImage(
                model = accountImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = avatarModifier,
            )
        } else {
            Box(modifier = avatarModifier, contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.person),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = if (isLoggedIn && !accountName.isNullOrBlank()) accountName
                else stringResource(R.string.my_account),
                style = settingsTitleStyle().copy(fontSize = 19.sp, lineHeight = 23.sp),
                color = MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (isLoggedIn) stringResource(R.string.settings_account_desc)
                else stringResource(R.string.sign_in_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!isLoggedIn) {
            IrideFolioPrimaryButton(onClick = onLogin) {
                Text(text = stringResource(R.string.login))
            }
        }
    }
}
