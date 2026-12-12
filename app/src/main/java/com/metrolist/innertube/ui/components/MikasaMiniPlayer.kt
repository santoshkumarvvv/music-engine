package com.metrolist.innertube.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.formatDurationMs
import com.metrolist.innertube.ui.theme.MikasaColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Floating pill MiniPlayer built with MetrolistCompat (ExpressiveMiniPlayer, BlurredArtworkBackground,
 * rememberMetrolistHaptics, rememberTrackMarquee, MetrolistIcons, Settings.shared):
 * - 64dp floating full-pill surface with blurred artwork backdrop (hardware-safe Coil blur)
 * - 48dp circular artwork wrapped by live 3dp metallic gold progress arc via drawWithCache
 * - RTL-aware horizontal swipe-to-skip with bouncy spring snap-back
 */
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
    val haptics = rememberMetrolistHaptics()
    val marqueeModifier = rememberTrackMarquee()
    val seedColor = rememberArtworkSeedColor(track.thumbnail)
    val layoutDirection = LocalLayoutDirection.current
    val coroutineScope = rememberCoroutineScope()

    val swipeEnabled = Settings.shared.swipeMiniPlayer
    val swipeThresholdPx = with(LocalDensity.current) { 76.dp.toPx() }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var returnAnimation by remember { mutableStateOf<Job?>(null) }

    val progress = if (state.durationMs > 0L) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val contentColor = Color.White
    val secondaryContentColor = Color.White.copy(alpha = 0.78f)
    val trackRingColor = Color.White.copy(alpha = 0.22f)
    val primaryGold = MikasaColors.GoldPrimary

    ExpressiveMiniPlayer(
        onClick = onExpand,
        height = modernMiniPlayerHeight,
        horizontalPadding = ModernMiniPlayerHorizontalPadding,
        modifier = modifier
            .graphicsLayer { translationX = dragOffsetX }
            .then(
                if (swipeEnabled) {
                    Modifier.pointerInput(track.videoId, layoutDirection, swipeThresholdPx) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                returnAnimation?.cancel()
                                dragOffsetX = 0f
                            },
                            onDragEnd = {
                                val logicalOffset = if (layoutDirection == LayoutDirection.Rtl) -dragOffsetX else dragOffsetX
                                if (logicalOffset < -swipeThresholdPx) {
                                    haptics.confirm()
                                    onSkipNext()
                                } else if (logicalOffset > swipeThresholdPx) {
                                    haptics.confirm()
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
                                dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-200f, 200f)
                                change.consume()
                            },
                        )
                    }
                } else {
                    Modifier
                }
            ),
    ) {
        BlurredArtworkBackground(
            artworkUrl = track.thumbnail,
            seedColor = seedColor,
            modifier = Modifier
                .fillMaxSize()
                .artworkBlur(18.dp),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            // 48dp circular artwork + live 3dp metallic gold progress arc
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
                        haptics.click()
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
                            imageVector = MetrolistIcons.MusicNote,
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
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else if (!state.isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.38f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Play,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = track.title,
                    color = contentColor,
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = marqueeModifier,
                )
                Text(
                    text = track.artist,
                    color = secondaryContentColor,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = marqueeModifier,
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        haptics.click()
                        onToggleStar()
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = if (isStarred) MetrolistIcons.Star else MetrolistIcons.StarOutline,
                        contentDescription = "Star",
                        tint = if (isStarred) MikasaColors.GoldBright else secondaryContentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }

                IconButton(
                    onClick = {
                        haptics.click()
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
                            imageVector = if (state.isPlaying) MetrolistIcons.Pause else MetrolistIcons.Play,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = contentColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.click()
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
                        imageVector = MetrolistIcons.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

/**
 * Material 3 Now Playing modal sheet opened when tapping the floating MiniPlayer.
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
        PlayerSheetSurface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MikasaColors.Obsidian,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 32.dp),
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
                            imageVector = MetrolistIcons.MusicNote,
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
                            imageVector = if (isStarred) MetrolistIcons.Star else MetrolistIcons.StarOutline,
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
                            imageVector = MetrolistIcons.SkipPrevious,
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
                                    imageVector = if (state.isPlaying) MetrolistIcons.Pause else MetrolistIcons.Play,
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
                            imageVector = MetrolistIcons.SkipNext,
                            contentDescription = "Next",
                            tint = MikasaColors.TextPrimary,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }
        }
    }
}
