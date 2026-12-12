package com.metrolist.innertube.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.screens.MikasaHomeScreen
import com.metrolist.innertube.ui.screens.MikasaHomeState
import com.metrolist.innertube.ui.screens.MikasaLibraryScreen
import com.metrolist.innertube.ui.screens.MikasaSearchScreen
import com.metrolist.innertube.ui.screens.MikasaSettingsScreen
import com.metrolist.innertubex.pages.BrowseLink

/**
 * Canonical navigation routes for Mikasa (StarSound Folio architecture).
 * The "home" route points exclusively to MikasaHomeScreen; no legacy HomeScreen exists.
 */
object MikasaRoutes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
}

enum class MikasaNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME(MikasaRoutes.HOME, "Home", Icons.Rounded.Home),
    LIBRARY(MikasaRoutes.LIBRARY, "Library", Icons.Rounded.Bookmark),
    SEARCH(MikasaRoutes.SEARCH, "Search", Icons.Rounded.Search),
    SETTINGS(MikasaRoutes.SETTINGS, "Settings", Icons.Rounded.Settings),
}

@Composable
fun MikasaNavigationBuilder(
    activeTab: MikasaNavTab,
    versionName: String,
    homeState: MikasaHomeState,
    playerState: PlayerUiState,
    starredTracks: List<TrackItem>,
    starredArtistsCount: Int,
    starredVideoIds: Set<String>,
    searchHistory: List<String>,
    bottomChromeHeight: Dp,
    onRefreshHome: () -> Unit,
    onSelectChip: (BrowseLink?) -> Unit,
    onPlayTracks: (tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onToggleStar: (TrackItem) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
    onNavigateTab: (MikasaNavTab) -> Unit,
    onSaveHistory: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onCheckForUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "mikasa_navigation_builder",
        modifier = modifier.fillMaxSize(),
    ) { tab ->
        when (tab.route) {
            MikasaRoutes.HOME -> {
                MikasaHomeScreen(
                    homeState = homeState,
                    playerState = playerState,
                    starredVideoIds = starredVideoIds,
                    bottomContentPadding = bottomChromeHeight,
                    fabBottomInset = bottomChromeHeight,
                    onRefresh = onRefreshHome,
                    onSelectChip = onSelectChip,
                    onPlayTracks = onPlayTracks,
                    onShuffleTracks = onShuffleTracks,
                    onToggleStar = onToggleStar,
                    onSongMoreClick = onSongMoreClick,
                    onOpenArtist = onOpenArtist,
                    onOpenSettings = { onNavigateTab(MikasaNavTab.SETTINGS) },
                )
            }

            MikasaRoutes.LIBRARY -> {
                MikasaLibraryScreen(
                    starredTracks = starredTracks,
                    homeTracks = homeState.allTracks,
                    homeArtists = homeState.allArtists,
                    homeAlbums = homeState.allAlbums,
                    playerState = playerState,
                    starredVideoIds = starredVideoIds,
                    bottomContentPadding = bottomChromeHeight,
                    onRefresh = onRefreshHome,
                    onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                    onShuffleTracks = onShuffleTracks,
                    onToggleStar = onToggleStar,
                    onSongMoreClick = onSongMoreClick,
                    onOpenArtist = onOpenArtist,
                )
            }

            MikasaRoutes.SEARCH -> {
                MikasaSearchScreen(
                    searchHistory = searchHistory,
                    playerState = playerState,
                    starredVideoIds = starredVideoIds,
                    bottomContentPadding = bottomChromeHeight,
                    onSaveHistory = onSaveHistory,
                    onRemoveHistory = onRemoveHistory,
                    onClearHistory = onClearHistory,
                    onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                    onToggleStar = onToggleStar,
                    onSongMoreClick = onSongMoreClick,
                    onOpenArtist = onOpenArtist,
                )
            }

            MikasaRoutes.SETTINGS -> {
                MikasaSettingsScreen(
                    versionName = versionName,
                    starredTracksCount = starredTracks.size,
                    starredArtistsCount = starredArtistsCount,
                    searchHistoryCount = searchHistory.size,
                    bottomContentPadding = bottomChromeHeight,
                    onCheckForUpdate = onCheckForUpdate,
                    onClearSearchHistory = onClearHistory,
                    onRefreshFeed = onRefreshHome,
                )
            }
        }
    }
}
