/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.ui.screens

import android.net.Uri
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
import com.mikasa.engine.playback.MikasaPlaybackBridge
import com.mikasa.engine.ui.screens.AlbumScreen as EngineAlbumScreen
import com.mikasa.engine.ui.screens.ArtistScreen as EngineArtistScreen
import com.mikasa.engine.ui.screens.BrowseScreen as EngineBrowseScreen
import com.mikasa.engine.ui.screens.HistoryScreen as EngineHistoryScreen
import com.mikasa.engine.ui.screens.LocalPlaylistScreen as EngineLocalPlaylistScreen
import com.mikasa.engine.ui.screens.MikasaPlayerScreen as EnginePlayerScreen
import com.mikasa.engine.ui.screens.MoodAndGenresScreen as EngineMoodAndGenresScreen
import com.mikasa.engine.ui.screens.OnlinePlaylistScreen as EngineOnlinePlaylistScreen
import com.mikasa.engine.ui.screens.playlist.TopPlaylistScreen as EngineTopPlaylistScreen
import com.mikasa.engine.ui.screens.search.LocalSearchScreen as EngineLocalSearchScreen
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.navigation.AppRoutes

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
}
