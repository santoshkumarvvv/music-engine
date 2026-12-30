package com.mikasa.music.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mikasa.music.R
import com.mikasa.music.db.entities.AlbumEntity
import com.mikasa.music.db.entities.ArtistEntity
import com.mikasa.music.db.entities.SongEntity
import com.mikasa.music.ui.component.CollectionExpansionKind
import com.mikasa.music.ui.component.EntrancePart
import com.mikasa.music.ui.component.detailItemEntrance
import com.mikasa.music.ui.component.rememberCollectionExpansionTile
import com.mikasa.music.ui.screens.stats.SharedStatsDataBox
import com.mikasa.music.ui.screens.stats.SharedStatsMetric
import com.mikasa.music.ui.screens.stats.SharedStatsSectionHeader
import com.mikasa.music.ui.screens.stats.SharedStatsTopItemCard
import com.mikasa.music.ui.screens.stats.SharedTopItemsCarousel
import com.mikasa.music.ui.theme.CollectionArtworkShape

@Composable
fun <T> TopItemsCarousel(items: List<T>, content: @Composable (index: Int, item: T) -> Unit) {
    Box(Modifier.detailItemEntrance(EntrancePart.Heading)) {
        SharedTopItemsCarousel(items, content)
    }
}

@Composable
fun TopArtistCard(rank: Int, artist: ArtistEntity, onClick: () -> Unit = {}) {
    SharedStatsTopItemCard(
        rank = rank,
        title = artist.name,
        subtitle = null,
        width = 160.dp,
        imageHeight = 160.dp,
        onClick = onClick,
        artwork = { modifier ->
            AsyncImage(
                model = artist.thumbnailUrl,
                contentDescription = artist.name,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        },
    )
}

@Composable
fun TopAlbumCard(rank: Int, album: AlbumEntity, artists: List<ArtistEntity>, onClick: () -> Unit = {}) {
    val (tap, cover) = rememberCollectionExpansionTile(
        CollectionExpansionKind.Album,
        album.id,
        artworkUrl = album.thumbnailUrl,
        title = album.title,
    )
    SharedStatsTopItemCard(
        rank = rank,
        title = album.title,
        subtitle = artists.joinToString(", ") { it.name },
        width = 200.dp,
        imageHeight = 200.dp,
        onClick = onClick,
        artwork = { modifier ->
            AsyncImage(
                model = album.thumbnailUrl,
                contentDescription = album.title,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        },
        tapModifier = tap,
        coverModifier = cover,
        artworkShape = CollectionArtworkShape,
    )
}

@Composable
fun TopSongCard(rank: Int, song: SongEntity, artists: List<ArtistEntity>, onClick: () -> Unit = {}) {
    SharedStatsTopItemCard(
        rank = rank,
        title = song.title,
        subtitle = artists.joinToString(", ") { it.name },
        width = 160.dp,
        imageHeight = 160.dp,
        onClick = onClick,
        artwork = { modifier ->
            AsyncImage(
                model = song.thumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        },
    )
}

@Composable
fun SectionHeader(title: String) = SharedStatsSectionHeader(title)

@Composable
fun StatsDataBox(totalMinutes: Long, totalSongs: Int, totalArtists: Int, totalAlbums: Int) {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    SharedStatsDataBox(
        title = stringResource(R.string.listening_stats),
        metrics = listOf(
            SharedStatsMetric(
                value = if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m",
                label = stringResource(R.string.listened),
                icon = painterResource(R.drawable.history),
            ),
            SharedStatsMetric(
                value = totalSongs.toString(),
                label = stringResource(R.string.songs_played),
                icon = painterResource(R.drawable.music_note),
            ),
            SharedStatsMetric(
                value = totalArtists.toString(),
                label = stringResource(R.string.artists),
                icon = painterResource(R.drawable.artist),
            ),
            SharedStatsMetric(
                value = totalAlbums.toString(),
                label = stringResource(R.string.albums),
                icon = painterResource(R.drawable.album),
            ),
        ),
    )
}
