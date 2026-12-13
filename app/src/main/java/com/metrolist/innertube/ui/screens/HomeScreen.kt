package com.metrolist.innertube.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertubex.pages.BrowseLink

/**
 * StarSound canonical HomeScreen entry-point (ui/screens/HomeScreen.kt) delegating directly
 * to the StarSound-factory-powered MikasaHomeScreen.
 */
@Composable
fun HomeScreen(
    homeState: MikasaHomeState,
    playerState: PlayerUiState,
    starredVideoIds: Set<String>,
    bottomContentPadding: Dp,
    fabBottomInset: Dp,
    onRefresh: () -> Unit,
    onSelectChip: (BrowseLink?) -> Unit,
    onPlayTracks: (tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int) -> Unit,
    onShuffleTracks: (tracks: List<TrackItem>) -> Unit,
    onToggleStar: (TrackItem) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
    onOpenSettings: () -> Unit,
) {
    MikasaHomeScreen(
        homeState = homeState,
        playerState = playerState,
        starredVideoIds = starredVideoIds,
        bottomContentPadding = bottomContentPadding,
        fabBottomInset = fabBottomInset,
        onRefresh = onRefresh,
        onSelectChip = onSelectChip,
        onPlayTracks = onPlayTracks,
        onShuffleTracks = onShuffleTracks,
        onToggleStar = onToggleStar,
        onSongMoreClick = onSongMoreClick,
        onOpenArtist = onOpenArtist,
        onOpenSettings = onOpenSettings,
    )
}
