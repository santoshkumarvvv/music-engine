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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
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
import coil3.compose.AsyncImage
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * StarSound-faithful Floating MiniPlayer adapted to Mikasa (Pure Black + Crimson Red):
 * - Matches StarSound home.webp / library.webp unified dock mini player
 * - 44dp rounded-square FolioShape(9dp) artwork with crisp hairline border
 * - Monospace track title (marquee) + subtle monospace artist line
 * - Clean [ Star | Play/Pause | FastForward ] transport controls
 * - Live crimson progress bar along the bottom divider + RTL horizontal swipe-to-skip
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
    inUnifiedDock: Boolean = false,
) {
    val track = state.currentTrack ?: return
    val haptics = rememberMetrolistHaptics()
    val marqueeModifier = rememberTrackMarquee()
    val seedColor = rememberArtworkSeedColor(track.thumbnail)
    val layoutDirection = LocalLayoutDirection.current
    val coroutineScope = rememberCoroutineScope()

    val swipeEnabled = Settings.shared.swipeMiniPlayer
    val swipeThresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var returnAnimation by remember { mutableStateOf<Job?>(null) }

    val progress = if (state.durationMs > 0L) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val swipeModifier = if (swipeEnabled) {
        Modifier.pointerInput(track.videoId, layoutDirection, swipeThresholdPx) {
            detectHorizontalDragGestures(
                onDragStart = {
                    returnAnimation?.cancel()
                    dragOffsetX = 0f
                },
                onDragEnd = {
                    val logicalOffset =
                        if (layoutDirection == LayoutDirection.Rtl) -dragOffsetX else dragOffsetX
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
                    dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-180f, 180f)
                    change.consume()
                },
            )
        }
    } else {
        Modifier
    }

    val innerContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clickable(role = Role.Button, onClick = onExpand)
                .then(swipeModifier),
        ) {
            BlurredArtworkBackground(
                artworkUrl = track.thumbnail,
                seedColor = seedColor,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB80E0D10)),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = dragOffsetX }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                // StarSound 44dp rounded-square artwork with crisp hairline border
                val artShape = FolioShape(9.dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(artShape)
                        .background(MikasaColors.SurfaceElevated)
                        .border(
                            width = 0.8.dp,
                            color = if (state.isPlaying) MikasaColors.RedSubtleBorder else MaterialTheme.colorScheme.strokeCard,
                            shape = artShape,
                        )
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
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = MetrolistIcons.MusicNote,
                            contentDescription = null,
                            tint = MikasaColors.RedSoft,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (state.isBuffering) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.52f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = MikasaColors.RedBright,
                                strokeWidth = 2.dp,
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
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 14.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = marqueeModifier,
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = marqueeModifier,
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // StarSound [ Star | Play/Pause | FastForward ] action trio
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
                            tint = if (isStarred) MikasaColors.RedBright else Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(21.dp),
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
                                color = MikasaColors.RedBright,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (state.isPlaying) MetrolistIcons.Pause else MetrolistIcons.Play,
                                contentDescription = if (state.isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.click()
                            onSkipNext()
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
            }

            // Sleek live Crimson Red hairline progress strip along the bottom edge
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(Color.White.copy(alpha = 0.08f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(MikasaColors.RedPrimary),
                    )
                }
            }
        }
    }

    if (inUnifiedDock) {
        Box(modifier = modifier.fillMaxWidth()) {
            innerContent()
        }
    } else {
        Surface(
            shape = FolioShape(22.dp),
            color = MikasaColors.NavBarSurface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
            shadowElevation = 10.dp,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
        ) {
            innerContent()
        }
    }
}

/**
 * Delegates to StarSound-styled MikasaPlayerScreen when tapping the floating MiniPlayer.
 */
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
    com.metrolist.innertube.ui.screens.MikasaPlayerScreen(
        state = state,
        isStarred = isStarred,
        onDismiss = onDismiss,
        onTogglePlayPause = onTogglePlayPause,
        onSkipNext = onSkipNext,
        onSkipPrevious = onSkipPrevious,
        onSeekTo = onSeekTo,
        onToggleStar = onToggleStar,
        onOpenArtist = onOpenArtist,
    )
}
