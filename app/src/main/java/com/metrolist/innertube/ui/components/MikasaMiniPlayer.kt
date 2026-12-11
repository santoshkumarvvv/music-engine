package com.metrolist.innertube.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.formatDurationMs
import com.metrolist.innertube.ui.theme.MikasaColors
import kotlinx.coroutines.launch

/**
 * Floating rounded MiniPlayer inspired by Metrolist's MiniPlayer:
 * - Circular artwork wrapped with a live golden progress arc
 * - Horizontal swipe left/right to skip next/previous with spring snap-back
 * - Floating obsidian glass pill above the bottom navigation bar
 * - Tap to expand into the full Now Playing modal sheet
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
    val progress = if (state.durationMs > 0L) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val scope = rememberCoroutineScope()
    val dragOffsetX = remember { Animatable(0f) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MikasaColors.SurfaceGlass,
        border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(68.dp)
            .graphicsLayer {
                translationX = dragOffsetX.value
            }
            .pointerInput(track.videoId) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount ->
                        scope.launch {
                            val clamped = (dragOffsetX.value + dragAmount).coerceIn(-140f, 140f)
                            dragOffsetX.snapTo(clamped)
                        }
                    },
                    onDragEnd = {
                        val current = dragOffsetX.value
                        when {
                            current <= -75f -> onSkipNext()
                            current >= 75f -> onSkipPrevious()
                        }
                        scope.launch {
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetX.animateTo(0f)
                        }
                    },
                )
            }
            .clickable(onClick = onExpand),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Artwork with circular gold progress arc (inspired by Metrolist PlayButtonWithProgress)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .drawWithContent {
                        drawContent()
                        val strokePx = 2.8.dp.toPx()
                        val diameter = size.minDimension - strokePx
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                        drawArc(
                            color = Color(0x33FFFFFF),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = stroke,
                        )
                        drawArc(
                            color = MikasaColors.GoldPrimary,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = stroke,
                        )
                    },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MikasaColors.SurfaceElevated)
                        .clickable(onClick = onTogglePlayPause),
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
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (state.isBuffering) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x88000000)),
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
                                .fillMaxSize()
                                .background(Color(0x66000000)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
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
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MikasaColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MikasaColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onToggleStar,
                modifier = Modifier.size(38.dp),
            ) {
                Icon(
                    imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Star",
                    tint = if (isStarred) MikasaColors.GoldBright else MikasaColors.TextSecondary,
                    modifier = Modifier.size(21.dp),
                )
            }

            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.size(40.dp),
            ) {
                if (state.isBuffering) {
                    CircularProgressIndicator(
                        color = MikasaColors.GoldPrimary,
                        strokeWidth = 2.2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = MikasaColors.TextPrimary,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            IconButton(
                onClick = onSkipNext,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MikasaColors.SurfaceActiveGold,
                    contentColor = MikasaColors.GoldChampagne,
                ),
                modifier = Modifier.size(38.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    modifier = Modifier.size(22.dp),
                )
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

            // Large rounded artwork card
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

            // Track title & artist + star action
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

            // Seek slider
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

            // Transport controls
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
