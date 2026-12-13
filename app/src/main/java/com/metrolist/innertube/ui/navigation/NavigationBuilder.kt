package com.metrolist.innertube.ui.navigation

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.eq.EqEditorScreen
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.ui.screens.AlbumScreen
import com.metrolist.innertube.ui.screens.ArtistScreen
import com.metrolist.innertube.ui.screens.BrowseScreen
import com.metrolist.innertube.ui.screens.HistoryScreen
import com.metrolist.innertube.ui.screens.HomeScreen
import com.metrolist.innertube.ui.screens.LocalPlaylistScreen
import com.metrolist.innertube.ui.screens.MikasaHomeState
import com.metrolist.innertube.ui.screens.MikasaSearchScreen
import com.metrolist.innertube.ui.screens.MikasaSettingsScreen
import com.metrolist.innertube.ui.screens.MoodAndGenresScreen
import com.metrolist.innertube.ui.screens.OnlinePlaylistScreen
import com.metrolist.innertube.ui.screens.RecognitionScreen
import com.metrolist.innertube.ui.screens.StatsScreen
import com.metrolist.innertube.ui.screens.library.LibraryMixScreen
import com.metrolist.innertube.ui.screens.playlist.DailyChartScreen
import com.metrolist.innertube.ui.screens.playlist.DailyChartsWorldScreen
import com.metrolist.innertube.ui.screens.settings.AboutScreen
import com.metrolist.innertube.ui.screens.settings.AiSettings
import com.metrolist.innertube.ui.screens.settings.AlarmSettings
import com.metrolist.innertube.ui.screens.settings.AndroidAutoSettings
import com.metrolist.innertube.ui.screens.settings.BackupAndRestore
import com.metrolist.innertube.ui.screens.settings.ContentSettings
import com.metrolist.innertube.ui.screens.settings.DiscordLoginScreen
import com.metrolist.innertube.ui.screens.settings.InterfaceSettings
import com.metrolist.innertube.ui.screens.settings.LastFMSettings
import com.metrolist.innertube.ui.screens.settings.ListenTogetherSettings
import com.metrolist.innertube.ui.screens.settings.MyAccountScreen
import com.metrolist.innertube.ui.screens.settings.NotesScreen
import com.metrolist.innertube.ui.screens.settings.PlayerSettings
import com.metrolist.innertube.ui.screens.settings.PrivacySettings
import com.metrolist.innertube.ui.screens.settings.RockModuleScreen
import com.metrolist.innertube.ui.screens.settings.RomanizationSettings
import com.metrolist.innertube.ui.screens.settings.StorageSettings
import com.metrolist.innertube.ui.screens.settings.UpdaterSettings
import com.metrolist.innertube.ui.screens.wrapped.WrappedScreen
import com.metrolist.innertubex.pages.BrowseLink

/**
 * Canonical navigation routes for Mikasa (full StarSound Folio route table):
 * 4 primary dock tabs + 13 core detail routes + 18 settings sub-routes.
 */
object MikasaRoutes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ARTIST = "artist"
    const val ALBUM = "album"
    const val ONLINE_PLAYLIST = "online_playlist"
    const val BROWSE = "browse"
    const val LOCAL_PLAYLIST = "local_playlist"
    const val MOOD_AND_GENRES = "mood_and_genres"
    const val HISTORY = "history"
    const val RECOGNITION = "recognition"
    const val EQUALIZER = "equalizer"
    const val STATS = "stats"
    const val WRAPPED = "wrapped"
    const val DAILY_CHARTS = "daily_charts"
    const val DAILY_CHART_DETAIL = "daily_chart_detail"
    const val SETTINGS_SUB = "settings_sub"
}

sealed interface MikasaDestination {
    val route: String

    data class Artist(val profile: ArtistProfile) : MikasaDestination {
        override val route: String = MikasaRoutes.ARTIST
    }

    data class Album(val album: AlbumCardData) : MikasaDestination {
        override val route: String = MikasaRoutes.ALBUM
    }

    data class OnlinePlaylist(val playlist: AlbumCardData) : MikasaDestination {
        override val route: String = MikasaRoutes.ONLINE_PLAYLIST
    }

    data class Browse(val browseId: String, val title: String) : MikasaDestination {
        override val route: String = MikasaRoutes.BROWSE
    }

    data class LocalPlaylist(val title: String = "Starred Tracks") : MikasaDestination {
        override val route: String = MikasaRoutes.LOCAL_PLAYLIST
    }

    data object MoodAndGenres : MikasaDestination {
        override val route: String = MikasaRoutes.MOOD_AND_GENRES
    }

    data object History : MikasaDestination {
        override val route: String = MikasaRoutes.HISTORY
    }

    data object Recognition : MikasaDestination {
        override val route: String = MikasaRoutes.RECOGNITION
    }

    data object Equalizer : MikasaDestination {
        override val route: String = MikasaRoutes.EQUALIZER
    }

    data object Stats : MikasaDestination {
        override val route: String = MikasaRoutes.STATS
    }

    data object Wrapped : MikasaDestination {
        override val route: String = MikasaRoutes.WRAPPED
    }

    data object DailyCharts : MikasaDestination {
        override val route: String = MikasaRoutes.DAILY_CHARTS
    }

    data class DailyChartDetail(val chart: DailyChart) : MikasaDestination {
        override val route: String = MikasaRoutes.DAILY_CHART_DETAIL
    }

    data class SettingsPage(val key: String) : MikasaDestination {
        override val route: String = "${MikasaRoutes.SETTINGS_SUB}/$key"
    }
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
    val detailStack = remember { mutableStateListOf<MikasaDestination>() }

    val popBack: () -> Unit = {
        if (detailStack.isNotEmpty()) detailStack.removeAt(detailStack.lastIndex)
    }

    BackHandler(enabled = detailStack.isNotEmpty(), onBack = popBack)

    val openInAppArtist: (ArtistProfile) -> Unit = { profile ->
        detailStack.add(MikasaDestination.Artist(profile))
    }

    val openInAppAlbumOrPlaylist: (AlbumCardData) -> Unit = { card ->
        if (card.isPlaylist) {
            detailStack.add(MikasaDestination.OnlinePlaylist(card))
        } else {
            detailStack.add(MikasaDestination.Album(card))
        }
    }

    val currentOverlay = detailStack.lastOrNull()

    AnimatedContent(
        targetState = currentOverlay ?: activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "mikasa_navigation_builder",
        modifier = modifier.fillMaxSize(),
    ) { target ->
        when (target) {
            is MikasaDestination.Artist -> ArtistScreen(
                artist = target.profile,
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onShuffleTracks = onShuffleTracks,
                onSongMoreClick = onSongMoreClick,
                onOpenAlbum = openInAppAlbumOrPlaylist,
                onOpenArtist = openInAppArtist,
            )

            is MikasaDestination.Album -> AlbumScreen(
                album = target.album,
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onShuffleTracks = onShuffleTracks,
                onSongMoreClick = onSongMoreClick,
            )

            is MikasaDestination.OnlinePlaylist -> OnlinePlaylistScreen(
                playlist = target.playlist,
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onShuffleTracks = onShuffleTracks,
                onSongMoreClick = onSongMoreClick,
            )

            is MikasaDestination.Browse -> BrowseScreen(
                browseId = target.browseId,
                title = target.title,
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onShuffleTracks = onShuffleTracks,
                onSongMoreClick = onSongMoreClick,
                onOpenAlbum = openInAppAlbumOrPlaylist,
            )

            is MikasaDestination.LocalPlaylist -> LocalPlaylistScreen(
                title = target.title,
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onShuffleTracks = onShuffleTracks,
                onSongMoreClick = onSongMoreClick,
            )

            is MikasaDestination.MoodAndGenres -> MoodAndGenresScreen(
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onSelectGenre = { genre ->
                    detailStack.add(
                        MikasaDestination.Browse(
                            browseId = "query:${genre.browseQuery}",
                            title = genre.title,
                        )
                    )
                },
            )

            is MikasaDestination.History -> HistoryScreen(
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onSongMoreClick = onSongMoreClick,
            )

            is MikasaDestination.Recognition -> RecognitionScreen(
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTrack = { track -> onPlayTracks(listOf(track), 0, 0) },
            )

            is MikasaDestination.Equalizer -> EqEditorScreen(
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
            )

            is MikasaDestination.Stats -> StatsScreen(
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onOpenWrapped = { detailStack.add(MikasaDestination.Wrapped) },
            )

            is MikasaDestination.Wrapped -> WrappedScreen(
                bottomContentPadding = bottomChromeHeight,
                onClose = popBack,
            )

            is MikasaDestination.DailyCharts -> DailyChartsWorldScreen(
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onOpenChart = { chart -> detailStack.add(MikasaDestination.DailyChartDetail(chart)) },
            )

            is MikasaDestination.DailyChartDetail -> DailyChartScreen(
                chart = target.chart,
                playerState = playerState,
                bottomContentPadding = bottomChromeHeight,
                onBack = popBack,
                onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
                onShuffleTracks = onShuffleTracks,
                onSongMoreClick = onSongMoreClick,
            )

            is MikasaDestination.SettingsPage -> when (target.key) {
                "interface" -> InterfaceSettings(bottomChromeHeight, popBack)
                "player" -> PlayerSettings(bottomChromeHeight, popBack)
                "content" -> ContentSettings(bottomChromeHeight, popBack)
                "storage" -> StorageSettings(bottomChromeHeight, popBack)
                "privacy" -> PrivacySettings(bottomChromeHeight, popBack)
                "about" -> AboutScreen(versionName, bottomChromeHeight, popBack)
                "account" -> MyAccountScreen(bottomChromeHeight, popBack)
                "ai" -> AiSettings(bottomChromeHeight, popBack)
                "alarm" -> AlarmSettings(bottomChromeHeight, popBack)
                "android_auto" -> AndroidAutoSettings(bottomChromeHeight, popBack)
                "backup" -> BackupAndRestore(bottomChromeHeight, popBack)
                "discord" -> DiscordLoginScreen(bottomChromeHeight, popBack)
                "lastfm" -> LastFMSettings(bottomChromeHeight, popBack)
                "listen_together" -> ListenTogetherSettings(bottomChromeHeight, popBack)
                "updater" -> UpdaterSettings(versionName, bottomChromeHeight, popBack)
                "romanization" -> RomanizationSettings(bottomChromeHeight, popBack)
                "notes" -> NotesScreen(bottomChromeHeight, popBack)
                else -> RockModuleScreen(bottomChromeHeight, popBack)
            }

            is MikasaNavTab -> when (target.route) {
                MikasaRoutes.HOME -> HomeScreen(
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
                    onOpenArtist = openInAppArtist,
                    onOpenSettings = { onNavigateTab(MikasaNavTab.SETTINGS) },
                )

                MikasaRoutes.LIBRARY -> LibraryMixScreen(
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
                    onOpenArtist = openInAppArtist,
                )

                MikasaRoutes.SEARCH -> MikasaSearchScreen(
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
                    onOpenArtist = openInAppArtist,
                )

                MikasaRoutes.SETTINGS -> MikasaSettingsScreen(
                    versionName = versionName,
                    starredTracksCount = starredTracks.size,
                    starredArtistsCount = starredArtistsCount,
                    searchHistoryCount = searchHistory.size,
                    bottomContentPadding = bottomChromeHeight,
                    onCheckForUpdate = onCheckForUpdate,
                    onClearSearchHistory = onClearHistory,
                    onRefreshFeed = onRefreshHome,
                    onOpenHistory = { detailStack.add(MikasaDestination.History) },
                    onOpenMoodAndGenres = { detailStack.add(MikasaDestination.MoodAndGenres) },
                    onOpenLocalPlaylist = { detailStack.add(MikasaDestination.LocalPlaylist()) },
                    onOpenEqualizer = { detailStack.add(MikasaDestination.Equalizer) },
                    onOpenRecognition = { detailStack.add(MikasaDestination.Recognition) },
                    onOpenStats = { detailStack.add(MikasaDestination.Stats) },
                    onOpenWrapped = { detailStack.add(MikasaDestination.Wrapped) },
                    onOpenDailyCharts = { detailStack.add(MikasaDestination.DailyCharts) },
                    onOpenSettingsSub = { key -> detailStack.add(MikasaDestination.SettingsPage(key)) },
                )
            }
        }
    }
}
