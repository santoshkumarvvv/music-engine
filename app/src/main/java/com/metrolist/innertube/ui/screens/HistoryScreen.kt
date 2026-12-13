package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.metrolist.innertube.ui.component.SongListItem
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.viewmodels.HistoryViewModel

/**
 * StarSound HistoryScreen wired to @HiltViewModel HistoryViewModel reading Room SQLite song history.
 */
@Composable
fun HistoryScreen(
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val tracks by viewModel.recentTracks.collectAsStateWithLifecycle()
    val totalPlays by viewModel.totalPlayEvents.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        item(key = "history_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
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
                    text = "History",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }

        item(key = "history_stats") {
            Text(
                text = "${tracks.size} cached tracks · $totalPlays logged plays",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = folioTypewriterFontFamily()),
                color = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding),
            )
        }

        itemsIndexed(tracks, key = { idx, t -> "hist_track_${idx}_${t.videoId}" }) { idx, track ->
            val isActive = playerState.currentTrack?.videoId == track.videoId
            SongListItem(
                track = track,
                isActive = isActive,
                isPlaying = isActive && playerState.isPlaying,
                modifier = Modifier
                    .clickable { onPlayTracks(tracks, idx) }
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                trailingContent = {
                    IconButton(onClick = { onSongMoreClick(track) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.textSecondary)
                    }
                },
            )
        }
    }
}
