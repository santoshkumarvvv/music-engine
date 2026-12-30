package com.mikasa.music.ui.screens.settings

import com.mikasa.music.ui.component.IrideFolioPrimaryButton
import com.mikasa.music.ui.component.IrideFolioSecondaryButton

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import com.mikasa.music.ui.theme.FolioShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.iride.innertube.YouTube
import com.iride.innertube.utils.parseCookieString
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.R
import com.mikasa.music.constants.AccountChannelHandleKey
import com.mikasa.music.constants.AccountCustomPhotoPathKey
import com.mikasa.music.constants.AccountPhotoUrlKey
import com.mikasa.music.constants.AccountEmailKey
import com.mikasa.music.constants.AccountNameKey
import com.mikasa.music.constants.AdvancedModeKey
import com.mikasa.music.constants.DataSyncIdKey
import com.mikasa.music.constants.InnerTubeCookieKey
import com.mikasa.music.constants.MainTopGradientKey
import com.mikasa.music.constants.PlayerBackgroundStyle
import com.mikasa.music.constants.PlayerBackgroundStyleKey
import com.mikasa.music.constants.UseLoginForBrowse
import com.mikasa.music.constants.VisitorDataKey
import com.mikasa.music.models.MediaMetadata
import com.mikasa.music.ui.component.DefaultDialog
import com.mikasa.music.ui.component.InfoLabel
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.EditableAccountAvatar
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageFrame
import com.mikasa.music.ui.component.IrideSwitch
import com.mikasa.music.ui.component.Material3SettingsGroup
import com.mikasa.music.ui.component.Material3SettingsItem
import com.mikasa.music.ui.component.TextFieldDialog
import com.mikasa.music.ui.component.TopScreenGradientBackground
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily
import com.mikasa.music.utils.rememberEnumPreference
import com.mikasa.music.utils.rememberPreference
import com.mikasa.music.viewmodels.AccountSettingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAccountScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accountSettingsViewModel: AccountSettingsViewModel = hiltViewModel()

    val (advancedMode, _) = rememberPreference(AdvancedModeKey, false)
    val (innerTubeCookie, onInnerTubeCookieChange) = rememberPreference(InnerTubeCookieKey, "")
    val isLoggedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }
    val (useLoginForBrowse, onUseLoginForBrowseChange) = rememberPreference(UseLoginForBrowse, true)
    val (visitorData, onVisitorDataChange) = rememberPreference(VisitorDataKey, "")
    val (dataSyncId, onDataSyncIdChange) = rememberPreference(DataSyncIdKey, "")
    val (accountNamePref, onAccountNameChange) = rememberPreference(AccountNameKey, "")
    val (accountEmail, onAccountEmailChange) = rememberPreference(AccountEmailKey, "")
    val (accountChannelHandle, onAccountChannelHandleChange) =
        rememberPreference(AccountChannelHandleKey, "")
    val (accountPhotoUrlPref, _) = rememberPreference(AccountPhotoUrlKey, "")
    val (customAccountPhotoPath, setCustomAccountPhotoPath) = rememberPreference(AccountCustomPhotoPathKey, "")
    val resolvedAvatarModel: Any? = customAccountPhotoPath.takeIf { it.isNotEmpty() } ?: accountPhotoUrlPref.takeIf { isLoggedIn && it.isNotEmpty() }

    var showToken by remember { mutableStateOf(false) }
    var showTokenEditor by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    if (showLogoutDialog) {
        DefaultDialog(
            onDismiss = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_dialog_title)) },
            content = {
                Text(
                    text = stringResource(R.string.logout_dialog_message),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            },
            buttons = {
                IrideFolioSecondaryButton(
                    onClick = {
                        scope.launch {
                            accountSettingsViewModel.clearAllLibraryData()
                            accountSettingsViewModel.logoutKeepData(
                                context,
                                onInnerTubeCookieChange,
                            )
                            showLogoutDialog = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.logout_clear))
                }
                IrideFolioPrimaryButton(
                    onClick = {
                        scope.launch {
                            accountSettingsViewModel.logoutKeepData(
                                context,
                                onInnerTubeCookieChange,
                            )
                            showLogoutDialog = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.logout_keep))
                }
            },
        )
    }

    if (showTokenEditor) {
        val text =
            """
            ***INNERTUBE COOKIE*** =$innerTubeCookie
            ***VISITOR DATA*** =$visitorData
            ***DATASYNC ID*** =$dataSyncId
            ***ACCOUNT NAME*** =$accountNamePref
            ***ACCOUNT EMAIL*** =$accountEmail
            ***ACCOUNT CHANNEL HANDLE*** =$accountChannelHandle
        """
                .trimIndent()

        TextFieldDialog(
            initialTextFieldValue = androidx.compose.ui.text.input.TextFieldValue(text),
            onDone = { data ->
                var cookie = ""
                var visitorDataValue = ""
                var dataSyncIdValue = ""
                var accountNameValue = ""
                var accountEmailValue = ""
                var accountChannelHandleValue = ""
                data.split("\n").forEach {
                    when {
                        it.startsWith("***INNERTUBE COOKIE*** =") -> cookie = it.substringAfter("=")
                        it.startsWith("***VISITOR DATA*** =") ->
                            visitorDataValue = it.substringAfter("=")
                        it.startsWith("***DATASYNC ID*** =") ->
                            dataSyncIdValue = it.substringAfter("=")
                        it.startsWith("***ACCOUNT NAME*** =") ->
                            accountNameValue = it.substringAfter("=")
                        it.startsWith("***ACCOUNT EMAIL*** =") ->
                            accountEmailValue = it.substringAfter("=")
                        it.startsWith("***ACCOUNT CHANNEL HANDLE*** =") ->
                            accountChannelHandleValue = it.substringAfter("=")
                    }
                }
                accountSettingsViewModel.saveTokenAndRestart(
                    context = context,
                    cookie = cookie,
                    visitorData = visitorDataValue,
                    dataSyncId = dataSyncIdValue,
                    accountName = accountNameValue,
                    accountEmail = accountEmailValue,
                    accountChannelHandle = accountChannelHandleValue,
                )
            },
            onDismiss = { showTokenEditor = false },
            singleLine = false,
            maxLines = 20,
            isInputValid = { fullText ->
                val cookieLine = fullText.lines().find { it.startsWith("***INNERTUBE COOKIE*** =") }
                val cookieValue =
                    cookieLine?.substringAfter("***INNERTUBE COOKIE*** =")?.trim() ?: ""
                cookieValue.isNotEmpty() && "SAPISID" in parseCookieString(cookieValue)
            },
            extraContent = {
                Spacer(Modifier.height(8.dp))
                InfoLabel(text = stringResource(R.string.token_adv_login_description))
            },
        )
    }

    val scrollState = rememberScrollState()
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
        title = stringResource(R.string.my_account),
        scrollState = scrollState,
        navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
        modifier = Modifier.fillMaxSize().background(Color.Transparent),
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
                    .padding(horizontal = 20.dp)
            ) {
                val rowIconTint: @Composable (Boolean) -> Color = { enabled ->
                    if (enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                }
                val rowTextColor: @Composable (Boolean) -> Color = { enabled ->
                    if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                }
                val rowTextStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = IBMPlexMonoFontFamily,
                        fontSize = 15.sp,
                        letterSpacing = (-0.1).sp,
                        fontWeight = FontWeight.Bold,
                    )
                val rowDividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)

                if (advancedMode) Text(
                    text = stringResource(R.string.settings_section_sync_data),
                    style =
                        MaterialTheme.typography.labelLarge.copy(
                            fontFamily = IBMPlexMonoFontFamily,
                            letterSpacing = (-0.1).sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.padding(bottom = 6.dp, top = 4.dp),
                )

                if (advancedMode) Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FolioShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .clickable(enabled = isLoggedIn) {
                                            YouTube.useLoginForBrowse = !useLoginForBrowse
                                            onUseLoginForBrowseChange(!useLoginForBrowse)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.library_music),
                                    contentDescription = null,
                                    tint = rowIconTint(isLoggedIn),
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = stringResource(R.string.other_content),
                                    style = rowTextStyle,
                                    color = rowTextColor(isLoggedIn),
                                    modifier = Modifier.weight(1f),
                                )
                                IrideSwitch(
                                    enabled = isLoggedIn,
                                    checked = useLoginForBrowse,
                                    onCheckedChange = {
                                        YouTube.useLoginForBrowse = it
                                        onUseLoginForBrowseChange(it)
                                    },
                                    thumbContent = {
                                        Icon(
                                            painter =
                                                painterResource(
                                                    if (useLoginForBrowse) R.drawable.check
                                                    else R.drawable.close
                                                ),
                                            contentDescription = null,
                                            modifier = Modifier.size(SwitchDefaults.IconSize),
                                        )
                                    },
                                )
                            }
                        HorizontalDivider(
                            color = rowDividerColor,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )

                        if (advancedMode) {
                            HorizontalDivider(
                                color = rowDividerColor,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .clickable(enabled = isLoggedIn) { showToken = !showToken }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.token),
                                    contentDescription = null,
                                    tint = rowIconTint(isLoggedIn),
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.show_token),
                                        style = rowTextStyle,
                                        color = rowTextColor(isLoggedIn),
                                    )
                                    if (isLoggedIn) {
                                        Text(
                                            text =
                                                if (showToken) stringResource(R.string.token_shown)
                                                else stringResource(R.string.token_hidden),
                                            style = MaterialTheme.typography.bodySmall,
                                            color =
                                                MaterialTheme.colorScheme.onSurface.copy(
                                                    alpha = 0.4f
                                                ),
                                        )
                                    }
                                }
                                Icon(
                                    painter =
                                        painterResource(
                                            if (showToken) R.drawable.expand_less
                                            else R.drawable.expand_more
                                        ),
                                    contentDescription = null,
                                    tint =
                                        if (!isLoggedIn) rowIconTint(false)
                                        else
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            AnimatedVisibility(
                                visible = showToken && isLoggedIn,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut(),
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    HorizontalDivider(
                                        color = rowDividerColor,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                    Row(
                                        modifier =
                                            Modifier.fillMaxWidth()
                                                .clickable { showTokenEditor = true }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.edit),
                                            contentDescription = null,
                                            tint = rowIconTint(true),
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            text = stringResource(R.string.advanced_login),
                                            style = rowTextStyle,
                                            color = rowTextColor(true),
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(
                                            painter = painterResource(R.drawable.navigate_next),
                                            contentDescription = null,
                                            tint =
                                                MaterialTheme.colorScheme.onSurface.copy(
                                                    alpha = 0.35f
                                                ),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Material3SettingsGroup(
                    items =
                        listOfNotNull(
                            Material3SettingsItem(
                                leadingContent = {
                                    EditableAccountAvatar(
                                        imageModel = resolvedAvatarModel,
                                        size = 40.dp,
                                        showEditBadge = true,
                                        onClick = { navController.navigate(AppRoutes.SETTINGS_PROFILE_PHOTO) },
                                    )
                                },
                                title = { Text(stringResource(R.string.account_profile_photo)) },
                                description = {
                                    Text(
                                        text = if (customAccountPhotoPath.isNotEmpty()) {
                                            stringResource(R.string.account_profile_photo_edit)
                                        } else {
                                            stringResource(R.string.account_profile_photo_description)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                },
                                trailingContent = {
                                    if (customAccountPhotoPath.isNotEmpty()) {
                                        IconButton(onClick = { setCustomAccountPhotoPath("") }) {
                                            Icon(
                                                painter = painterResource(R.drawable.close),
                                                contentDescription = stringResource(R.string.account_profile_photo_remove),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.navigate_next),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                },
                                onClick = { navController.navigate(AppRoutes.SETTINGS_PROFILE_PHOTO) },
                            ),
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.stats),
                                title = { Text(stringResource(R.string.stats)) },
                                trailingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.navigate_next),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                onClick = { navController.navigate("stats") },
                            ),
                            (if (advancedMode) Material3SettingsItem(
                                icon = painterResource(R.drawable.integration),
                                title = { Text(stringResource(R.string.integrations)) },
                                description = {
                                    Text(
                                        stringResource(R.string.settings_integrations_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                },
                                trailingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.navigate_next),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                onClick = { navController.navigate("settings/integrations") },
                            ) else null),
                            (if (advancedMode) Material3SettingsItem(
                                icon = painterResource(R.drawable.security),
                                title = { Text(stringResource(R.string.privacy)) },
                                description = {
                                    Text(
                                        stringResource(R.string.settings_privacy_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                },
                                trailingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.navigate_next),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                onClick = { navController.navigate("settings/privacy") },
                            ) else null),
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.download),
                                title = { Text(stringResource(R.string.music_import_title)) },
                                description = {
                                    Text(
                                        stringResource(R.string.music_import_description),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                },
                                trailingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.navigate_next),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                onClick = { navController.navigate("music_import") },
                            ),
                        ),
                    useLowContrast = true,
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoggedIn) {
                    Material3SettingsGroup(
                        items =
                            listOf(
                                Material3SettingsItem(
                                    leadingContent = {
                                        Box(
                                            modifier =
                                                Modifier.size(40.dp)
                                                    .clip(FolioShape(12.dp))
                                                    .background(
                                                        MaterialTheme.colorScheme.error.copy(
                                                            alpha = 0.1f
                                                        )
                                                    ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.logout),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = stringResource(R.string.action_logout),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    onClick = { showLogoutDialog = true },
                                )
                            ),
                        useLowContrast = true,
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
