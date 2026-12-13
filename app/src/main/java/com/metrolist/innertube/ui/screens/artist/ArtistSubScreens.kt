package com.metrolist.innertube.ui.screens.artist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioRankedSongRow
import com.metrolist.innertube.ui.component.YouTubeGridItem
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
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

@Composable
fun ArtistAlbumsScreen(
    artistName: String,
    albums: List<AlbumCardData>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onOpenAlbum: (AlbumCardData) -> Unit,
) {
    val rows = albums.chunked(2)
    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "artist_albums_bar") { SubScreenTopBar("$artistName · Albums", onBack) }
        itemsIndexed(rows, key = { idx, _ -> "aa_row_$idx" }) { _, pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                pair.forEach { alb ->
                    YouTubeGridItem(
                        item = alb,
                        modifier = Modifier.weight(1f).clickable { onOpenAlbum(alb) },
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ArtistDiscographyScreen(
    artistName: String,
    albums: List<AlbumCardData>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onOpenAlbum: (AlbumCardData) -> Unit,
) = ArtistAlbumsScreen("$artistName · Discography", albums, bottomContentPadding, onBack, onOpenAlbum)

@Composable
fun ArtistItemsScreen(
    title: String,
    albums: List<AlbumCardData>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onOpenAlbum: (AlbumCardData) -> Unit,
) = ArtistAlbumsScreen(title, albums, bottomContentPadding, onBack, onOpenAlbum)

@Composable
fun ArtistSongsScreen(
    artistName: String,
    tracks: List<TrackItem>,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().background(MikasaColors.PureBlack),
    ) {
        item(key = "artist_songs_bar") { SubScreenTopBar("$artistName · Songs", onBack) }
        itemsIndexed(tracks, key = { idx, t -> "as_track_${idx}_${t.videoId}" }) { idx, track ->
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
