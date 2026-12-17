/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.metrolist.music.ui.screens.settings

import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.offline.Download
import androidx.navigation.NavController
import coil3.SingletonImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import com.iride.innertube.utils.parseCookieString
import com.metrolist.innertube.BuildConfig
import com.metrolist.innertube.R
import com.metrolist.music.LocalDownloadUtil
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.constants.AccountChannelHandleKey
import com.metrolist.music.constants.AccountEmailKey
import com.metrolist.music.constants.AccountNameKey
import com.metrolist.music.constants.AccountPhotoUrlKey
import com.metrolist.music.constants.AudioNormalizationKey
import com.metrolist.music.constants.AudioQuality
import com.metrolist.music.constants.AudioQualityKey
import com.metrolist.music.constants.CrossfadeDurationKey
import com.metrolist.music.constants.CrossfadeEnabledKey
import com.metrolist.music.constants.InnerTubeCookieKey
import com.metrolist.music.ui.component.IrideFolioAlertDialog
import com.metrolist.music.ui.component.IrideFolioPrimaryButton
import com.metrolist.music.ui.component.IrideFolioSecondaryButton
import com.metrolist.music.ui.component.IridePageBackButton
import com.metrolist.music.ui.component.IridePageLayout
import com.metrolist.music.ui.component.IrideSlider
import com.metrolist.music.ui.component.IrideSwitch
import com.metrolist.music.ui.component.gestureNavigationEnabled
import com.metrolist.music.ui.theme.FolioShape
import com.metrolist.music.ui.theme.IBMPlexMonoFontFamily
import com.metrolist.music.utils.AppUpdateChecker
import com.metrolist.music.utils.AppUpdateUiState
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import com.metrolist.music.viewmodels.AccountSettingsViewModel
import com.metrolist.music.viewmodels.HomeViewModel
import com.metrolist.music.viewmodels.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private val HubCardBackground = Color(0xFF121212)
private val HubCardBorder = Color(0xFF262626)
private val HubChipSelectedBackground = Color(0xFF262626)
private val HubChipUnselectedBackground = Color(0xFF1A1A1A)
private val HubSignedInDot = Color(0xFF34C759)
private val HubSignedOutAmber = Color(0xFFE09F3E)

@OptIn(ExperimentalCoilApi::class)
@Composable
fun UnifiedSettingsHubScreen(
    navController: NavController,
    initialSection: String? = null,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    val homeViewModel: HomeViewModel = hiltViewModel()
    val accountSettingsViewModel: AccountSettingsViewModel = hiltViewModel()
    val mainViewModel: MainViewModel = hiltViewModel()

    val (innerTubeCookie, onInnerTubeCookieChange) = rememberPreference(InnerTubeCookieKey, "")
    val isSignedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }
    val (accountNamePref, _) = rememberPreference(AccountNameKey, "")
    val (accountEmailPref, _) = rememberPreference(AccountEmailKey, "")
    val (accountHandlePref, _) = rememberPreference(AccountChannelHandleKey, "")
    val (accountPhotoPref, _) = rememberPreference(AccountPhotoUrlKey, "")

    val accountNameFlow by homeViewModel.accountName.collectAsStateWithLifecycle()
    val accountImageFlow by homeViewModel.accountImageUrl.collectAsStateWithLifecycle()
    val displayName = (if (accountNameFlow.isNotBlank() && accountNameFlow != "Guest") accountNameFlow else accountNamePref).trim()
    val displayPhoto = accountImageFlow ?: accountPhotoPref.takeIf { it.isNotBlank() }
    val displaySecondary = accountHandlePref.takeIf { it.isNotBlank() }
        ?: accountEmailPref.takeIf { it.isNotBlank() }

    val (audioQuality, onAudioQualityChange) = rememberEnumPreference(AudioQualityKey, AudioQuality.AUTO)
    val (crossfadeEnabled, onCrossfadeEnabledChange) = rememberPreference(CrossfadeEnabledKey, false)
    val (crossfadeDuration, onCrossfadeDurationChange) = rememberPreference(CrossfadeDurationKey, 5f)
    val (audioNormalization, onAudioNormalizationChange) = rememberPreference(AudioNormalizationKey, true)

    var trackExpanded by rememberSaveable(initialSection) {
        mutableStateOf(initialSection == "track")
    }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }

    val downloadUtil = LocalDownloadUtil.current
    val downloadsMap by downloadUtil.downloads.collectAsState()
    val downloadedTrackCount = remember(downloadsMap) {
        downloadsMap.values.count { it.state == Download.STATE_COMPLETED }
    }

    val playerConnection = LocalPlayerConnection.current
    val imageDiskCache = remember(context) { SingletonImageLoader.get(context).diskCache }
    var totalCacheBytes by remember { mutableLongStateOf(0L) }

    LaunchedEffect(playerConnection, imageDiskCache) {
        while (isActive) {
            val imageBytes = runCatching { imageDiskCache?.size ?: 0L }.getOrDefault(0L)
            val playerBytes = runCatching { playerConnection?.service?.playerCache?.cacheSpace ?: 0L }.getOrDefault(0L)
            totalCacheBytes = imageBytes + playerBytes
            kotlinx.coroutines.delay(1_000L)
        }
    }

    val updateState by mainViewModel.updateState.collectAsStateWithLifecycle()
    val isCheckingUpdates by mainViewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val latestVersionName by mainViewModel.latestVersionName.collectAsStateWithLifecycle()
    val hasNewerRelease = remember(latestVersionName) {
        AppUpdateChecker.isRemoteNewer(BuildConfig.VERSION_NAME, latestVersionName)
    }

    val listState = rememberLazyListState()
    LaunchedEffect(initialSection) {
        val targetIndex = when (initialSection) {
            "account" -> 1
            "spotify" -> 2
            "apple" -> 3
            "track" -> 4
            "storage" -> 5
            "update" -> 6
            "about" -> 7
            else -> null
        }
        if (targetIndex != null) {
            listState.scrollToItem(targetIndex)
        }
    }

    if (showSignOutDialog) {
        IrideFolioAlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(stringResource(R.string.account_sign_out)) },
            text = { Text(stringResource(R.string.logout_dialog_message)) },
            dismissButton = {
                IrideFolioSecondaryButton(
                    onClick = {
                        scope.launch {
                            accountSettingsViewModel.logoutAndClearSyncedContent(
                                context,
                                onInnerTubeCookieChange,
                            )
                            showSignOutDialog = false
                        }
                    },
                ) {
                    Text(stringResource(R.string.logout_clear))
                }
            },
            confirmButton = {
                IrideFolioPrimaryButton(
                    onClick = {
                        scope.launch {
                            accountSettingsViewModel.logoutKeepData(
                                context,
                                onInnerTubeCookieChange,
                            )
                            showSignOutDialog = false
                        }
                    },
                ) {
                    Text(stringResource(R.string.logout_keep))
                }
            },
        )
    }

    if (showClearCacheDialog) {
        IrideFolioAlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text(stringResource(R.string.settings_clear_cache_confirm_title)) },
            text = { Text(stringResource(R.string.settings_clear_cache_confirm_body)) },
            dismissButton = {
                IrideFolioSecondaryButton(onClick = { showClearCacheDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
            confirmButton = {
                IrideFolioPrimaryButton(
                    onClick = {
                        showClearCacheDialog = false
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                runCatching { imageDiskCache?.clear() }
                                val pCache = playerConnection?.service?.playerCache
                                if (pCache != null) {
                                    runCatching {
                                        pCache.keys.toList().forEach { key ->
                                            pCache.removeResource(key)
                                        }
                                    }
                                }
                            }
                            totalCacheBytes = 0L
                            Toast.makeText(
                                context,
                                context.getString(R.string.settings_cache_cleared_toast),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                ) {
                    Text(stringResource(R.string.settings_clear_cache_action))
                }
            },
        )
    }

    val bottomClearance = LocalPlayerAwareWindowInsets.current
        .asPaddingValues()
        .calculateBottomPadding() + 24.dp

    IridePageLayout(
        titleRes = R.string.settings_hub_title,
        state = listState,
        showTopBar = true,
        navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        background = {
            Box(Modifier.fillMaxSize().background(Color.Black))
        },
        contentHorizontalPadding = 20.dp,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        bottomPadding = bottomClearance,
    ) {
        // 1. Google / YouTube Account Card
        item(key = "hub_account") {
            HubCard(
                modifier = Modifier.windowInsetsPadding(
                    LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.size(46.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF1E1E1E))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape),
                        ) {
                            if (isSignedIn && !displayPhoto.isNullOrBlank()) {
                                AsyncImage(
                                    model = displayPhoto,
                                    contentDescription = stringResource(R.string.cd_account_avatar),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.person),
                                    contentDescription = stringResource(R.string.cd_account_avatar),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(HubCardBackground)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .then(
                                    if (isSignedIn) {
                                        Modifier.background(HubSignedInDot)
                                    } else {
                                        Modifier
                                            .background(HubCardBackground)
                                            .border(1.5.dp, HubSignedOutAmber, CircleShape)
                                    }
                                )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSignedIn && displayName.isNotBlank()) {
                                displayName
                            } else {
                                stringResource(R.string.settings_google_youtube_account)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = when {
                                isSignedIn && !displaySecondary.isNullOrBlank() -> displaySecondary
                                isSignedIn -> stringResource(R.string.account_signed_in)
                                else -> stringResource(R.string.account_not_signed_in)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                            color = if (isSignedIn) Color.White.copy(alpha = 0.72f) else HubSignedOutAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    val accountActionLabel = stringResource(
                        if (isSignedIn) R.string.account_sign_out else R.string.account_sign_in
                    )
                    if (isSignedIn) {
                        IrideFolioSecondaryButton(
                            onClick = { showSignOutDialog = true },
                            modifier = Modifier.semantics { contentDescription = accountActionLabel },
                        ) {
                            Text(accountActionLabel, maxLines = 1)
                        }
                    } else {
                        IrideFolioPrimaryButton(
                            onClick = { navController.navigate("login") },
                            modifier = Modifier.semantics { contentDescription = accountActionLabel },
                        ) {
                            Text(accountActionLabel, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 2. Spotify Connect Card (Coming soon)
        item(key = "hub_spotify") {
            ComingSoonServiceCard(
                iconRes = R.drawable.ic_spotify,
                title = stringResource(R.string.settings_spotify_connect),
                subtitle = stringResource(R.string.settings_spotify_connect_desc),
                badgeText = stringResource(R.string.music_import_soon),
            )
        }

        // 3. Apple Music Connect Card (Coming soon)
        item(key = "hub_apple_music") {
            ComingSoonServiceCard(
                iconRes = R.drawable.ic_apple_music,
                title = stringResource(R.string.settings_apple_music_connect),
                subtitle = stringResource(R.string.settings_apple_music_connect_desc),
                badgeText = stringResource(R.string.music_import_soon),
            )
        }

        // 4. Track Preferences Card
        item(key = "hub_track_preferences") {
            val qualityLabel = audioQualityLabel(audioQuality)
            val expandLabel = stringResource(
                if (trackExpanded) R.string.cd_collapse_section else R.string.cd_expand_section,
                stringResource(R.string.settings_track_preferences),
            )
            HubCard(
                modifier = Modifier.animateContentSize(animationSpec = tween(durationMillis = 220)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FolioShape(12.dp))
                        .semantics { contentDescription = expandLabel }
                        .clickable(
                            role = Role.Button,
                            onClickLabel = expandLabel,
                            onClick = { trackExpanded = !trackExpanded },
                        )
                        .padding(vertical = 2.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.tune),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_track_preferences),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.settings_track_preferences_summary, qualityLabel),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                    Icon(
                        painter = painterResource(
                            if (trackExpanded) R.drawable.expand_less else R.drawable.expand_more
                        ),
                        contentDescription = expandLabel,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = HubCardBorder, thickness = 1.dp)
                Spacer(Modifier.height(12.dp))

                val crossfadeTitle = stringResource(R.string.settings_crossfade_label)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) { contentDescription = crossfadeTitle }
                        .clickable(
                            role = Role.Switch,
                            onClick = { onCrossfadeEnabledChange(!crossfadeEnabled) },
                        ),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = crossfadeTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(R.string.settings_crossfade_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    IrideSwitch(
                        checked = crossfadeEnabled,
                        onCheckedChange = onCrossfadeEnabledChange,
                    )
                }

                AnimatedVisibility(
                    visible = trackExpanded,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                    ) {
                        HorizontalDivider(color = HubCardBorder, thickness = 1.dp)

                        Text(
                            text = stringResource(R.string.settings_audio_quality_label),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            AudioQuality.entries.forEach { option ->
                                val selected = option == audioQuality
                                val label = audioQualityLabel(option)
                                Surface(
                                    onClick = { onAudioQualityChange(option) },
                                    shape = FolioShape(12.dp),
                                    color = if (selected) HubChipSelectedBackground else HubChipUnselectedBackground,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) Color.White.copy(alpha = 0.55f) else HubCardBorder,
                                    ),
                                    modifier = Modifier.semantics {
                                        contentDescription = label
                                    },
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        if (crossfadeEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                val seconds = crossfadeDuration.roundToInt().coerceIn(1, 15)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = stringResource(R.string.crossfade_duration),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = pluralStringResource(R.plurals.seconds, seconds, seconds),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                                        color = Color.White.copy(alpha = 0.72f),
                                    )
                                }
                                IrideSlider(
                                    value = crossfadeDuration.coerceIn(1f, 15f),
                                    onValueChange = onCrossfadeDurationChange,
                                    valueRange = 1f..15f,
                                    steps = 13,
                                )
                            }
                        }

                        val normLabel = stringResource(R.string.audio_normalization)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) { contentDescription = normLabel }
                                .clickable(
                                    role = Role.Switch,
                                    onClick = { onAudioNormalizationChange(!audioNormalization) },
                                ),
                        ) {
                            Text(
                                text = normLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            IrideSwitch(
                                checked = audioNormalization,
                                onCheckedChange = onAudioNormalizationChange,
                            )
                        }

                        val eqLabel = stringResource(R.string.settings_equalizer_entry)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(FolioShape(12.dp))
                                .semantics { contentDescription = eqLabel }
                                .clickable(
                                    role = Role.Button,
                                    onClick = { navController.navigate("settings/equalizer") },
                                )
                                .padding(vertical = 6.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.equalizer),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = eqLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_right),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // 5. Data & Storage Card
        item(key = "hub_storage") {
            val formattedCacheSize = remember(totalCacheBytes, context) {
                Formatter.formatShortFileSize(context, totalCacheBytes)
            }
            val clearCacheLabel = stringResource(R.string.settings_clear_cache_action)
            val backupLabel = stringResource(R.string.settings_backup_restore_entry)

            HubCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.storage),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_data_storage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.settings_downloaded_songs_count, downloadedTrackCount),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Text(
                            text = stringResource(R.string.settings_cache_size_label, formattedCacheSize),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                    IrideFolioSecondaryButton(
                        onClick = { showClearCacheDialog = true },
                        modifier = Modifier.semantics { contentDescription = clearCacheLabel },
                    ) {
                        Text(clearCacheLabel, maxLines = 1)
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = HubCardBorder, thickness = 1.dp)
                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FolioShape(12.dp))
                        .semantics { contentDescription = backupLabel }
                        .clickable(
                            role = Role.Button,
                            onClick = { navController.navigate("settings/backup_restore") },
                        )
                        .padding(vertical = 8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.backup),
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = backupLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // 6. Update Card
        item(key = "hub_update") {
            val checkLabel = stringResource(R.string.settings_check_updates)
            val statusText = when (val st = updateState) {
                is AppUpdateUiState.Downloading ->
                    stringResource(R.string.settings_update_downloading, st.progressPercent)
                is AppUpdateUiState.Verifying ->
                    stringResource(R.string.update_dialog_title_verifying)
                is AppUpdateUiState.ReadyToInstall ->
                    stringResource(R.string.settings_update_ready)
                is AppUpdateUiState.Available ->
                    stringResource(R.string.settings_update_found, st.release.versionName)
                is AppUpdateUiState.Error -> st.message
                is AppUpdateUiState.Hidden -> when {
                    isCheckingUpdates -> stringResource(R.string.settings_checking_updates)
                    hasNewerRelease -> stringResource(R.string.settings_update_found, latestVersionName)
                    else -> stringResource(R.string.settings_up_to_date)
                }
            }

            HubCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.update),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_update_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.settings_installed_version, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasNewerRelease || updateState is AppUpdateUiState.Available) {
                                HubSignedInDot
                            } else {
                                Color.White.copy(alpha = 0.6f)
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IrideFolioPrimaryButton(
                        onClick = { mainViewModel.checkForUpdatesManually() },
                        enabled = !isCheckingUpdates,
                        modifier = Modifier.semantics { contentDescription = checkLabel },
                    ) {
                        if (isCheckingUpdates) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.Black,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Text(checkLabel, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 7. About Card
        item(key = "hub_about") {
            val licenseLabel = stringResource(R.string.settings_about_license)
            val licenseUrl = stringResource(R.string.mikasa_license_url)
            val repoLabel = stringResource(R.string.settings_about_repo)
            val repoUrl = stringResource(R.string.mikasa_repo_url)

            HubCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = FolioShape(14.dp),
                        color = Color(0xFF1A1A1A),
                        border = BorderStroke(1.dp, HubCardBorder),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(R.drawable.ic_logo),
                                contentDescription = stringResource(R.string.app_name),
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_about_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.settings_about_subtitle, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = HubCardBorder, thickness = 1.dp)
                Spacer(Modifier.height(8.dp))

                AboutLinkRow(
                    iconRes = R.drawable.info,
                    title = licenseLabel,
                    subtitle = stringResource(R.string.settings_about_license_desc),
                    onClick = { uriHandler.openUri(licenseUrl) },
                )

                HorizontalDivider(
                    color = HubCardBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 4.dp),
                )

                AboutLinkRow(
                    iconRes = R.drawable.github,
                    title = repoLabel,
                    subtitle = stringResource(R.string.settings_about_repo_desc),
                    onClick = { uriHandler.openUri(repoUrl) },
                )
            }
        }
    }
}

@Composable
private fun HubCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FolioShape(20.dp),
        color = HubCardBackground,
        border = BorderStroke(1.dp, HubCardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content,
        )
    }
}

@Composable
private fun ComingSoonServiceCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    badgeText: String,
) {
    HubCard(
        modifier = Modifier.semantics {
            contentDescription = "$title, $badgeText"
            stateDescription = badgeText
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1C1C1C))
                    .border(1.dp, HubCardBorder, CircleShape),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.58f),
                )
            }
            Box(
                modifier = Modifier
                    .clip(FolioShape(999.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, HubCardBorder, FolioShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = IBMPlexMonoFontFamily,
                        fontSize = 11.sp,
                    ),
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AboutLinkRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(FolioShape(12.dp))
            .semantics { contentDescription = "$title, $subtitle" }
            .clickable(
                role = Role.Button,
                onClickLabel = title,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = IBMPlexMonoFontFamily),
                color = Color.White.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_iride_arrow_up_right),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun audioQualityLabel(quality: AudioQuality): String = when (quality) {
    AudioQuality.AUTO -> stringResource(R.string.audio_quality_auto)
    AudioQuality.HIGH -> stringResource(R.string.audio_quality_high)
    AudioQuality.HIGHEST -> stringResource(R.string.audio_quality_highest)
    AudioQuality.LOW -> stringResource(R.string.audio_quality_low)
}
