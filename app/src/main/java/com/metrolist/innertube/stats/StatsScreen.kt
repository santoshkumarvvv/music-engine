package com.metrolist.innertube.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.textPrimary

/**
 * StarSound StatsScreen in stats/ wired to stats.StatsViewModel & StatsComponents.
 */
@Composable
fun StatsScreen(
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val totalPlays by viewModel.totalPlayEvents.collectAsStateWithLifecycle()
    val starredCount by viewModel.starredSongsCount.collectAsStateWithLifecycle()
    val topSongs by viewModel.topSongs.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(top = 14.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "stats_title") {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SatoshiFontFamily,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
                modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding),
            )
        }
        item(key = "stats_period") {
            StatPeriodSelector(selected = selectedPeriod, onSelect = viewModel::selectPeriod)
        }
        item(key = "stats_cards") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatSummaryCard("Plays", totalPlays.toString(), selectedPeriod.label, Modifier.weight(1f))
                StatSummaryCard("Starred", starredCount.toString(), "Library", Modifier.weight(1f))
            }
        }
        if (topSongs.isNotEmpty()) {
            item(key = "stats_songs_header") { SharedHomeSectionTitle("Most played") }
            itemsIndexed(topSongs, key = { idx, t -> "stat_s_${idx}_${t.videoId}" }) { idx, track ->
                val active = playerState.currentTrack?.videoId == track.videoId
                IrideFolioRankedSongRow(
                    rank = idx + 1,
                    track = track,
                    isActive = active,
                    isPlaying = active && playerState.isPlaying,
                    modifier = Modifier
                        .clickable { onPlayTracks(topSongs, idx) }
                        .padding(horizontal = IrideFolio.HorizontalPadding),
                )
            }
        }
    }
}
