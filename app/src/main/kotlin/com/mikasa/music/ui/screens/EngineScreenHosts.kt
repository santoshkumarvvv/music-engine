/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mikasa.engine.AlbumCardData
import com.mikasa.engine.ArtistProfile
import com.mikasa.engine.MusicPlayerController
import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.MusicDatabase as EngineMusicDatabase
import com.mikasa.engine.models.DailyChart
import com.mikasa.engine.playback.MikasaPlaybackBridge
import com.mikasa.engine.ui.screens.AlbumScreen as EngineAlbumScreen
import com.mikasa.engine.ui.screens.ArtistScreen as EngineArtistScreen
import com.mikasa.engine.ui.screens.BrowseScreen as EngineBrowseScreen
import com.mikasa.engine.ui.screens.HistoryScreen as EngineHistoryScreen
import com.mikasa.engine.ui.screens.LocalPlaylistScreen as EngineLocalPlaylistScreen
import com.mikasa.engine.ui.screens.MikasaPlayerScreen as EnginePlayerScreen
import com.mikasa.engine.ui.screens.MikasaSettingsScreen as EngineSettingsScreen
import com.mikasa.engine.ui.screens.MoodAndGenresScreen as EngineMoodAndGenresScreen
import com.mikasa.engine.ui.screens.OnlinePlaylistScreen as EngineOnlinePlaylistScreen
import com.mikasa.engine.ui.screens.RecognitionScreen as EngineRecognitionScreen
import com.mikasa.engine.ui.screens.StatsScreen as EngineStatsScreen
import com.mikasa.engine.ui.screens.playlist.DailyChartScreen as EngineDailyChartScreen
import com.mikasa.engine.ui.screens.playlist.DailyChartsWorldScreen as EngineDailyChartsWorldScreen
import com.mikasa.engine.ui.screens.playlist.TopPlaylistScreen as EngineTopPlaylistScreen
import com.mikasa.engine.ui.screens.search.LocalSearchScreen as EngineLocalSearchScreen
import com.mikasa.engine.ui.screens.settings.AboutScreen as EngineAboutScreen
import com.mikasa.engine.ui.screens.settings.AiSettings as EngineAiSettings
import com.mikasa.engine.ui.screens.settings.AlarmSettings as EngineAlarmSettings
import com.mikasa.engine.ui.screens.settings.AndroidAutoSettings as EngineAndroidAutoSettings
import com.mikasa.engine.ui.screens.settings.BackupAndRestore as EngineBackupAndRestore
import com.mikasa.engine.ui.screens.settings.ContentSettings as EngineContentSettings
import com.mikasa.engine.ui.screens.settings.DiscordLoginScreen as EngineDiscordLoginScreen
import com.mikasa.engine.ui.screens.settings.InterfaceSettings as EngineInterfaceSettings
import com.mikasa.engine.ui.screens.settings.LastFMSettings as EngineLastFMSettings
import com.mikasa.engine.ui.screens.settings.ListenTogetherSettings as EngineListenTogetherSettings
import com.mikasa.engine.ui.screens.settings.MyAccountScreen as EngineMyAccountScreen
import com.mikasa.engine.ui.screens.settings.NotesScreen as EngineNotesScreen
import com.mikasa.engine.ui.screens.settings.PlayerSettings as EnginePlayerSettings
import com.mikasa.engine.ui.screens.settings.PrivacySettings as EnginePrivacySettings
import com.mikasa.engine.ui.screens.settings.RockModuleScreen as EngineRockModuleScreen
import com.mikasa.engine.ui.screens.settings.RomanizationSettings as EngineRomanizationSettings
import com.mikasa.engine.ui.screens.settings.StorageSettings as EngineStorageSettings
import com.mikasa.engine.ui.screens.settings.UpdaterSettings as EngineUpdaterSettings
import com.mikasa.engine.ui.screens.wrapped.WrappedScreen as EngineWrappedScreen
import com.mikasa.music.BuildConfig
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.update.MikasaGitHubUpdateManager
import kotlinx.coroutines.launch

private object EngineChartNavCache {
    @Volatile
    var selectedChart: DailyChart? = null
}

private fun playEngineTracks(tracks: List<TrackItem>, index: Int) {
    if (tracks.isEmpty()) return
    MusicPlayerController.playQueue(tracks, index.coerceIn(0, tracks.lastIndex))
}

private fun shuffleEngineTracks(tracks: List<TrackItem>) {
    if (tracks.isEmpty()) return
    MusicPlayerController.playQueue(tracks.shuffled(), 0)
}

private fun openTrackArtistOrPlay(navController: NavHostController, track: TrackItem) {
    val browseId = track.artistBrowseId
    if (!browseId.isNullOrBlank()) {
        navController.navigate(
            AppRoutes.engineArtist(
                artistId = browseId,
                name = track.artist.substringBefore("•").trim(),
                avatarUrl = track.thumbnail.orEmpty(),
            ),
        )
    } else {
        MusicPlayerController.enqueuePlayNext(track)
    }
}

fun NavGraphBuilder.registerEngineRoutes(navController: NavHostController) {
    composable(
        route = AppRoutes.ENGINE_ALBUM,
        arguments = listOf(
            navArgument("albumId") { type = NavType.StringType },
            navArgument("title") { type = NavType.StringType; defaultValue = "" },
            navArgument("subtitle") { type = NavType.StringType; defaultValue = "" },
            navArgument("artwork") { type = NavType.StringType; defaultValue = "" },
        ),
    ) { entry ->
        val albumId = Uri.decode(entry.arguments?.getString("albumId").orEmpty())
        val title = Uri.decode(entry.arguments?.getString("title").orEmpty()).ifBlank { "Album" }
        val subtitle = Uri.decode(entry.arguments?.getString("subtitle").orEmpty()).ifBlank { null }
        val artwork = Uri.decode(entry.arguments?.getString("artwork").orEmpty()).ifBlank { null }
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        val albumCard = remember(albumId, title, subtitle, artwork) {
            AlbumCardData(
                id = albumId,
                title = title,
                subtitle = subtitle,
                artworkUrl = artwork,
                isPlaylist = false,
            )
        }
        EngineAlbumScreen(
            album = albumCard,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onShuffleTracks = ::shuffleEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
        )
    }

    composable(
        route = AppRoutes.ENGINE_ARTIST,
        arguments = listOf(
            navArgument("artistId") { type = NavType.StringType },
            navArgument("name") { type = NavType.StringType; defaultValue = "" },
            navArgument("avatar") { type = NavType.StringType; defaultValue = "" },
        ),
    ) { entry ->
        val artistId = Uri.decode(entry.arguments?.getString("artistId").orEmpty())
        val name = Uri.decode(entry.arguments?.getString("name").orEmpty()).ifBlank { "Artist" }
        val avatar = Uri.decode(entry.arguments?.getString("avatar").orEmpty()).ifBlank { null }
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        val profile = remember(artistId, name, avatar) {
            ArtistProfile(name = name, avatarUrl = avatar, browseId = artistId)
        }
        EngineArtistScreen(
            artist = profile,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onShuffleTracks = ::shuffleEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
            onOpenAlbum = { alb ->
                if (alb.isPlaylist) {
                    navController.navigate(
                        AppRoutes.engineOnlinePlaylist(
                            playlistId = alb.id,
                            title = alb.title,
                            subtitle = alb.subtitle.orEmpty(),
                            artworkUrl = alb.artworkUrl.orEmpty(),
                        ),
                    )
                } else {
                    navController.navigate(
                        AppRoutes.engineAlbum(
                            albumId = alb.id,
                            title = alb.title,
                            subtitle = alb.subtitle.orEmpty(),
                            artworkUrl = alb.artworkUrl.orEmpty(),
                        ),
                    )
                }
            },
            onOpenArtist = { next ->
                navController.navigate(
                    AppRoutes.engineArtist(
                        artistId = next.browseId ?: next.name,
                        name = next.name,
                        avatarUrl = next.avatarUrl.orEmpty(),
                    ),
                )
            },
        )
    }

    composable(
        route = AppRoutes.ENGINE_BROWSE,
        arguments = listOf(
            navArgument("browseId") { type = NavType.StringType },
            navArgument("title") { type = NavType.StringType; defaultValue = "Browse" },
        ),
    ) { entry ->
        val browseId = Uri.decode(entry.arguments?.getString("browseId").orEmpty())
        val title = Uri.decode(entry.arguments?.getString("title").orEmpty()).ifBlank { "Browse" }
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineBrowseScreen(
            browseId = browseId,
            title = title,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onShuffleTracks = ::shuffleEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
            onOpenAlbum = { alb ->
                navController.navigate(
                    AppRoutes.engineAlbum(
                        albumId = alb.id,
                        title = alb.title,
                        subtitle = alb.subtitle.orEmpty(),
                        artworkUrl = alb.artworkUrl.orEmpty(),
                    ),
                )
            },
        )
    }

    composable(route = AppRoutes.ENGINE_HISTORY) {
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineHistoryScreen(
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
        )
    }

    composable(
        route = AppRoutes.ENGINE_LOCAL_PLAYLIST,
        arguments = listOf(navArgument("title") { type = NavType.StringType; defaultValue = "Starred Tracks" }),
    ) { entry ->
        val title = Uri.decode(entry.arguments?.getString("title").orEmpty()).ifBlank { "Starred Tracks" }
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineLocalPlaylistScreen(
            title = title,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onShuffleTracks = ::shuffleEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
        )
    }

    composable(
        route = AppRoutes.ENGINE_ONLINE_PLAYLIST,
        arguments = listOf(
            navArgument("playlistId") { type = NavType.StringType },
            navArgument("title") { type = NavType.StringType; defaultValue = "" },
            navArgument("subtitle") { type = NavType.StringType; defaultValue = "" },
            navArgument("artwork") { type = NavType.StringType; defaultValue = "" },
        ),
    ) { entry ->
        val playlistId = Uri.decode(entry.arguments?.getString("playlistId").orEmpty())
        val title = Uri.decode(entry.arguments?.getString("title").orEmpty()).ifBlank { "Playlist" }
        val subtitle = Uri.decode(entry.arguments?.getString("subtitle").orEmpty()).ifBlank { null }
        val artwork = Uri.decode(entry.arguments?.getString("artwork").orEmpty()).ifBlank { null }
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        val card = remember(playlistId, title, subtitle, artwork) {
            AlbumCardData(
                id = playlistId,
                title = title,
                subtitle = subtitle,
                artworkUrl = artwork,
                isPlaylist = true,
            )
        }
        EngineOnlinePlaylistScreen(
            playlist = card,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onShuffleTracks = ::shuffleEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
        )
    }

    composable(route = AppRoutes.ENGINE_MOOD_AND_GENRES) {
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineMoodAndGenresScreen(
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onSelectGenre = { genre ->
                navController.navigate(AppRoutes.engineBrowse(genre.browseQuery, genre.title))
            },
        )
    }

    composable(route = AppRoutes.ENGINE_RECOGNITION) {
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineRecognitionScreen(
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTrack = { track -> playEngineTracks(listOf(track), 0) },
        )
    }

    composable(route = AppRoutes.ENGINE_STATS) {
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineStatsScreen(
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onOpenWrapped = { navController.navigate(AppRoutes.ENGINE_WRAPPED) },
        )
    }

    composable(route = AppRoutes.ENGINE_WRAPPED) {
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineWrappedScreen(
            bottomContentPadding = bottomPadding,
            onClose = { navController.popBackStack() },
        )
    }

    composable(route = AppRoutes.ENGINE_PLAYER) {
        val playerState by MusicPlayerController.playerState.collectAsState()
        val starred by MusicPlayerController.starredTracks.collectAsState()
        val cachedTracks by MusicPlayerController.cachedHomeTracks.collectAsState()
        val resolvedTrack = playerState.currentTrack ?: cachedTracks.firstOrNull()
        if (resolvedTrack != null) {
            val effectiveState = if (playerState.currentTrack != null) {
                playerState
            } else {
                playerState.copy(currentTrack = resolvedTrack)
            }
            val isStarred = starred.any { it.videoId == resolvedTrack.videoId }
            EnginePlayerScreen(
                state = effectiveState,
                isStarred = isStarred,
                onDismiss = { navController.popBackStack() },
                onTogglePlayPause = {
                    if (playerState.currentTrack != null) {
                        MusicPlayerController.togglePlayPause()
                    } else {
                        playEngineTracks(cachedTracks, 0)
                    }
                },
                onSkipNext = { MusicPlayerController.playNextInQueue() },
                onSkipPrevious = { MusicPlayerController.playPreviousInQueue() },
                onSeekTo = { pos -> MusicPlayerController.seekTo(pos) },
                onToggleStar = {
                    MusicPlayerController.toggleStarTrack(resolvedTrack)
                    MikasaPlaybackBridge.toggleFavoriteCurrent()
                },
                onOpenArtist = { openTrackArtistOrPlay(navController, resolvedTrack) },
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Select a song to start playing",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { navController.popBackStack() }) {
                        Text("Back")
                    }
                }
            }
        }
    }

    composable(route = AppRoutes.ENGINE_SETTINGS) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        val starredTracks by MusicPlayerController.starredTracks.collectAsState()
        val starredArtists by MusicPlayerController.starredArtists.collectAsState()
        val searchHistory by remember(context) {
            EngineMusicDatabase.getInstance(context).searchHistory()
        }.collectAsState(initial = emptyList())

        EngineSettingsScreen(
            versionName = BuildConfig.VERSION_NAME,
            starredTracksCount = starredTracks.size,
            starredArtistsCount = starredArtists.size,
            searchHistoryCount = searchHistory.size,
            bottomContentPadding = bottomPadding,
            onCheckForUpdate = {
                (context as? android.app.Activity)?.let { act ->
                    MikasaGitHubUpdateManager.checkOnStart(act, force = true)
                }
                Toast.makeText(context, "Checking GitHub releases...", Toast.LENGTH_SHORT).show()
            },
            onClearSearchHistory = {
                scope.launch {
                    EngineMusicDatabase.getInstance(context).clearSearchHistory()
                }
                Toast.makeText(context, "Search history cleared", Toast.LENGTH_SHORT).show()
            },
            onRefreshFeed = { navController.navigate(AppRoutes.HOME) },
            onOpenHistory = { navController.navigate(AppRoutes.ENGINE_HISTORY) },
            onOpenMoodAndGenres = { navController.navigate(AppRoutes.ENGINE_MOOD_AND_GENRES) },
            onOpenLocalPlaylist = { navController.navigate(AppRoutes.ENGINE_LOCAL_PLAYLIST) },
            onOpenEqualizer = { navController.navigate("settings/equalizer") },
            onOpenRecognition = { navController.navigate(AppRoutes.ENGINE_RECOGNITION) },
            onOpenStats = { navController.navigate(AppRoutes.ENGINE_STATS) },
            onOpenWrapped = { navController.navigate(AppRoutes.ENGINE_WRAPPED) },
            onOpenDailyCharts = { navController.navigate(AppRoutes.ENGINE_DAILY_CHARTS) },
            onOpenSettingsSub = { section ->
                when (section.lowercase()) {
                    "interface", "appearance", "settings" -> navController.navigate(AppRoutes.SETTINGS) { launchSingleTop = true }
                    "player" -> navController.navigate(AppRoutes.SETTINGS_PLAYER) { launchSingleTop = true }
                    "content" -> navController.navigate(AppRoutes.SETTINGS_CONTENT) { launchSingleTop = true }
                    "storage" -> navController.navigate(AppRoutes.SETTINGS_STORAGE) { launchSingleTop = true }
                    "privacy" -> navController.navigate(AppRoutes.SETTINGS_PRIVACY) { launchSingleTop = true }
                    "ai" -> navController.navigate(AppRoutes.SETTINGS_AI) { launchSingleTop = true }
                    "updater" -> navController.navigate(AppRoutes.SETTINGS_UPDATER) { launchSingleTop = true }
                    "about" -> navController.navigate(AppRoutes.SETTINGS_ABOUT) { launchSingleTop = true }
                    "account" -> navController.navigate(AppRoutes.SETTINGS_MY_ACCOUNT) { launchSingleTop = true }
                    "backup" -> navController.navigate(AppRoutes.SETTINGS_BACKUP_RESTORE) { launchSingleTop = true }
                    "android_auto" -> navController.navigate(AppRoutes.SETTINGS_ANDROID_AUTO) { launchSingleTop = true }
                    else -> navController.navigate("engine_settings_sub/${Uri.encode(section)}")
                }
            },
        )
    }

    composable(route = AppRoutes.ENGINE_DAILY_CHARTS) {
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineDailyChartsWorldScreen(
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onOpenChart = { chart ->
                EngineChartNavCache.selectedChart = chart
                navController.navigate("engine_daily_chart_detail")
            },
        )
    }

    composable(route = "engine_daily_chart_detail") {
        val chart = EngineChartNavCache.selectedChart
        val playerState by MusicPlayerController.playerState.collectAsState()
        val cachedTracks by MusicPlayerController.cachedHomeTracks.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        if (chart != null) {
            EngineDailyChartScreen(
                chart = chart,
                playerState = playerState,
                bottomContentPadding = bottomPadding,
                onBack = { navController.popBackStack() },
                onPlayTracks = ::playEngineTracks,
                onShuffleTracks = ::shuffleEngineTracks,
                onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
            )
        } else {
            EngineTopPlaylistScreen(
                title = "Top Charts",
                tracks = cachedTracks,
                playerState = playerState,
                bottomContentPadding = bottomPadding,
                onBack = { navController.popBackStack() },
                onPlayTracks = ::playEngineTracks,
                onShuffleTracks = ::shuffleEngineTracks,
                onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
            )
        }
    }

    composable(
        route = AppRoutes.ENGINE_TOP_PLAYLIST,
        arguments = listOf(navArgument("title") { type = NavType.StringType; defaultValue = "Top Playlist" }),
    ) { entry ->
        val title = Uri.decode(entry.arguments?.getString("title").orEmpty()).ifBlank { "Top Playlist" }
        val playerState by MusicPlayerController.playerState.collectAsState()
        val cachedTracks by MusicPlayerController.cachedHomeTracks.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        EngineTopPlaylistScreen(
            title = title,
            tracks = cachedTracks,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onBack = { navController.popBackStack() },
            onPlayTracks = ::playEngineTracks,
            onShuffleTracks = ::shuffleEngineTracks,
            onSongMoreClick = { openTrackArtistOrPlay(navController, it) },
        )
    }

    composable(
        route = AppRoutes.ENGINE_LOCAL_SEARCH,
        arguments = listOf(navArgument("query") { type = NavType.StringType; defaultValue = "" }),
    ) { entry ->
        val context = LocalContext.current
        val query = Uri.decode(entry.arguments?.getString("query").orEmpty())
        val playerState by MusicPlayerController.playerState.collectAsState()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        val localSongs by remember(context) {
            EngineMusicDatabase.getInstance(context).allSongs()
        }.collectAsState(initial = emptyList())
        val trackItems = remember(localSongs) {
            localSongs.map { e ->
                TrackItem(
                    videoId = e.id,
                    title = e.title,
                    artist = e.artist.ifBlank { "YouTube Music" },
                    thumbnail = e.thumbnailUrl,
                    duration = e.duration,
                    albumName = e.albumName,
                    year = e.year?.toString(),
                    artistBrowseId = e.artistBrowseId,
                )
            }
        }
        EngineLocalSearchScreen(
            query = query,
            localTracks = trackItems,
            playerState = playerState,
            bottomContentPadding = bottomPadding,
            onPlayTracks = ::playEngineTracks,
        )
    }

    composable(
        route = "engine_settings_sub/{section}",
        arguments = listOf(navArgument("section") { type = NavType.StringType }),
    ) { entry ->
        val section = Uri.decode(entry.arguments?.getString("section").orEmpty()).lowercase()
        val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        val back: () -> Unit = { navController.popBackStack() }
        when (section) {
            "interface", "appearance" -> EngineInterfaceSettings(bottomPadding, back)
            "player" -> EnginePlayerSettings(bottomPadding, back)
            "content" -> EngineContentSettings(bottomPadding, back)
            "storage" -> EngineStorageSettings(bottomPadding, back)
            "privacy" -> EnginePrivacySettings(bottomPadding, back)
            "about" -> EngineAboutScreen(BuildConfig.VERSION_NAME, bottomPadding, back)
            "account" -> EngineMyAccountScreen(bottomPadding, back)
            "ai" -> EngineAiSettings(bottomPadding, back)
            "alarm" -> EngineAlarmSettings(bottomPadding, back)
            "android_auto" -> EngineAndroidAutoSettings(bottomPadding, back)
            "backup" -> EngineBackupAndRestore(bottomPadding, back)
            "discord" -> EngineDiscordLoginScreen(bottomPadding, back)
            "lastfm" -> EngineLastFMSettings(bottomPadding, back)
            "listen_together" -> EngineListenTogetherSettings(bottomPadding, back)
            "updater" -> EngineUpdaterSettings(BuildConfig.VERSION_NAME, bottomPadding, back)
            "romanization" -> EngineRomanizationSettings(bottomPadding, back)
            "notes" -> EngineNotesScreen(bottomPadding, back)
            "rock" -> EngineRockModuleScreen(bottomPadding, back)
            else -> EngineAboutScreen(BuildConfig.VERSION_NAME, bottomPadding, back)
        }
    }
}
