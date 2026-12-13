package com.metrolist.innertube.ui.screens.playlist

import androidx.compose.foundation.BorderStroke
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
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.ChartMarketCatalog
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioCollectionControlPanel
import com.metrolist.innertube.ui.component.IrideFolioRankedSongRow
import com.metrolist.innertube.ui.screens.LocalPlaylistScreen
import com.metrolist.innertube.ui.screens.OnlinePlaylistScreen
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.viewmodels.ChartDirectoryViewModel

@Composable
fun AutoPlaylistScreen(
    title: String = "Starred",
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
) = LocalPlaylistScreen(
    title = title,
    playerState = playerState,
    bottomContentPadding = bottomContentPadding,
    onBack = onBack,
    onPlayTracks = onPlayTracks,
    onShuffleTracks = onShuffleTracks,
    onSongMoreClick = onSongMoreClick,
)

@Composable
fun TopPlaylistScreen(
    title: String = "Top 50",
    tracks: List<TrackItem>,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "top_pl_bar") {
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
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }
        item(key = "top_pl_controls") {
            IrideFolioCollectionControlPanel(
                onPlayClick = { if (tracks.isNotEmpty()) onPlayTracks(tracks, 0) },
                onShuffleClick = { if (tracks.isNotEmpty()) onShuffleTracks(tracks) },
                enabled = tracks.isNotEmpty(),
            )
        }
        itemsIndexed(tracks, key = { idx, t -> "top_t_${idx}_${t.videoId}" }) { idx, track ->
            val active = playerState.currentTrack?.videoId == track.videoId
            IrideFolioRankedSongRow(
                rank = idx + 1,
                track = track,
                isActive = active,
                isPlaying = active && playerState.isPlaying,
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

@Composable
fun DailyChartScreen(
    chart: DailyChart,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
) = TopPlaylistScreen(
    title = chart.market.title,
    tracks = chart.tracks,
    playerState = playerState,
    bottomContentPadding = bottomContentPadding,
    onBack = onBack,
    onPlayTracks = onPlayTracks,
    onShuffleTracks = onShuffleTracks,
    onSongMoreClick = onSongMoreClick,
)

@Composable
fun DailyChartsWorldScreen(
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onOpenChart: (DailyChart) -> Unit,
    viewModel: ChartDirectoryViewModel = hiltViewModel(),
) {
    val charts by viewModel.charts.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "world_charts_bar") {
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
                    text = "World charts",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }
        itemsIndexed(ChartMarketCatalog.markets, key = { idx, m -> "world_m_${idx}_${m.code}" }) { idx, market ->
            val matchedChart = charts.getOrNull(idx) ?: DailyChart(market, charts.firstOrNull()?.tracks.orEmpty())
            Surface(
                onClick = { onOpenChart(matchedChart) },
                shape = FolioShape(14.dp),
                color = MikasaColors.SurfaceCard,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = market.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                    )
                    Text(
                        text = market.code.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()),
                        color = MikasaColors.RedBright,
                    )
                }
            }
        }
    }
}

@Composable
fun OnlinePodcastScreen(
    podcast: AlbumCardData,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
) = OnlinePlaylistScreen(
    playlist = podcast,
    playerState = playerState,
    bottomContentPadding = bottomContentPadding,
    onBack = onBack,
    onPlayTracks = onPlayTracks,
    onShuffleTracks = onShuffleTracks,
    onSongMoreClick = onSongMoreClick,
)
