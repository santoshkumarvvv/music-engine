package com.metrolist.innertube.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem

/**
 * StarSound IrideFolioMediaShelf ported directly from Fhox-dev/StarSound
 * (ui/component/IrideFolioMediaShelf.kt): routes audio tracks into SharedQuickPicksCarousel
 * and albums/playlists/artists into horizontal FolioShape(8dp) / CircleShape shelves.
 */
@Composable
fun IrideFolioMediaShelf(
    section: HomeSectionData,
    sectionIndex: Int,
    tileSize: Dp,
    playerState: PlayerUiState,
    onPlayTracks: (tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
    onOpenAlbum: (AlbumCardData) -> Unit,
) {
    when {
        section.tracks.isNotEmpty() && section.albums.isEmpty() && section.artists.isEmpty() -> {
            SharedQuickPicksCarousel(
                items = section.tracks.take(16),
                playerState = playerState,
                onTrackClick = { idx -> onPlayTracks(section.tracks, idx, sectionIndex) },
                onMoreClick = onSongMoreClick,
            )
        }
        section.albums.isNotEmpty() -> {
            LazyRow(
                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = section.albums,
                    key = { index, album -> "shelf_album_${sectionIndex}_${index}_${album.id}" },
                ) { _, album ->
                    StarSoundAlbumTile(
                        album = album,
                        size = tileSize,
                        onClick = { onOpenAlbum(album) },
                    )
                }
            }
        }
        section.artists.isNotEmpty() -> {
            LazyRow(
                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = section.artists,
                    key = { index, artist -> "shelf_artist_${sectionIndex}_${index}_${artist.name}" },
                ) { _, artist ->
                    StarSoundArtistCircleTile(
                        artist = artist,
                        size = 112.dp,
                        onClick = { onOpenArtist(artist) },
                    )
                }
            }
        }
        section.tracks.isNotEmpty() -> {
            SharedQuickPicksCarousel(
                items = section.tracks.take(12),
                playerState = playerState,
                onTrackClick = { idx -> onPlayTracks(section.tracks, idx, sectionIndex) },
                onMoreClick = onSongMoreClick,
            )
        }
    }
}
