package com.metrolist.innertube.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.SongListItem
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound Search sub-components: LocalSearchScreen, OnlineSearchResult, SearchArtistBackdrop,
 * SearchCompletion, SearchPredictionMatch, SearchRecallPanel, SearchScene.
 */
data class SearchPredictionMatch(
    val text: String,
    val isHistory: Boolean = false,
)

@Composable
fun SearchArtistBackdrop(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth().height(160.dp)) {
        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x55000000), MikasaColors.PureBlack))),
        )
    }
}

@Composable
fun SearchCompletion(
    matches: List<SearchPredictionMatch>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        matches.forEach { match ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(match.text) }
                    .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 10.dp),
            ) {
                Text(
                    text = match.text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = folioTypewriterFontFamily()),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
        }
    }
}

@Composable
fun SearchRecallPanel(
    recentQueries: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
    ) {
        SearchCompletion(
            matches = recentQueries.map { SearchPredictionMatch(it, isHistory = true) },
            onSelect = onSelect,
        )
    }
}

@Composable
fun LocalSearchScreen(
    query: String,
    localTracks: List<TrackItem>,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
) {
    val filtered = if (query.isBlank()) localTracks else localTracks.filter {
        it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
    }
    LazyColumn(
        contentPadding = PaddingValues(
            start = IrideFolio.HorizontalPadding,
            end = IrideFolio.HorizontalPadding,
            top = 8.dp,
            bottom = bottomContentPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        itemsIndexed(filtered, key = { idx, t -> "loc_s_${idx}_${t.videoId}" }) { idx, track ->
            val active = playerState.currentTrack?.videoId == track.videoId
            SongListItem(
                track = track,
                isActive = active,
                isPlaying = active && playerState.isPlaying,
                modifier = Modifier.clickable { onPlayTracks(filtered, idx) },
            )
        }
    }
}

@Composable
fun OnlineSearchResult(
    tracks: List<TrackItem>,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
) = LocalSearchScreen("", tracks, playerState, bottomContentPadding, onPlayTracks)

@Composable
fun SearchScene(
    title: String = "Search",
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.textSecondary,
            modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding, vertical = 8.dp),
        )
        content()
    }
}
