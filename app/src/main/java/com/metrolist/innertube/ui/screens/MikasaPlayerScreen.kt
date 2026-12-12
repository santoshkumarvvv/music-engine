package com.metrolist.innertube.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.formatDurationMs
import com.metrolist.innertube.ui.components.BlurredArtworkBackground
import com.metrolist.innertube.ui.components.MetrolistIcons
import com.metrolist.innertube.ui.components.rememberArtworkSeedColor
import com.metrolist.innertube.ui.components.rememberMetrolistHaptics
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * StarSound-inspired Full Player Screen (Pure Black + Crimson Red Folio design):
 * - Hardware-safe blurred artwork backdrop with deep obsidian-crimson gradient
 * - 20dp horizontal padding, rounded 20dp hero artwork frame, FolioShape 8dp chips
 * - Basic marquee track metadata + clickable artist chip + Starred red chip toggle
 * - Tactile rounded crimson Play/Pause + Previous/Next deck + queue & audio badge
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MikasaPlayerScreen(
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
    val haptics = rememberMetrolistHaptics()
    val seedColor = rememberArtworkSeedColor(track.thumbnail)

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
        containerColor = MikasaColors.PureBlack,
        contentColor = MikasaColors.TextPrimary,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MikasaColors.PureBlack),
        ) {
            // Subtle blurred artwork backdrop behind player controls
            BlurredArtworkBackground(
                artworkUrl = track.thumbnail,
                seedColor = seedColor,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0A0507),
                                Color(0xE009090C),
                                Color(0xF8000000),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Drag indicator bar
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Top Player Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Minimize player",
                            tint = MikasaColors.TextPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "NOW PLAYING",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = MikasaColors.RedBright,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        )
                        if (state.queueSize > 0 && state.queueIndex >= 0) {
                            Text(
                                text = "Queue ${state.queueIndex + 1} of ${state.queueSize}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MikasaColors.TextSecondary,
                            )
                        }
                    }
                    // Red Starred Chip Toggle (FolioShape 8dp)
                    Surface(
                        onClick = {
                            haptics.click()
                            onToggleStar()
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isStarred) MikasaColors.RedPrimary else MikasaColors.SurfaceCard,
                        border = BorderStroke(1.dp, if (isStarred) MikasaColors.RedBright else MikasaColors.BorderSubtle),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isStarred) MetrolistIcons.Star else MetrolistIcons.StarOutline,
                                contentDescription = "Star",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Rounded Hero Artwork Card
                AnimatedContent(
                    targetState = track.thumbnail,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "mikasaPlayerArtwork",
                ) { thumbUrl ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MikasaColors.SurfaceElevated)
                            .border(1.2.dp, MikasaColors.RedSubtleBorder, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!thumbUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = thumbUrl,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = MetrolistIcons.MusicNote,
                                contentDescription = null,
                                tint = MikasaColors.RedBright,
                                modifier = Modifier.size(64.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Title + Clickable Artist Red Chip
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = track.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MikasaColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee(initialDelayMillis = 2_200),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MikasaColors.SurfaceActiveGold,
                        border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onDismiss()
                                onOpenArtist()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MikasaColors.RedBright,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.labelLarge,
                                color = MikasaColors.RedSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Crimson Scrubber Slider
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
                        thumbColor = MikasaColors.RedBright,
                        activeTrackColor = MikasaColors.RedPrimary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f),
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
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MikasaColors.TextSecondary,
                    )
                    Text(
                        text = if (state.durationMs > 0L) formatDurationMs(state.durationMs) else track.duration,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MikasaColors.TextSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // StarSound Tactile Rounded Transport Deck
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            haptics.click()
                            onSkipPrevious()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MikasaColors.SurfaceCard,
                        border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = MetrolistIcons.SkipPrevious,
                                contentDescription = "Previous",
                                tint = MikasaColors.TextPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptics.click()
                            onTogglePlayPause()
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = MikasaColors.RedPrimary,
                        contentColor = Color.White,
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(74.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (state.isBuffering) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(28.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = if (state.isPlaying) MetrolistIcons.Pause else MetrolistIcons.Play,
                                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            haptics.click()
                            onSkipNext()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MikasaColors.SurfaceCard,
                        border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = MetrolistIcons.SkipNext,
                                contentDescription = "Next",
                                tint = MikasaColors.TextPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Subtle Folio Engine Pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MikasaColors.SurfaceCard.copy(alpha = 0.85f),
                    border = BorderStroke(0.75.dp, MikasaColors.BorderSubtle),
                ) {
                    Text(
                        text = "MIKASA AUDIO • 3S CROSSFADE • SABR",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MikasaColors.TextSecondary,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
