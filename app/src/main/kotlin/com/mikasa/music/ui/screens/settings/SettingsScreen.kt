package com.mikasa.music.ui.screens.settings

import android.app.Activity
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.imageLoader
import com.iride.innertube.utils.parseCookieString
import com.mikasa.music.BuildConfig
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.R
import com.mikasa.music.constants.AccountChannelHandleKey
import com.mikasa.music.constants.AccountCustomPhotoPathKey
import com.mikasa.music.constants.AccountEmailKey
import com.mikasa.music.constants.AccountNameKey
import com.mikasa.music.constants.AccountPhotoUrlKey
import com.mikasa.music.constants.AiProviderKey
import com.mikasa.music.constants.AudioQuality
import com.mikasa.music.constants.AudioQualityKey
import com.mikasa.music.constants.DisableScreenshotKey
import com.mikasa.music.constants.InnerTubeCookieKey
import com.mikasa.music.constants.MaxImageCacheSizeKey
import com.mikasa.music.constants.MaxSongCacheSizeKey
import com.mikasa.music.constants.PauseListenHistoryKey
import com.mikasa.music.constants.PauseSearchHistoryKey
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily
import com.mikasa.music.ui.theme.SatoshiFontFamily
import com.mikasa.music.ui.utils.formatFileSize
import com.mikasa.music.ui.utils.rememberReducedMotion
import com.mikasa.music.update.GitHubUpdateUiState
import com.mikasa.music.update.MikasaGitHubUpdateManager
import com.mikasa.music.utils.rememberEnumPreference
import com.mikasa.music.utils.rememberPreference
import com.mikasa.music.viewmodels.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private val ObsidianTop = Color(0xFF05040D)
private val ObsidianMid = Color(0xFF0A061C)
private val ObsidianLow = Color(0xFF120826)
private val ObsidianBottom = Color(0xFF070515)

private val GlassTop = Color(0xCE120C26)
private val GlassBottom = Color(0xC2090616)

private val NeonPurple = Color(0xFFA855F7)
private val NeonMagenta = Color(0xFFEC4899)
private val NeonViolet = Color(0xFF8B5CF6)
private val NeonCyan = Color(0xFF38BDF8)
private val NeonBlue = Color(0xFF4F8CFF)
private val NeonGreen = Color(0xFF2EE58A)
private val NeonPink = Color(0xFFFF4F9A)
private val NeonGold = Color(0xFFFFC83D)

private val TextBright = Color(0xFFF8F6FF)
private val TextMuted = Color(0xFFB5AACD)
private val TextSoft = Color(0xFFD1C8E6)

private val CardShape = RoundedCornerShape(18.dp)
private val CardGap = 10.dp

private data class StorageSnapshot(
    val playerBytes: Long = 0L,
    val downloadBytes: Long = 0L,
    val imageBytes: Long = 0L,
) {
    val totalBytes: Long get() = playerBytes + downloadBytes + imageBytes
    val tempCacheBytes: Long get() = playerBytes + imageBytes
}

@Composable
fun SettingsScreen(
    navController: NavController,
    latestVersionName: String,
    @Suppress("UNUSED_PARAMETER") activity: Activity,
    @Suppress("UNUSED_PARAMETER") snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val coroutineScope = rememberCoroutineScope()
    val service = LocalPlayerConnection.current?.service

    val (accountEmail, _) = rememberPreference(AccountEmailKey, "")
    val (accountChannelHandle, _) = rememberPreference(AccountChannelHandleKey, "")
    val (innerTubeCookie, _) = rememberPreference(InnerTubeCookieKey, "")
    val isLoggedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }
    val (accountNamePref, _) = rememberPreference(AccountNameKey, "")
    val (accountPhotoUrlPref, _) = rememberPreference(AccountPhotoUrlKey, "")
    val (customAccountPhotoPath, _) = rememberPreference(AccountCustomPhotoPathKey, "")

    val homeViewModel: HomeViewModel = hiltViewModel()
    val accountNameFlow by homeViewModel.accountName.collectAsState()
    val accountImageUrlFlow by homeViewModel.accountImageUrl.collectAsState()

    val accountName = if (accountNameFlow != "Guest") accountNameFlow else accountNamePref
    val accountDisplayName = accountName.takeIf { it.isNotBlank() }
        ?: accountChannelHandle.takeIf { it.isNotEmpty() }
        ?: accountEmail.takeIf { it.isNotEmpty() }
    val accountImageUrl: String? = customAccountPhotoPath.takeIf { it.isNotEmpty() }
        ?: if (isLoggedIn) {
            accountImageUrlFlow ?: accountPhotoUrlPref.takeIf { it.isNotEmpty() }
        } else {
            null
        }

    val (audioQuality, _) = rememberEnumPreference(AudioQualityKey, defaultValue = AudioQuality.AUTO)
    val (maxSongCacheSize, _) = rememberPreference(MaxSongCacheSizeKey, defaultValue = 1024)
    val (maxImageCacheSize, _) = rememberPreference(MaxImageCacheSizeKey, defaultValue = 512)
    val (pauseListenHistory, _) = rememberPreference(PauseListenHistoryKey, defaultValue = false)
    val (pauseSearchHistory, _) = rememberPreference(PauseSearchHistoryKey, defaultValue = false)
    val (disableScreenshot, _) = rememberPreference(DisableScreenshotKey, defaultValue = false)

    var aiProvider by rememberPreference(AiProviderKey, "Gemini")
    var lastActiveAiProvider by rememberSaveable { mutableStateOf("Gemini") }
    LaunchedEffect(aiProvider) {
        if (aiProvider != "None" && aiProvider.isNotBlank()) {
            lastActiveAiProvider = aiProvider
        }
    }
    val lyricsTranslationEnabled = aiProvider != "None" && aiProvider.isNotBlank()
    val privacyProtected = disableScreenshot || pauseListenHistory || pauseSearchHistory

    val githubUpdateState by MikasaGitHubUpdateManager.state.collectAsStateWithLifecycle()
    val pendingGitHubTag = (githubUpdateState as? GitHubUpdateUiState.Available)?.release?.tagName
    val remoteVersionBadge = pendingGitHubTag
        ?: latestVersionName.takeIf {
            BuildConfig.UPDATER_AVAILABLE &&
                it.isNotBlank() &&
                MikasaGitHubUpdateManager.isNewerVersion(it, BuildConfig.VERSION_NAME)
        }

    var cacheRefreshToken by remember { mutableIntStateOf(0) }
    var isCleaningCache by remember { mutableStateOf(false) }

    val storageSnapshot by produceState(
        initialValue = StorageSnapshot(),
        service,
        context,
        cacheRefreshToken,
    ) {
        value = withContext(Dispatchers.IO) {
            val imageBytes = runCatching { context.imageLoader.diskCache?.size ?: 0L }.getOrDefault(0L)
            val playerBytes = if (service != null) {
                runCatching { service.playerCache.cacheSpace }.getOrDefault(0L)
            } else {
                0L
            }
            val downloadBytes = if (service != null) {
                runCatching { service.downloadCache.cacheSpace }.getOrDefault(0L)
            } else {
                0L
            }
            StorageSnapshot(
                playerBytes = playerBytes,
                downloadBytes = downloadBytes,
                imageBytes = imageBytes,
            )
        }
    }

    val reducedMotion = rememberReducedMotion()
    val listState = rememberLazyListState()
    val gesturesEnabled = gestureNavigationEnabled()
    val insets = LocalPlayerAwareWindowInsets.current
    val insetPadding = insets.asPaddingValues()

    val navigate: (String) -> Unit = { route ->
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val cleanTempCache: () -> Unit = {
        if (!isCleaningCache) {
            isCleaningCache = true
            coroutineScope.launch {
                val freedBytes = withContext(Dispatchers.IO) {
                    val beforePlayer = if (service != null) {
                        runCatching { service.playerCache.cacheSpace }.getOrDefault(0L)
                    } else 0L
                    val beforeImage = runCatching {
                        context.imageLoader.diskCache?.size ?: 0L
                    }.getOrDefault(0L)

                    service?.playerCache?.let { cache ->
                        runCatching {
                            cache.keys.toList().forEach { key ->
                                cache.removeResource(key)
                            }
                        }
                    }
                    runCatching { context.imageLoader.diskCache?.clear() }

                    val afterPlayer = if (service != null) {
                        runCatching { service.playerCache.cacheSpace }.getOrDefault(0L)
                    } else 0L
                    val afterImage = runCatching {
                        context.imageLoader.diskCache?.size ?: 0L
                    }.getOrDefault(0L)
                    ((beforePlayer + beforeImage) - (afterPlayer + afterImage)).coerceAtLeast(0L)
                }
                cacheRefreshToken++
                isCleaningCache = false
                val message = if (freedBytes > 0L) {
                    "Cache cleaned (${formatFileSize(freedBytes)} freed)"
                } else {
                    "Cache is already clean"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to ObsidianTop,
                        0.32f to ObsidianMid,
                        0.72f to ObsidianLow,
                        1.0f to ObsidianBottom,
                    ),
                ),
            ),
    ) {
        // Atmospheric anime wallpaper at exact 50% opacity so character, petals & torii stay subtle.
        Image(
            painter = painterResource(R.drawable.settings_anime_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            alpha = 0.50f,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle protective dark scrim over card scroll area for crisp legibility.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.18f to Color(0x40070514),
                            0.36f to Color(0x7A060412),
                            0.78f to Color(0x88060412),
                            1.0f to Color(0x3608051A),
                        ),
                    ),
                ),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal)),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = insetPadding.calculateTopPadding() + 8.dp,
                bottom = insetPadding.calculateBottomPadding() + 26.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(CardGap),
        ) {
            item(key = "header") {
                SettingsHeaderBlock(
                    showBack = !gesturesEnabled,
                    onBack = { navController.popBackStack() },
                )
            }

            if (remoteVersionBadge != null) {
                item(key = "update_banner") {
                    NeonUpdateBanner(
                        versionBadge = remoteVersionBadge,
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

            item(key = "account_card") {
                NeonAccountCard(
                    isLoggedIn = isLoggedIn,
                    displayName = accountDisplayName,
                    accountEmail = accountEmail.takeIf { it.isNotBlank() },
                    avatarUrl = accountImageUrl,
                    onAccount = { navigate(AppRoutes.SETTINGS_MY_ACCOUNT) },
                    onLogin = { navigate("login") },
                )
            }

            item(key = "main_mosaic") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(CardGap),
                ) {
                    NeonPlaybackCard(
                        audioQuality = audioQuality,
                        modifier = Modifier
                            .weight(1.06f)
                            .fillMaxHeight()
                            .then(tileSharedBounds(AppRoutes.SETTINGS_PLAYER, reducedMotion)),
                        onClick = { navigate(AppRoutes.SETTINGS_PLAYER) },
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(CardGap),
                    ) {
                        NeonCompactTile(
                            icon = R.drawable.home_outlined,
                            title = "Home & Nav",
                            subtitle = "Themes & layout presets",
                            iconTint = TextBright,
                            borderColors = listOf(
                                NeonPurple.copy(alpha = 0.85f),
                                NeonCyan.copy(alpha = 0.65f),
                                NeonMagenta.copy(alpha = 0.85f),
                            ),
                            glowColor = NeonPurple,
                            modifier = Modifier
                                .weight(1f)
                                .then(tileSharedBounds(AppRoutes.SETTINGS_INTERFACE, reducedMotion)),
                            onClick = { navigate(AppRoutes.SETTINGS_INTERFACE) },
                        )
                        NeonCompactTile(
                            icon = R.drawable.music_note,
                            title = stringResource(R.string.content),
                            subtitle = "Music library & local sources",
                            iconTint = TextBright,
                            borderColors = listOf(
                                NeonViolet.copy(alpha = 0.85f),
                                NeonPink.copy(alpha = 0.85f),
                                NeonMagenta.copy(alpha = 0.65f),
                            ),
                            glowColor = NeonPink,
                            modifier = Modifier
                                .weight(1f)
                                .then(tileSharedBounds(AppRoutes.SETTINGS_CONTENT, reducedMotion)),
                            onClick = { navigate(AppRoutes.SETTINGS_CONTENT) },
                        )
                    }
                }
            }

            item(key = "storage_card") {
                val configuredLimitMb = maxSongCacheSize.coerceAtLeast(0) + maxImageCacheSize.coerceAtLeast(0)
                val limitBytes = if (configuredLimitMb > 0) configuredLimitMb * 1024L * 1024L else 1024L * 1024L * 1024L
                NeonStorageCard(
                    snapshot = storageSnapshot,
                    limitBytes = limitBytes,
                    hasConfiguredLimit = configuredLimitMb > 0,
                    isCleaning = isCleaningCache,
                    modifier = tileSharedBounds(AppRoutes.SETTINGS_STORAGE, reducedMotion),
                    onClick = { navigate(AppRoutes.SETTINGS_STORAGE) },
                    onCleanCache = cleanTempCache,
                )
            }

            item(key = "lyrics_privacy_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(CardGap),
                ) {
                    NeonLyricsTranslationCard(
                        checked = lyricsTranslationEnabled,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onToggle = { enabled ->
                            aiProvider = if (enabled) {
                                lastActiveAiProvider.ifBlank { "Gemini" }
                            } else {
                                "None"
                            }
                        },
                        onClick = { navigate(AppRoutes.SETTINGS_AI) },
                    )
                    NeonPrivacyCard(
                        isProtected = privacyProtected,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { navigate(AppRoutes.SETTINGS_PRIVACY) },
                    )
                }
            }

            item(key = "equalizer_card") {
                NeonEqualizerCard(
                    onClick = { navigate(AppRoutes.SETTINGS_EQUALIZER) },
                )
            }

            item(key = "backup_integrations_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(CardGap),
                ) {
                    NeonCompactTile(
                        icon = R.drawable.backup,
                        title = "Backup & Restore",
                        subtitle = "Export & import settings",
                        iconTint = NeonCyan,
                        borderColors = listOf(
                            NeonCyan.copy(alpha = 0.8f),
                            NeonBlue.copy(alpha = 0.6f),
                            NeonViolet.copy(alpha = 0.75f),
                        ),
                        glowColor = NeonCyan,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { navigate(AppRoutes.SETTINGS_BACKUP_RESTORE) },
                    )
                    NeonCompactTile(
                        icon = R.drawable.integration,
                        title = stringResource(R.string.integrations),
                        subtitle = "Discord, Last.fm & Listen Together",
                        iconTint = NeonPurple,
                        borderColors = listOf(
                            NeonPurple.copy(alpha = 0.9f),
                            NeonMagenta.copy(alpha = 0.75f),
                            NeonViolet.copy(alpha = 0.65f),
                        ),
                        glowColor = NeonPurple,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { navigate(AppRoutes.SETTINGS_INTEGRATIONS) },
                    )
                }
            }

            item(key = "auto_github_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(CardGap),
                ) {
                    NeonCompactTile(
                        icon = R.drawable.ic_android_auto,
                        title = stringResource(R.string.android_auto),
                        subtitle = "In-car playback & dashboard display",
                        iconTint = TextBright,
                        borderColors = listOf(
                            Color(0xFFDDE3FF).copy(alpha = 0.55f),
                            NeonCyan.copy(alpha = 0.45f),
                            NeonPurple.copy(alpha = 0.50f),
                        ),
                        glowColor = Color(0xFFB5C4FF),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { navigate(AppRoutes.SETTINGS_ANDROID_AUTO) },
                    )
                    NeonCompactTile(
                        icon = R.drawable.github,
                        title = "GitHub Releases",
                        subtitle = "Source code & latest APK",
                        iconTint = TextBright,
                        borderColors = listOf(
                            NeonGreen.copy(alpha = 0.92f),
                            Color(0xFF10B981).copy(alpha = 0.75f),
                            Color(0xFF34D399).copy(alpha = 0.85f),
                        ),
                        glowColor = NeonGreen,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = {
                            uriHandler.openUri("https://github.com/santoshkumarvvv/music-engine/releases")
                        },
                    )
                }
            }

            item(key = "footer_pill_bar") {
                NeonFooterPillBar(
                    versionName = BuildConfig.VERSION_NAME,
                    onUpdater = { navigate(AppRoutes.SETTINGS_UPDATER) },
                    onAbout = { navigate(AppRoutes.SETTINGS_ABOUT) },
                    onDocs = {
                        uriHandler.openUri("https://github.com/santoshkumarvvv/music-engine#readme")
                    },
                )
            }
        }
    }
}

@Composable
private fun SettingsHeaderBlock(
    showBack: Boolean,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 4.dp,
                end = 128.dp,
                top = if (showBack) 4.dp else 44.dp,
                bottom = 8.dp,
            ),
    ) {
        if (showBack) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0x88100B22))
                    .border(1.dp, NeonPurple.copy(alpha = 0.45f), CircleShape),
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = stringResource(R.string.back),
                    tint = TextBright,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = stringResource(R.string.settings),
            style = TextStyle(
                fontFamily = SatoshiFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.8).sp,
                color = TextBright,
                shadow = Shadow(
                    color = NeonPurple.copy(alpha = 0.45f),
                    offset = Offset(0f, 2f),
                    blurRadius = 14f,
                ),
            ),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Customize your experience",
            style = TextStyle(
                fontFamily = SatoshiFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                color = TextSoft.copy(alpha = 0.90f),
            ),
        )
    }
}

@Composable
private fun NeonGlassCard(
    borderColors: List<Color>,
    glowColor: Color,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = CardShape,
    borderWidth: Dp = 1.15.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(13.dp),
    content: @Composable () -> Unit,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = glowColor.copy(alpha = 0.25f)),
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlassTop, GlassBottom),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.20f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.86f, size.height * 0.16f),
                        radius = size.maxDimension * 0.62f,
                    ),
                )
            }
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = borderColors,
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
                shape = shape,
            )
            .then(clickModifier)
            .padding(contentPadding),
    ) {
        content()
    }
}

@Composable
private fun NeonUpdateBanner(
    versionBadge: String,
    onClick: () -> Unit,
) {
    NeonGlassCard(
        borderColors = listOf(NeonMagenta, NeonPurple, NeonCyan),
        glowColor = NeonMagenta,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(NeonMagenta.copy(alpha = 0.20f))
                    .border(1.dp, NeonMagenta.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.update),
                    contentDescription = null,
                    tint = TextBright,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_outdated),
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = TextBright,
                    ),
                )
                Text(
                    text = stringResource(R.string.settings_update_to, versionBadge),
                    style = TextStyle(
                        fontFamily = IBMPlexMonoFontFamily,
                        fontSize = 11.5.sp,
                        color = NeonPink,
                    ),
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = TextSoft,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun NeonAccountCard(
    isLoggedIn: Boolean,
    displayName: String?,
    accountEmail: String?,
    avatarUrl: String?,
    onAccount: () -> Unit,
    onLogin: () -> Unit,
) {
    NeonGlassCard(
        borderColors = listOf(
            NeonPurple.copy(alpha = 0.90f),
            Color(0xFF47366E).copy(alpha = 0.75f),
            NeonMagenta.copy(alpha = 0.88f),
        ),
        glowColor = NeonPurple,
        onClick = onAccount,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.size(56.dp)) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF6D28D9), Color(0xFF1F113B)),
                            ),
                        )
                        .border(
                            width = 1.6.dp,
                            brush = Brush.linearGradient(listOf(NeonPurple, NeonMagenta, NeonCyan)),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isLoggedIn && !avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.person),
                            contentDescription = null,
                            tint = Color(0xFFDAB6FF),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 1.dp, y = (-1).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1205))
                        .border(1.2.dp, NeonGold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.crown),
                        contentDescription = null,
                        tint = NeonGold,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (isLoggedIn && !displayName.isNullOrBlank()) displayName
                    else stringResource(R.string.my_account),
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.3).sp,
                        color = TextBright,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isLoggedIn) accountEmail ?: stringResource(R.string.settings_account_desc)
                    else "Connect account for cloud sync & preferences",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 11.8.sp,
                        lineHeight = 15.sp,
                        color = TextMuted,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF2B124C), Color(0xFF1D0D38)),
                        ),
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.horizontalGradient(listOf(NeonMagenta, NeonPurple)),
                        shape = RoundedCornerShape(50),
                    )
                    .clickable(
                        role = Role.Button,
                        onClick = if (isLoggedIn) onAccount else onLogin,
                    )
                    .padding(horizontal = 13.dp, vertical = 7.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (isLoggedIn) "Manage" else stringResource(R.string.login),
                        style = TextStyle(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = TextBright,
                        ),
                    )
                    Icon(
                        painter = painterResource(R.drawable.arrow_forward),
                        contentDescription = null,
                        tint = NeonPink,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonPlaybackCard(
    audioQuality: AudioQuality,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val qualityLabel = when (audioQuality) {
        AudioQuality.AUTO -> "Auto"
        AudioQuality.LOW -> "Low"
        AudioQuality.HIGH -> "High"
        AudioQuality.HIGHEST -> "Highest"
    }

    NeonGlassCard(
        borderColors = listOf(
            NeonCyan.copy(alpha = 0.85f),
            NeonPurple.copy(alpha = 0.90f),
            NeonBlue.copy(alpha = 0.82f),
        ),
        glowColor = NeonPurple,
        modifier = modifier.heightIn(min = 186.dp),
        onClick = onClick,
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
            ) {
                Icon(
                    painter = painterResource(R.drawable.headphones),
                    contentDescription = null,
                    tint = TextSoft,
                    modifier = Modifier.size(17.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val heights = floatArrayOf(
                        0.18f, 0.30f, 0.22f, 0.45f, 0.36f, 0.68f, 0.48f, 0.85f,
                        0.55f, 0.72f, 0.40f, 0.90f, 0.60f, 0.78f, 0.42f, 0.88f,
                        0.52f, 0.76f, 0.45f, 0.65f, 0.34f, 0.46f, 0.26f, 0.32f, 0.16f,
                    )
                    val step = size.width / (heights.size + 1)
                    val centerY = size.height / 2f
                    val barBrush = Brush.verticalGradient(
                        colors = listOf(NeonCyan, NeonMagenta, NeonPurple),
                    )
                    heights.forEachIndexed { idx, factor ->
                        val x = step * (idx + 1)
                        val distFromCenter = abs(idx - heights.size / 2f) / (heights.size / 2f)
                        val halfH = (size.height * 0.44f) * factor * (0.45f + 0.55f * (1f - distFromCenter * 0.4f))
                        drawLine(
                            brush = barBrush,
                            start = Offset(x, centerY - halfH),
                            end = Offset(x, centerY + halfH),
                            strokeWidth = 3.2f,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF421975), Color(0xFF130824)),
                            ),
                        )
                        .border(
                            width = 2.4.dp,
                            brush = Brush.sweepGradient(
                                listOf(NeonMagenta, NeonCyan, NeonPurple, NeonMagenta),
                            ),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.play),
                        contentDescription = null,
                        tint = TextBright,
                        modifier = Modifier
                            .size(26.dp)
                            .offset(x = 1.5.dp),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(R.string.playback),
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = TextBright,
                    ),
                )
                Text(
                    text = "Audio engine · $qualityLabel",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 10.8.sp,
                        color = TextMuted,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xAA1B0E33))
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(listOf(NeonMagenta, NeonCyan)),
                            shape = RoundedCornerShape(50),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "192 kHz Hi-Fi",
                            style = TextStyle(
                                fontFamily = SatoshiFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                color = TextBright,
                            ),
                        )
                        Icon(
                            painter = painterResource(R.drawable.arrow_forward),
                            contentDescription = null,
                            tint = NeonPink,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NeonCompactTile(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    iconTint: Color,
    borderColors: List<Color>,
    glowColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    NeonGlassCard(
        borderColors = borderColors,
        glowColor = glowColor,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor.copy(alpha = 0.28f), Color.Transparent),
                            ),
                            radius = size.minDimension * 0.85f,
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(25.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.2.sp,
                        lineHeight = 16.5.sp,
                        color = TextBright,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 10.6.sp,
                        lineHeight = 13.5.sp,
                        color = TextMuted,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun NeonStorageCard(
    snapshot: StorageSnapshot,
    limitBytes: Long,
    hasConfiguredLimit: Boolean,
    isCleaning: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onCleanCache: () -> Unit,
) {
    val totalText = formatFileSize(snapshot.totalBytes)
    val tempText = formatFileSize(snapshot.tempCacheBytes)
    val limitText = if (hasConfiguredLimit) formatFileSize(limitBytes) else "Unlimited"
    val numericPart = totalText.takeWhile { it.isDigit() || it == '.' }.ifEmpty { "0" }
    val unitPart = totalText.filter { it.isLetter() }.ifEmpty { "B" }
    val targetFraction = (snapshot.totalBytes.toFloat() / limitBytes.coerceAtLeast(1L).toFloat())
        .coerceIn(if (snapshot.totalBytes > 0L) 0.08f else 0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "storageRingSweep",
    )

    NeonGlassCard(
        borderColors = listOf(
            NeonCyan.copy(alpha = 0.85f),
            NeonViolet.copy(alpha = 0.72f),
            NeonBlue.copy(alpha = 0.88f),
        ),
        glowColor = NeonCyan,
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 5.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = Color(0x38FFFFFF),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    if (animatedSweep > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(NeonCyan, NeonViolet, NeonMagenta, NeonCyan),
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = numericPart,
                        style = TextStyle(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            lineHeight = 16.sp,
                            color = TextBright,
                        ),
                    )
                    Text(
                        text = unitPart,
                        style = TextStyle(
                            fontFamily = IBMPlexMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            color = TextSoft,
                        ),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "Storage ($totalText)",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.8.sp,
                        color = TextBright,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Cache $tempText • $totalText / $limitText",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = TextMuted,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF142A4E), Color(0xFF101936)),
                        ),
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.horizontalGradient(listOf(NeonCyan, NeonBlue)),
                        shape = RoundedCornerShape(50),
                    )
                    .clickable(
                        enabled = !isCleaning,
                        role = Role.Button,
                        onClick = onCleanCache,
                    )
                    .padding(horizontal = 11.dp, vertical = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clean_broom),
                        contentDescription = null,
                        tint = TextBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (isCleaning) "Cleaning…" else "Clean Cache",
                        style = TextStyle(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = TextBright,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonLyricsTranslationCard(
    checked: Boolean,
    modifier: Modifier = Modifier,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    NeonGlassCard(
        borderColors = listOf(
            NeonMagenta.copy(alpha = 0.85f),
            NeonPurple.copy(alpha = 0.82f),
            Color(0xFF6366F1).copy(alpha = 0.65f),
        ),
        glowColor = NeonMagenta,
        modifier = modifier.heightIn(min = 82.dp),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 11.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_iride_quote),
                    contentDescription = null,
                    tint = NeonMagenta,
                    modifier = Modifier.size(18.dp),
                )
                Canvas(modifier = Modifier.width(20.dp).height(9.dp)) {
                    val bars = floatArrayOf(0.35f, 0.72f, 0.50f, 1.0f, 0.62f, 0.84f, 0.38f)
                    val step = size.width / bars.size
                    val midY = size.height / 2f
                    bars.forEachIndexed { idx, h ->
                        val x = step * idx + step / 2f
                        val hh = (size.height * 0.48f) * h
                        drawLine(
                            color = NeonMagenta,
                            start = Offset(x, midY - hh),
                            end = Offset(x, midY + hh),
                            strokeWidth = 2.6f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Lyrics\nTranslation",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        color = TextBright,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Sync & subtitles",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 10.sp,
                        color = TextMuted,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            NeonPillSwitch(
                checked = checked,
                onCheckedChange = onToggle,
            )
        }
    }
}

@Composable
private fun NeonPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 16.dp else 2.dp,
        animationSpec = tween(durationMillis = 180),
        label = "neonSwitchOffset",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF5B21B6) else Color(0xFF1F1933),
        animationSpec = tween(durationMillis = 180),
        label = "neonSwitchTrack",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) NeonPurple else Color(0x66FFFFFF),
        animationSpec = tween(durationMillis = 180),
        label = "neonSwitchBorder",
    )

    Box(
        modifier = Modifier
            .width(34.dp)
            .height(20.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(16.dp)
                .clip(CircleShape)
                .background(if (checked) TextBright else Color(0xFFC4BAD9)),
        )
    }
}

@Composable
private fun NeonPrivacyCard(
    isProtected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    NeonGlassCard(
        borderColors = listOf(
            NeonCyan.copy(alpha = 0.85f),
            NeonBlue.copy(alpha = 0.70f),
            Color(0xFF6366F1).copy(alpha = 0.75f),
        ),
        glowColor = NeonCyan,
        modifier = modifier.heightIn(min = 82.dp),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.security),
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(24.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.privacy),
                        style = TextStyle(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.6.sp,
                            color = TextBright,
                        ),
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0A3622))
                            .border(0.9.dp, NeonGreen, RoundedCornerShape(50))
                            .padding(horizontal = 5.dp, vertical = 1.5.dp),
                    ) {
                        Text(
                            text = if (isProtected) "Private" else "Secure",
                            style = TextStyle(
                                fontFamily = SatoshiFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 8.2.sp,
                                color = NeonGreen,
                            ),
                            maxLines = 1,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Permissions & history",
                        style = TextStyle(
                            fontFamily = SatoshiFontFamily,
                            fontSize = 10.sp,
                            color = TextMuted,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonEqualizerCard(
    onClick: () -> Unit,
) {
    val freqLabels = remember { listOf("60Hz", "230Hz", "910Hz", "4kHz", "14kHz") }
    val normalizedPoints = remember { floatArrayOf(0.56f, 0.34f, 0.72f, 0.44f, 0.24f) }

    NeonGlassCard(
        borderColors = listOf(
            NeonViolet.copy(alpha = 0.85f),
            NeonMagenta.copy(alpha = 0.88f),
            NeonPurple.copy(alpha = 0.88f),
        ),
        glowColor = NeonMagenta,
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.sliders),
                contentDescription = null,
                tint = TextBright,
                modifier = Modifier.size(22.dp),
            )

            Column(
                modifier = Modifier.width(74.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.equalizer),
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.2.sp,
                        color = TextBright,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = "5-band curve & presets",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 9.2.sp,
                        lineHeight = 11.5.sp,
                        color = TextMuted,
                    ),
                    maxLines = 2,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                ) {
                    val left = 8.dp.toPx()
                    val right = size.width - 8.dp.toPx()
                    val top = 6.dp.toPx()
                    val bottom = size.height - 6.dp.toPx()
                    val spanX = (right - left).coerceAtLeast(1f)
                    val spanY = (bottom - top).coerceAtLeast(1f)

                    val pts = normalizedPoints.mapIndexed { idx, yNorm ->
                        Offset(
                            x = left + spanX * (idx / (normalizedPoints.size - 1f)),
                            y = top + spanY * yNorm,
                        )
                    }

                    // Subtle horizontal baseline
                    drawLine(
                        color = Color(0x28FFFFFF),
                        start = Offset(left, top + spanY * 0.5f),
                        end = Offset(right, top + spanY * 0.5f),
                        strokeWidth = 1.dp.toPx(),
                    )

                    // Vertical band guide tracks
                    pts.forEach { pt ->
                        drawLine(
                            color = Color(0x40FFFFFF),
                            start = Offset(pt.x, top - 2.dp.toPx()),
                            end = Offset(pt.x, bottom + 2.dp.toPx()),
                            strokeWidth = 1.1.dp.toPx(),
                        )
                    }

                    // Smooth curve path
                    val curve = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 0 until pts.size - 1) {
                            val midX = (pts[i].x + pts[i + 1].x) / 2f
                            cubicTo(midX, pts[i].y, midX, pts[i + 1].y, pts[i + 1].x, pts[i + 1].y)
                        }
                    }

                    // Soft glow stroke behind main line
                    drawPath(
                        path = curve,
                        color = NeonMagenta.copy(alpha = 0.35f),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    drawPath(
                        path = curve,
                        brush = Brush.horizontalGradient(listOf(NeonViolet, NeonMagenta, NeonPink)),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )

                    // Glowing band nodes
                    pts.forEach { pt ->
                        drawCircle(
                            color = NeonMagenta.copy(alpha = 0.40f),
                            radius = 7.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = TextBright,
                            radius = 3.8.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = NeonMagenta,
                            radius = 3.8.dp.toPx(),
                            center = pt,
                            style = Stroke(width = 1.3.dp.toPx()),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    freqLabels.forEach { label ->
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = IBMPlexMonoFontFamily,
                                fontSize = 7.2.sp,
                                color = TextSoft.copy(alpha = 0.85f),
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Presets",
                    style = TextStyle(
                        fontFamily = SatoshiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = TextBright,
                    ),
                    maxLines = 1,
                )
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = TextSoft,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun NeonFooterPillBar(
    versionName: String,
    onUpdater: () -> Unit,
    onAbout: () -> Unit,
    onDocs: () -> Unit,
) {
    NeonGlassCard(
        borderColors = listOf(
            NeonPurple.copy(alpha = 0.55f),
            NeonCyan.copy(alpha = 0.50f),
            NeonMagenta.copy(alpha = 0.55f),
        ),
        glowColor = NeonPurple,
        shape = RoundedCornerShape(50),
        borderWidth = 1.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            FooterPillAction(
                icon = R.drawable.update,
                label = stringResource(R.string.updater),
                onClick = onUpdater,
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(Color(0x44FFFFFF)),
            )
            FooterPillAction(
                icon = R.drawable.info,
                label = "About Mikasa v$versionName",
                onClick = onAbout,
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(Color(0x44FFFFFF)),
            )
            FooterPillAction(
                icon = R.drawable.ic_doc_outline,
                label = "Documentation",
                onClick = onDocs,
            )
        }
    }
}

@Composable
private fun FooterPillAction(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = TextSoft,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = SatoshiFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 9.8.sp,
                color = TextSoft,
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
