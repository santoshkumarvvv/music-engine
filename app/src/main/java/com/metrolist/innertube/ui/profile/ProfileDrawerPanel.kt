package com.metrolist.innertube.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.constants.AudioQuality
import com.metrolist.innertube.constants.PreferredLyricsProvider
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private val ConnectedGreen = Color(0xFF34D399)
private val GoogleAccent = Color(0xFF60A5FA)
private val AppleAccent = Color(0xFFFB7185)
private val SpotifyAccent = Color(0xFF4ADE80)
private val AiProviderChoices = listOf("Gemini", "OpenAI", "OpenRouter", "Custom", "None")

/**
 * Self-contained overlay host rendering:
 * 1) A compact circular profile avatar dot in the top-right corner of the Home screen.
 * 2) A full-height right-edge slide-in drawer panel with Account Hub, Consolidated Settings
 *    (bound directly to existing PreferenceKeys + AiPreferences), Storage bar, and version row.
 */
@Composable
fun ProfileDrawerOverlayHost(
    versionName: String,
    showProfileAvatar: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { ProfilePanelRepository(context) }
    val uiState by repository.stateFlow.collectAsState(initial = ProfilePanelUiState())

    var isPanelOpen by remember { mutableStateOf(false) }
    var activeAuthProvider by remember { mutableStateOf<ProfileAccountProvider?>(null) }
    var storageStats by remember { mutableStateOf(ProfileStorageStats()) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    val animatedDragOffset by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = tween(durationMillis = 120),
        label = "profile_drawer_drag_offset",
    )

    LaunchedEffect(isPanelOpen) {
        if (isPanelOpen) {
            dragOffsetPx = 0f
            storageStats = ProfilePanelStorage.compute(context)
        }
    }

    BackHandler(enabled = isPanelOpen) {
        isPanelOpen = false
        dragOffsetPx = 0f
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Top-right circular profile avatar on Home screen (non-overlapping with existing header icons)
        if (showProfileAvatar && !isPanelOpen) {
            ProfileAvatarDot(
                initial = uiState.avatarInitial,
                isConnected = uiState.anyAccountConnected,
                onClick = { isPanelOpen = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 18.dp, end = 108.dp),
            )
        }

        // 2. Semi-transparent dark scrim behind right-side drawer (tap to close)
        AnimatedVisibility(
            visible = isPanelOpen,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(200)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            isPanelOpen = false
                            dragOffsetPx = 0f
                        },
                    ),
            )
        }

        // 3. Full-height right-edge slide-in drawer panel with right-swipe dismiss
        AnimatedVisibility(
            visible = isPanelOpen,
            enter = slideInHorizontally(
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> fullWidth },
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> fullWidth },
            ),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 380.dp)
                    .fillMaxHeight()
                    .offset { IntOffset(animatedDragOffset.roundToInt(), 0) }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (dragOffsetPx > 140f) {
                                    isPanelOpen = false
                                }
                                dragOffsetPx = 0f
                            },
                            onDragCancel = {
                                dragOffsetPx = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                dragOffsetPx = (dragOffsetPx + dragAmount).coerceAtLeast(0f)
                            },
                        )
                    },
                color = Color(0xFA0C0B0F),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
                shadowElevation = 24.dp,
            ) {
                ProfileDrawerContent(
                    versionName = versionName,
                    uiState = uiState,
                    storageStats = storageStats,
                    onClose = {
                        isPanelOpen = false
                        dragOffsetPx = 0f
                    },
                    onConnectProvider = { provider -> activeAuthProvider = provider },
                    onDisconnectProvider = { provider ->
                        scope.launch {
                            when (provider) {
                                ProfileAccountProvider.GOOGLE -> repository.disconnectGoogle()
                                ProfileAccountProvider.APPLE_MUSIC -> repository.setAppleMusicConnected(false)
                                ProfileAccountProvider.SPOTIFY -> repository.setSpotifyConnected(false)
                            }
                        }
                    },
                    onSelectAudioQuality = { quality ->
                        scope.launch { repository.setAudioQuality(quality) }
                    },
                    onToggleCrossfade = { enabled ->
                        scope.launch { repository.setCrossfadeEnabled(enabled) }
                    },
                    onChangeCrossfadeDuration = { sec ->
                        scope.launch { repository.setCrossfadeDuration(sec) }
                    },
                    onToggleCrossfadeGapless = { gapless ->
                        scope.launch { repository.setCrossfadeGapless(gapless) }
                    },
                    onToggleShowLyrics = { enabled ->
                        scope.launch { repository.setShowLyrics(enabled) }
                    },
                    onToggleLyricsAutoScroll = { enabled ->
                        scope.launch { repository.setLyricsAutoScroll(enabled) }
                    },
                    onToggleLyricsTapToSeek = { enabled ->
                        scope.launch { repository.setLyricsTapToSeek(enabled) }
                    },
                    onSelectLyricsProvider = { provider ->
                        scope.launch { repository.setPreferredLyricsProvider(provider) }
                    },
                    onToggleLrcLib = { enabled -> scope.launch { repository.setLrcLibEnabled(enabled) } },
                    onToggleBetterLyrics = { enabled -> scope.launch { repository.setBetterLyricsEnabled(enabled) } },
                    onToggleKugou = { enabled -> scope.launch { repository.setKugouEnabled(enabled) } },
                    onToggleLyricsPlus = { enabled -> scope.launch { repository.setLyricsPlusEnabled(enabled) } },
                    onSelectAiProvider = { providerName ->
                        scope.launch { repository.setAiProvider(providerName) }
                    },
                    onSaveAiKeys = { apiKey, model, baseUrl, deeplKey, geniusToken ->
                        scope.launch {
                            repository.saveAiKeys(
                                apiKey = apiKey,
                                model = model,
                                baseUrl = baseUrl,
                                deeplKey = deeplKey,
                                geniusToken = geniusToken,
                            )
                        }
                    },
                )
            }
        }
    }

    val providerForDialog = activeAuthProvider
    if (providerForDialog != null) {
        ProfileAccountAuthDialog(
            provider = providerForDialog,
            repository = repository,
            onDismiss = { activeAuthProvider = null },
        )
    }
}

@Composable
private fun ProfileAvatarDot(
    initial: String?,
    isConnected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MikasaColors.SurfaceElevated)
            .border(
                width = 1.4.dp,
                color = if (isConnected) MikasaColors.RedBright else MaterialTheme.colorScheme.strokeCard,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (!initial.isNullOrBlank()) {
            Text(
                text = initial,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
                color = Color.White,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "Profile",
                tint = MaterialTheme.colorScheme.textPrimary,
                modifier = Modifier.size(19.dp),
            )
        }
        if (isConnected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ConnectedGreen)
                    .border(1.dp, MikasaColors.PureBlack, CircleShape),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileDrawerContent(
    versionName: String,
    uiState: ProfilePanelUiState,
    storageStats: ProfileStorageStats,
    onClose: () -> Unit,
    onConnectProvider: (ProfileAccountProvider) -> Unit,
    onDisconnectProvider: (ProfileAccountProvider) -> Unit,
    onSelectAudioQuality: (AudioQuality) -> Unit,
    onToggleCrossfade: (Boolean) -> Unit,
    onChangeCrossfadeDuration: (Float) -> Unit,
    onToggleCrossfadeGapless: (Boolean) -> Unit,
    onToggleShowLyrics: (Boolean) -> Unit,
    onToggleLyricsAutoScroll: (Boolean) -> Unit,
    onToggleLyricsTapToSeek: (Boolean) -> Unit,
    onSelectLyricsProvider: (PreferredLyricsProvider) -> Unit,
    onToggleLrcLib: (Boolean) -> Unit,
    onToggleBetterLyrics: (Boolean) -> Unit,
    onToggleKugou: (Boolean) -> Unit,
    onToggleLyricsPlus: (Boolean) -> Unit,
    onSelectAiProvider: (String) -> Unit,
    onSaveAiKeys: (String, String, String, String, String) -> Unit,
) {
    var localCrossfadeSec by remember(uiState.crossfadeDurationSec) {
        mutableFloatStateOf(uiState.crossfadeDurationSec)
    }
    var aiApiKeyDraft by remember(uiState.aiApiKey) { mutableStateOf(uiState.aiApiKey) }
    var aiModelDraft by remember(uiState.aiModel) { mutableStateOf(uiState.aiModel) }
    var aiBaseUrlDraft by remember(uiState.aiBaseUrl) { mutableStateOf(uiState.aiBaseUrl) }
    var deeplKeyDraft by remember(uiState.deeplApiKey) { mutableStateOf(uiState.deeplApiKey) }
    var geniusTokenDraft by remember(uiState.geniusApiToken) { mutableStateOf(uiState.geniusApiToken) }
    var showSecretKeys by remember { mutableStateOf(false) }
    var aiSavedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Drawer Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MIKASA CONTROL HUB",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MikasaColors.RedBright,
                )
                Text(
                    text = uiState.googleName.ifBlank { "Profile & Settings" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close panel",
                    tint = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }

        HorizontalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.strokeItemSoft)

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ======================== SECTION 1: ACCOUNT HUB ========================
            item(key = "section_account_hub") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanelSectionHeader(title = "Account Hub")
                    AccountProviderCard(
                        serviceName = "Google",
                        icon = Icons.Rounded.AccountCircle,
                        accentColor = GoogleAccent,
                        connected = uiState.googleConnected,
                        connectedEmail = uiState.googleEmail.ifBlank {
                            uiState.googleHandle.ifBlank { uiState.googleName.ifBlank { "Connected" } }
                        },
                        onConnect = { onConnectProvider(ProfileAccountProvider.GOOGLE) },
                        onDisconnect = { onDisconnectProvider(ProfileAccountProvider.GOOGLE) },
                    )
                    AccountProviderCard(
                        serviceName = "Apple Music",
                        icon = Icons.Rounded.Album,
                        accentColor = AppleAccent,
                        connected = uiState.appleMusicConnected,
                        connectedEmail = "Apple Music library linked",
                        onConnect = { onConnectProvider(ProfileAccountProvider.APPLE_MUSIC) },
                        onDisconnect = { onDisconnectProvider(ProfileAccountProvider.APPLE_MUSIC) },
                    )
                    AccountProviderCard(
                        serviceName = "Spotify",
                        icon = Icons.Rounded.GraphicEq,
                        accentColor = SpotifyAccent,
                        connected = uiState.spotifyConnected,
                        connectedEmail = "Spotify library linked",
                        onConnect = { onConnectProvider(ProfileAccountProvider.SPOTIFY) },
                        onDisconnect = { onDisconnectProvider(ProfileAccountProvider.SPOTIFY) },
                    )
                }
            }

            // ======================== SECTION 2: SETTINGS ========================
            item(key = "section_audio_quality") {
                PanelCardContainer {
                    PanelSectionHeader(title = "Audio Quality")
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AudioQuality.entries.forEach { quality ->
                            val selected = uiState.audioQuality == quality
                            val label = when (quality) {
                                AudioQuality.AUTO -> "Auto"
                                AudioQuality.HIGH -> "High"
                                AudioQuality.HIGHEST -> "Highest"
                                AudioQuality.LOW -> "Low"
                            }
                            PanelChoiceChip(
                                label = label,
                                selected = selected,
                                onClick = { onSelectAudioQuality(quality) },
                            )
                        }
                    }
                }
            }

            item(key = "section_crossfade") {
                PanelCardContainer {
                    PanelSectionHeader(title = "Crossfade")
                    Spacer(Modifier.height(8.dp))
                    PanelSwitchRow(
                        title = "Enable Crossfade",
                        subtitle = "Smooth equal-power transition between tracks",
                        checked = uiState.crossfadeEnabled,
                        onCheckedChange = onToggleCrossfade,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Duration",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.textPrimary,
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f s", localCrossfadeSec),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MikasaColors.RedBright,
                        )
                    }
                    Slider(
                        value = localCrossfadeSec,
                        onValueChange = { localCrossfadeSec = it },
                        onValueChangeFinished = { onChangeCrossfadeDuration(localCrossfadeSec) },
                        valueRange = 0f..12f,
                        steps = 23,
                        enabled = uiState.crossfadeEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = MikasaColors.RedBright,
                            activeTrackColor = MikasaColors.RedPrimary,
                            inactiveTrackColor = Color.White.copy(alpha = 0.14f),
                        ),
                    )
                    PanelSwitchRow(
                        title = "Gapless Playback",
                        subtitle = "Avoid silence on continuous albums",
                        checked = uiState.crossfadeGapless,
                        onCheckedChange = onToggleCrossfadeGapless,
                    )
                }
            }

            item(key = "section_lyrics") {
                PanelCardContainer {
                    PanelSectionHeader(title = "Lyrics")
                    Spacer(Modifier.height(8.dp))
                    PanelSwitchRow(
                        title = "Show Synced Lyrics",
                        subtitle = "Display live lyrics on Now Playing",
                        checked = uiState.showLyrics,
                        onCheckedChange = onToggleShowLyrics,
                    )
                    PanelSwitchRow(
                        title = "Auto-Scroll Sync",
                        subtitle = "Follow active line with playback",
                        checked = uiState.lyricsAutoScroll,
                        onCheckedChange = onToggleLyricsAutoScroll,
                    )
                    PanelSwitchRow(
                        title = "Tap Line to Seek",
                        subtitle = "Jump playback position by tapping a line",
                        checked = uiState.lyricsTapToSeek,
                        onCheckedChange = onToggleLyricsTapToSeek,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "PREFERRED PROVIDER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            letterSpacing = 1.sp,
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PreferredLyricsProvider.entries.forEach { provider ->
                            val label = when (provider) {
                                PreferredLyricsProvider.LRCLIB -> "LRCLIB"
                                PreferredLyricsProvider.KUGOU -> "KuGou"
                                PreferredLyricsProvider.BETTER_LYRICS -> "BetterLyrics"
                                PreferredLyricsProvider.PAXSENIX -> "Paxsenix"
                            }
                            PanelChoiceChip(
                                label = label,
                                selected = uiState.preferredLyricsProvider == provider,
                                onClick = { onSelectLyricsProvider(provider) },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    PanelSwitchRow(
                        title = "LRCLIB Sync",
                        subtitle = null,
                        checked = uiState.enableLrcLib,
                        onCheckedChange = onToggleLrcLib,
                    )
                    PanelSwitchRow(
                        title = "BetterLyrics Sync",
                        subtitle = null,
                        checked = uiState.enableBetterLyrics,
                        onCheckedChange = onToggleBetterLyrics,
                    )
                    PanelSwitchRow(
                        title = "KuGou Lyrics",
                        subtitle = null,
                        checked = uiState.enableKugou,
                        onCheckedChange = onToggleKugou,
                    )
                    PanelSwitchRow(
                        title = "LyricsPlus",
                        subtitle = null,
                        checked = uiState.enableLyricsPlus,
                        onCheckedChange = onToggleLyricsPlus,
                    )
                }
            }

            item(key = "section_ai_keys") {
                PanelCardContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PanelSectionHeader(title = "AI Keys")
                        IconButton(
                            onClick = { showSecretKeys = !showSecretKeys },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = if (showSecretKeys) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle key visibility",
                                tint = MaterialTheme.colorScheme.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AiProviderChoices.forEach { providerName ->
                            PanelChoiceChip(
                                label = providerName,
                                selected = uiState.aiProviderName.equals(providerName, ignoreCase = true),
                                onClick = {
                                    aiSavedBanner = false
                                    onSelectAiProvider(providerName)
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PanelKeyTextField(
                        label = "Primary AI API Key",
                        value = aiApiKeyDraft,
                        onValueChange = {
                            aiApiKeyDraft = it
                            aiSavedBanner = false
                        },
                        isSecret = !showSecretKeys,
                    )
                    Spacer(Modifier.height(8.dp))
                    PanelKeyTextField(
                        label = "AI Model",
                        value = aiModelDraft,
                        onValueChange = {
                            aiModelDraft = it
                            aiSavedBanner = false
                        },
                        isSecret = false,
                    )
                    if (uiState.aiProviderName.equals("Custom", ignoreCase = true)) {
                        Spacer(Modifier.height(8.dp))
                        PanelKeyTextField(
                            label = "Custom Endpoint URL",
                            value = aiBaseUrlDraft,
                            onValueChange = {
                                aiBaseUrlDraft = it
                                aiSavedBanner = false
                            },
                            isSecret = false,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    PanelKeyTextField(
                        label = "DeepL API Key",
                        value = deeplKeyDraft,
                        onValueChange = {
                            deeplKeyDraft = it
                            aiSavedBanner = false
                        },
                        isSecret = !showSecretKeys,
                    )
                    Spacer(Modifier.height(8.dp))
                    PanelKeyTextField(
                        label = "Genius API Token",
                        value = geniusTokenDraft,
                        onValueChange = {
                            geniusTokenDraft = it
                            aiSavedBanner = false
                        },
                        isSecret = !showSecretKeys,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSaveAiKeys(
                                aiApiKeyDraft,
                                aiModelDraft,
                                aiBaseUrlDraft,
                                deeplKeyDraft,
                                geniusTokenDraft,
                            )
                            aiSavedBanner = true
                        },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = FolioShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MikasaColors.RedPrimary,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text(
                            text = if (aiSavedBanner) "Saved to Preferences" else "Save AI Keys",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }

            // ======================== SECTION 3: STORAGE & UPDATE ========================
            item(key = "section_storage_update") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Storage usage bar showing used and available space
                    PanelCardContainer {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = MikasaColors.RedBright,
                                modifier = Modifier.size(18.dp),
                            )
                            PanelSectionHeader(title = "Storage")
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { storageStats.usedFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(FolioShape(6.dp)),
                            color = MikasaColors.RedPrimary,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            strokeCap = StrokeCap.Round,
                        )
                        Spacer(Modifier.height(8.dp))
                        if (storageStats.isLoading) {
                            Text(
                                text = "Calculating storage…",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                ),
                                color = MaterialTheme.colorScheme.textSecondary,
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Used: ${ProfilePanelStorage.formatBytes(storageStats.deviceUsedBytes)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                    ),
                                    color = MaterialTheme.colorScheme.textPrimary,
                                )
                                Text(
                                    text = "Free: ${ProfilePanelStorage.formatBytes(storageStats.deviceAvailableBytes)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                    ),
                                    color = MaterialTheme.colorScheme.textSecondary,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Mikasa app data & cache: ${ProfilePanelStorage.formatBytes(storageStats.appUsedBytes)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                ),
                                color = MaterialTheme.colorScheme.textSecondary,
                            )
                        }
                    }

                    // Update row — version number text only (download flow deferred to next iteration)
                    PanelCardContainer {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = MikasaColors.RedBright,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Update",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.textPrimary,
                                    )
                                    Text(
                                        text = "Current version",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.textSecondary,
                                    )
                                }
                            }
                            Text(
                                text = "v$versionName",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MikasaColors.RedBright,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp,
        ),
        color = MaterialTheme.colorScheme.textPrimary,
    )
}

@Composable
private fun PanelCardContainer(
    content: @Composable () -> Unit,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
private fun AccountProviderCard(
    serviceName: String,
    icon: ImageVector,
    accentColor: Color,
    connected: Boolean,
    connectedEmail: String,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (connected) ConnectedGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.strokeCard,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(FolioShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = serviceName,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = serviceName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (connected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ConnectedGreen),
                        )
                        Text(
                            text = connectedEmail,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                            ),
                            color = ConnectedGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Text(
                        text = "Disconnected",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                    )
                }
            }
            if (connected) {
                OutlinedButton(
                    onClick = onDisconnect,
                    shape = FolioShape(9.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp),
                ) {
                    Text(
                        text = "Disconnect",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                    )
                }
            } else {
                Button(
                    onClick = onConnect,
                    shape = FolioShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MikasaColors.RedPrimary,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp),
                ) {
                    Text(
                        text = "Connect",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun PanelChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = FolioShape(9.dp),
        color = if (selected) MikasaColors.RedPrimary else MikasaColors.SurfaceElevated,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (selected) MikasaColors.RedBright else MaterialTheme.colorScheme.strokeItemSoft,
        ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.textSecondary,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun PanelSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.textPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MikasaColors.RedPrimary,
                uncheckedThumbColor = Color.White.copy(alpha = 0.8f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
            ),
        )
    }
}

@Composable
private fun PanelKeyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isSecret: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                ),
            )
        },
        singleLine = true,
        visualTransformation = if (isSecret) PasswordVisualTransformation() else VisualTransformation.None,
        textStyle = MaterialTheme.typography.bodySmall.copy(
            fontFamily = folioTypewriterFontFamily(),
            color = MaterialTheme.colorScheme.textPrimary,
        ),
        shape = FolioShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MikasaColors.RedBright,
            unfocusedBorderColor = MaterialTheme.colorScheme.strokeItemSoft,
            focusedLabelColor = MikasaColors.RedBright,
            unfocusedLabelColor = MaterialTheme.colorScheme.textSecondary,
            cursorColor = MikasaColors.RedBright,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}
