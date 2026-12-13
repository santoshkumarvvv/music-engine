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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.formatDurationMs
import com.metrolist.innertube.ui.components.BlurredArtworkBackground
import com.metrolist.innertube.ui.components.rememberArtworkSeedColor
import com.metrolist.innertube.ui.components.rememberMetrolistHaptics
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

private val Mp3BackgroundColor = Color(0xFF060607)
private val Mp3FrameBorderColor = Color(0xFF3E3E44)
private val Mp3WheelSurfaceColor = Color(0xFF1A1A1E)
private val Mp3WheelCenterColor = Color(0xFF0A0A0C)
private val Mp3WheelBorderColor = Color(0xFF44444C)
private val Mp3ArtistTextColor = Color(0xFFB8B8BE)

/**
 * StarSound-faithful MP3 Player Screen (matching StarSound player.webp / IrideMp3Player)
 * adapted to Mikasa's Pure Black (#000000) + Crimson Red (#E50914) theme:
 * - Framed MP3 display bezel housing large 1:1 FolioShape(12dp) artwork, monospace timestamps,
 *   crimson seekbar, monospace track/artist metadata, and capsule [Star | More] pill
 * - Interactive in-bezel MENU view toggled from the click wheel
 * - Signature Circular Control Wheel (MENU / Rewind / FastForward / Radio + Crimson Center Play/Pause)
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
    var menuVisible by remember(track.videoId) { mutableStateOf(false) }

    val displayFraction = if (isSeeking) {
        sliderPos
    } else if (state.durationMs > 0L) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val currentPosMs = if (isSeeking && state.durationMs > 0L) {
        (sliderPos * state.durationMs).toLong()
    } else {
        state.positionMs
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Mp3BackgroundColor,
        contentColor = MaterialTheme.colorScheme.textPrimary,
        shape = FolioShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f)),
            )
        },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle blurred artwork ambient glow behind the top bezel
            BlurredArtworkBackground(
                artworkUrl = track.thumbnail,
                seedColor = seedColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x99060607),
                            0.65f to Color(0xE6060607),
                            1f to Mp3BackgroundColor,
                        )
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp)
                    .padding(top = 4.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 1. StarSound Framed MP3 Screen Bezel Card
                val bezelShape = FolioShape(18.dp)
                Surface(
                    shape = bezelShape,
                    color = Color(0xFF0A0A0D),
                    border = BorderStroke(1.dp, Mp3FrameBorderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    ) {
                        AnimatedContent(
                            targetState = menuVisible,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "mp3BezelContent",
                        ) { showMenu ->
                            if (!showMenu) {
                                // Main Artwork Screen (matching StarSound player.webp)
                                val artShape = FolioShape(12.dp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(artShape)
                                        .background(MikasaColors.SurfaceCard)
                                        .border(0.6.dp, MaterialTheme.colorScheme.strokeItemSoft, artShape),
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
                                            tint = MikasaColors.RedSoft,
                                            modifier = Modifier.size(64.dp),
                                        )
                                    }

                                    // Compact Crimson Red Badge on Starred / Queue
                                    if (isStarred || state.queueSize > 1) {
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            if (isStarred) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MikasaColors.RedPrimary.copy(alpha = 0.90f),
                                                ) {
                                                    Text(
                                                        text = "★ STARRED",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = folioTypewriterFontFamily(),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }
                                            if (state.queueSize > 1 && state.queueIndex >= 0) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color.Black.copy(alpha = 0.68f),
                                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.strokeCard),
                                                ) {
                                                    Text(
                                                        text = "${state.queueIndex + 1}/${state.queueSize}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = folioTypewriterFontFamily(),
                                                            fontSize = 10.sp,
                                                        ),
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                // In-bezel MP3 Menu View
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(FolioShape(12.dp))
                                        .background(Color(0xFF0E0E12))
                                        .border(0.6.dp, MaterialTheme.colorScheme.strokeItemSoft, FolioShape(12.dp))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(MikasaColors.RedPrimary),
                                            )
                                            Text(
                                                text = "MIKASA MP3 · MENU",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = folioTypewriterFontFamily(),
                                                    letterSpacing = 1.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = MaterialTheme.colorScheme.textPrimary,
                                            )
                                        }
                                        IconButton(
                                            onClick = { menuVisible = false },
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Close menu",
                                                tint = MaterialTheme.colorScheme.textSecondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.strokeItemSoft)

                                    Mp3MenuRow(
                                        icon = Icons.Rounded.MusicNote,
                                        label = "Now Playing Artwork",
                                        accent = true,
                                        onClick = { menuVisible = false },
                                    )
                                    Mp3MenuRow(
                                        icon = Icons.Rounded.Person,
                                        label = "Explore Artist",
                                        onClick = {
                                            menuVisible = false
                                            onDismiss()
                                            onOpenArtist()
                                        },
                                    )
                                    Mp3MenuRow(
                                        icon = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        label = if (isStarred) "Remove from Starred" else "Save to Starred",
                                        onClick = {
                                            haptics.click()
                                            onToggleStar()
                                        },
                                    )
                                    Mp3MenuRow(
                                        icon = Icons.Rounded.GraphicEq,
                                        label = if (state.queueSize > 0) {
                                            "Queue · Track ${(state.queueIndex + 1).coerceAtLeast(1)} of ${state.queueSize}"
                                        } else {
                                            "InnerTubeX · Crossfade Active"
                                        },
                                        onClick = { menuVisible = false },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Monospace Timestamps Row (matching player.webp: 0:06 ... 4:45)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = formatDurationMs(currentPosMs),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontSize = 11.5.sp,
                                ),
                                color = Mp3ArtistTextColor,
                            )
                            Text(
                                text = if (state.durationMs > 0L) formatDurationMs(state.durationMs) else track.duration,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontSize = 11.5.sp,
                                ),
                                color = Mp3ArtistTextColor,
                            )
                        }

                        // Sleek StarSound Flat Pill Crimson Seekbar (matching player.webp)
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
                                thumbColor = Color.White,
                                activeTrackColor = MikasaColors.RedPrimary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                            ),
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .width(14.dp)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            },
                            track = { sliderState ->
                                val fraction = sliderState.value.coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(MikasaColors.RedPrimary),
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Track Title + Artist + Capsule [ Star | More ] Pill (exact player.webp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.basicMarquee(initialDelayMillis = 2_000),
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                        fontSize = 13.sp,
                                    ),
                                    color = Mp3ArtistTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable {
                                        onDismiss()
                                        onOpenArtist()
                                    },
                                )
                            }

                            // StarSound Capsule Action Pill [ Star | More ]
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF131317),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isStarred) MikasaColors.RedSubtleBorder else Mp3FrameBorderColor,
                                ),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptics.click()
                                            onToggleStar()
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = "Star",
                                            tint = if (isStarred) MikasaColors.RedBright else Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptics.click()
                                            menuVisible = !menuVisible
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = "Menu",
                                            tint = if (menuVisible) MikasaColors.RedBright else Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // 2. Signature StarSound Circular Click Wheel (matching player.webp!)
                StarSoundClickWheel(
                    isPlaying = state.isPlaying,
                    isBuffering = state.isBuffering,
                    menuActive = menuVisible,
                    onMenuClick = {
                        haptics.click()
                        menuVisible = !menuVisible
                    },
                    onPlayPauseClick = {
                        haptics.confirm()
                        onTogglePlayPause()
                    },
                    onPreviousClick = {
                        haptics.click()
                        onSkipPrevious()
                    },
                    onNextClick = {
                        haptics.click()
                        onSkipNext()
                    },
                    onRadioArtistClick = {
                        haptics.click()
                        onDismiss()
                        onOpenArtist()
                    },
                )
            }
        }
    }
}

/**
 * StarSound Circular Control Wheel — outer brushed dark ring with MENU (12 o'clock),
 * Rewind (9 o'clock), FastForward (3 o'clock), Radio/Artist (6 o'clock), and centered
 * tactile Play/Pause button with Crimson Red active border ring.
 */
@Composable
private fun StarSoundClickWheel(
    isPlaying: Boolean,
    isBuffering: Boolean,
    menuActive: Boolean,
    onMenuClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onRadioArtistClick: () -> Unit,
) {
    val wheelSize = 232.dp
    val centerSize = 88.dp

    Box(
        modifier = Modifier
            .size(wheelSize)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF202026), Mp3WheelSurfaceColor, Color(0xFF141418))
                )
            )
            .border(1.dp, Mp3WheelBorderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // Top (12 o'clock): MENU
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(CircleShape)
                .clickable(onClick = onMenuClick)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "MENU",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 12.5.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (menuActive) MikasaColors.RedBright else Color.White.copy(alpha = 0.88f),
            )
        }

        // Left (9 o'clock): Previous / Rewind
        IconButton(
            onClick = onPreviousClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .size(52.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.FastRewind,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }

        // Right (3 o'clock): Next / FastForward
        IconButton(
            onClick = onNextClick,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .size(52.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.FastForward,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }

        // Bottom (6 o'clock): Radio / Artist Explore ((•))
        IconButton(
            onClick = onRadioArtistClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .size(52.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Podcasts,
                contentDescription = "Artist & Radio",
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(24.dp),
            )
        }

        // Center Tactile Play / Pause Circle with Crimson Red Active Ring
        val centerBorder = if (isPlaying || isBuffering) MikasaColors.RedPrimary else Color(0xFF5A5A64)
        Surface(
            onClick = onPlayPauseClick,
            shape = CircleShape,
            color = if (isPlaying) Color(0xFF140709) else Mp3WheelCenterColor,
            border = BorderStroke(if (isPlaying) 1.5.dp else 1.dp, centerBorder),
            modifier = Modifier.size(centerSize),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isBuffering) {
                    CircularProgressIndicator(
                        color = MikasaColors.RedBright,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp),
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Mp3MenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    accent: Boolean = false,
) {
    val rowShape = FolioShape(8.dp)
    Surface(
        onClick = onClick,
        shape = rowShape,
        color = if (accent) MaterialTheme.colorScheme.fillSelected else Color(0xFF15151A),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (accent) MikasaColors.RedSubtleBorder else MaterialTheme.colorScheme.strokeItemSoft,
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accent) MikasaColors.RedBright else MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 13.sp,
                    fontWeight = if (accent) FontWeight.Bold else FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}
