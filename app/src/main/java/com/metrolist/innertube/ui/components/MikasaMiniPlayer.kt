package com.metrolist.innertube.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.metrolist.innertube.BlurTransformation
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.formatDurationMs
import com.metrolist.innertube.ui.theme.MikasaColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val ModernMiniPlayerHeight = 64.dp
private val ModernMiniPlayerHorizontalPadding = 12.dp

/**
 * Floating pill MiniPlayer modeled on Metrolist's MiniPlayer.kt:
 * - Full-pill floating surface (height / 2 corner radius) with blurred artwork backdrop & dark scrim
 * - 48dp circular artwork wrapped by a live 3dp metallic gold progress arc via drawWithCache
 * - RTL-aware horizontal swipe-to-skip with bouncy spring snap-back
 * - Smooth marquee title & artist metadata, haptic toggle feedback, Star / Play / Next actions
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MikasaMiniPlayer(
    state: PlayerUiState,
    isStarred: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleStar: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = state.currentTrack ?: return
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val layoutDirection = LocalLayoutDirection.current
    val coroutineScope = rememberCoroutineScope()

    val swipeThresholdPx = with(LocalDensity.current) { 80.dp.toPx() }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var returnAnimation by remember { mutableStateOf<Job?>(null) }

    val progress = if (state.durationMs > 0L) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val blurredRequest = remember(track.thumbnail) {
        track.thumbnail?.takeIf { it.isNotBlank() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .crossfade(true)
                .transformations(BlurTransformation(radius = 20, downscale = 4))
                .build()
        }
    }

    val pillShape = RoundedCornerShape(ModernMiniPlayerHeight / 2)
    val contentColor = Color.White
    val secondaryContentColor = Color.White.copy(alpha = 0.78f)
    val trackRingColor = Color.White.copy(alpha = 0.22f)
    val primaryGold = MikasaColors.GoldPrimary

    Surface(
        onClick = onExpand,
        shape = pillShape,
        color = MikasaColors.SurfaceCard,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(ModernMiniPlayerHeight)
            .padding(horizontal = ModernMiniPlayerHorizontalPadding)
            .graphicsLayer {
                translationX = dragOffsetX
            }
            .pointerInput(track.videoId, layoutDirection, swipeThresholdPx) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        returnAnimation?.cancel()
                        dragOffsetX = 0f
                    },
                    onDragEnd = {
                        val logicalOffset = if (layoutDirection == LayoutDirection.Rtl) -dragOffsetX else dragOffsetX
                        if (logicalOffset < -swipeThresholdPx) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSkipNext()
                        } else if (logicalOffset > swipeThresholdPx) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSkipPrevious()
                        }
                        returnAnimation?.cancel()
                        returnAnimation = coroutineScope.launch {
                            Animatable(dragOffsetX).animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow,
                                ),
                            ) {
                                dragOffsetX = value
                            }
                        }
                    },
                    onDragCancel = {
                        returnAnimation?.cancel()
                        returnAnimation = coroutineScope.launch {
                            Animatable(dragOffsetX).animateTo(0f) { dragOffsetX = value }
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-220f, 220f)
                        change.consume()
                    },
                )
            },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Blurred artwork backdrop (Metrolist BLURRED_ARTWORK style across all API levels)
            if (blurredRequest != null) {
                AsyncImage(
                    model = blurredRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xB809090B),
                                    Color(0x940D0B07),
                                    Color(0xBA09090B),
                                )
                            )
                        ),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1A160C), MikasaColors.SurfaceCard)
                            )
                        ),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                // 48dp circular artwork with 3dp radial gold progress arc (Metrolist drawWithCache pattern)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .drawWithCache {
                            val strokeWidthPx = 3.dp.toPx()
                            val diameter = size.minDimension - strokeWidthPx
                            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                            val arcSize = Size(diameter, diameter)
                            val bgStroke = Stroke(width = strokeWidthPx)
                            val fgStroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                            onDrawWithContent {
                                drawContent()
                                drawArc(
                                    color = trackRingColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = bgStroke,
                                )
                                drawArc(
                                    color = primaryGold,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = fgStroke,
                                )
                            }
                        }
                        .clip(CircleShape)
                        .semantics { contentDescription = if (state.isPlaying) "Pause" else "Play" }
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                ) {
                    if (!track.thumbnail.isNullOrBlank()) {
                        AsyncImage(
                            model = track.thumbnail,
                            contentDescription = track.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MikasaColors.SurfaceElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MikasaColors.GoldPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (state.isBuffering) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = MikasaColors.GoldBright,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else if (!state.isPlaying) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.40f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Marquee track title & artist (Metrolist compact typography)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = track.title,
                        color = contentColor,
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee(initialDelayMillis = 2_500),
                    )
                    Text(
                        text = track.artist,
                        color = secondaryContentColor,
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee(initialDelayMillis = 2_500),
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Compact circular action controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleStar()
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Star",
                            tint = if (isStarred) MikasaColors.GoldBright else secondaryContentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        modifier = Modifier.size(38.dp),
                    ) {
                        if (state.isBuffering) {
                            CircularProgressIndicator(
                                color = MikasaColors.GoldBright,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (state.isPlaying) "Pause" else "Play",
                                tint = contentColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkipNext()
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MikasaColors.GoldPrimary.copy(alpha = 0.22f),
                            contentColor = MikasaColors.GoldChampagne,
                        ),
                        modifier = Modifier
                            .size(36.dp)
                            .border(0.8.dp, MikasaColors.GoldSubtleBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen Material 3 Now Playing sheet opened when tapping the floating MiniPlayer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MikasaNowPlayingSheet(
    state: PlayerUiState,
    isStarred: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleStar: () -> Unit,
    onOpenArtist: () -> Unit,
) {
    val track = state.currentTrack ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isSeeking by remember { mutableStateOf(false) }
    var sliderPos by remember(track.videoId) { mutableFloatStateOf(0f) }

    val displayFraction = if (isSeeking) {
        sliderPos
    } else if (state.durationMs > 0L) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MikasaColors.Obsidian,
        contentColor = MikasaColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "NOW PLAYING • MIKASA",
                style = MaterialTheme.typography.labelSmall,
                color = MikasaColors.GoldPrimary,
                letterSpacing = 1.4.sp,
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MikasaColors.SurfaceElevated)
                    .border(1.5.dp, MikasaColors.GoldSubtleBorder, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (!track.thumbnail.isNullOrBlank()) {
                    AsyncImage(
                        model = track.thumbnail,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MikasaColors.GoldPrimary,
                        modifier = Modifier.size(64.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MikasaColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MikasaColors.GoldChampagne,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable {
                            onDismiss()
                            onOpenArtist()
                        },
                    )
                }
                IconButton(onClick = onToggleStar) {
                    Icon(
                        imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Star",
                        tint = if (isStarred) MikasaColors.GoldBright else MikasaColors.TextSecondary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Slider(
                value = displayFraction,
                onValueChange = { frac ->
                    isSeeking = true
                    sliderPos = frac
                },
                onValueChangeFinished = {
                    if (state.durationMs > 0L) {
                        onSeekTo((sliderPos * state.durationMs).toLong())
                    }
                    isSeeking = false
                },
                colors = SliderDefaults.colors(
                    thumbColor = MikasaColors.GoldBright,
                    activeTrackColor = MikasaColors.GoldPrimary,
                    inactiveTrackColor = Color(0x33FFFFFF),
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val currentMs = if (isSeeking && state.durationMs > 0L) {
                    (sliderPos * state.durationMs).toLong()
                } else {
                    state.positionMs
                }
                Text(
                    text = formatDurationMs(currentMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MikasaColors.TextSecondary,
                )
                Text(
                    text = if (state.durationMs > 0L) formatDurationMs(state.durationMs) else track.duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = MikasaColors.TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onSkipPrevious,
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = MikasaColors.TextPrimary,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = MikasaColors.GoldPrimary,
                    contentColor = MikasaColors.Obsidian,
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(68.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state.isBuffering) {
                            CircularProgressIndicator(
                                color = MikasaColors.Obsidian,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (state.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = MikasaColors.TextPrimary,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "3s Crossfade • SABR + QuackJS • Background Active",
                style = MaterialTheme.typography.labelSmall,
                color = MikasaColors.TextMuted,
            )
        }
    }
}
