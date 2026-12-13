package com.metrolist.innertube.ui.screens.library

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.screens.MikasaLibraryScreen

/**
 * StarSound canonical LibraryMixScreen entry-point (ui/screens/library/LibraryMixScreen.kt)
 * wired to Mikasa's StarSound Folio Library screen.
 */
@Composable
fun LibraryMixScreen(
    starredTracks: List<TrackItem>,
    homeTracks: List<TrackItem>,
    homeArtists: List<ArtistProfile>,
    homeAlbums: List<AlbumCardData>,
    playerState: PlayerUiState,
    starredVideoIds: Set<String>,
    bottomContentPadding: Dp,
    onRefresh: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onToggleStar: (TrackItem) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
) {
    MikasaLibraryScreen(
        starredTracks = starredTracks,
        homeTracks = homeTracks,
        homeArtists = homeArtists,
        homeAlbums = homeAlbums,
        playerState = playerState,
        starredVideoIds = starredVideoIds,
        bottomContentPadding = bottomContentPadding,
        onRefresh = onRefresh,
        onPlayTracks = onPlayTracks,
        onShuffleTracks = onShuffleTracks,
        onToggleStar = onToggleStar,
        onSongMoreClick = onSongMoreClick,
        onOpenArtist = onOpenArtist,
    )
}
