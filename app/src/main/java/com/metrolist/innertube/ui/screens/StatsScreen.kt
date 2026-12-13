package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioRankedSongRow
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.viewmodels.StatsViewModel

@Composable
fun StatsMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    letterSpacing = 1.sp,
                ),
                color = MikasaColors.RedSoft,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SatoshiFontFamily,
                    fontWeight = FontWeight.Black,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
            )
        }
    }
}

/**
 * StarSound StatsScreen wired to @HiltViewModel StatsViewModel (Room SQLite stats).
 */
@Composable
fun StatsScreen(
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onOpenWrapped: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val totalPlays by viewModel.totalPlayEvents.collectAsStateWithLifecycle()
    val starredCount by viewModel.starredCount.collectAsStateWithLifecycle()
    val topTracks by viewModel.topTracks.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "stats_header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MikasaColors.SurfaceCard)
                        .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "Listening statistics",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }

        item(key = "stats_metrics") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatsMetricTile("Logged plays", totalPlays.toString(), Modifier.weight(1f))
                StatsMetricTile("Starred tracks", starredCount.toString(), Modifier.weight(1f))
            }
        }

        item(key = "stats_wrapped_cta") {
            Surface(
                onClick = onOpenWrapped,
                shape = FolioShape(14.dp),
                color = Color(0xFF28070C),
                border = BorderStroke(1.dp, MikasaColors.RedPrimary),
                modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "MIKASA WRAPPED · REVERIE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            letterSpacing = 1.2.sp,
                        ),
                        color = MikasaColors.RedBright,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Open your interactive recap",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                }
            }
        }

        if (topTracks.isNotEmpty()) {
            item(key = "stats_top_header") {
                SharedHomeSectionTitle(title = "Top tracks")
            }
            itemsIndexed(topTracks, key = { idx, t -> "st_t_${idx}_${t.videoId}" }) { idx, track ->
                val active = playerState.currentTrack?.videoId == track.videoId
                IrideFolioRankedSongRow(
                    rank = idx + 1,
                    track = track,
                    isActive = active,
                    isPlaying = active && playerState.isPlaying,
                    modifier = Modifier
                        .clickable { onPlayTracks(topTracks, idx) }
                        .padding(horizontal = IrideFolio.HorizontalPadding),
                )
            }
        } else {
            item(key = "stats_empty") {
                Text(
                    text = "Play tracks to populate Room listening statistics.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = folioTypewriterFontFamily()),
                    color = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding),
                )
            }
        }
    }
}
