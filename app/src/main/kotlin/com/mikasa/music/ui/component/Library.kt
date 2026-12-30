package com.mikasa.music.ui.component

import com.mikasa.music.navigation.AppRoutes
import androidx.compose.foundation.shape.CircleShape


import com.mikasa.music.ui.component.SongMenuIconButton

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.mikasa.music.ui.component.mikasaFolioCombinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.WatchEndpoint
import com.mikasa.music.R
import com.mikasa.music.db.entities.Album
import com.mikasa.music.db.entities.Artist
import com.mikasa.music.db.entities.Playlist
import com.mikasa.music.utils.spotify.account.isSpotifyPlaylistId
import com.mikasa.music.ui.menu.AlbumMenu
import com.mikasa.music.ui.menu.ArtistMenu
import com.mikasa.music.ui.menu.PlaylistMenu
import com.mikasa.music.ui.menu.YouTubePlaylistMenu
import kotlinx.coroutines.CoroutineScope

@Composable
fun LibraryArtistListItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    artist: Artist,
    showSubtitle: Boolean = true,
    modifier: Modifier = Modifier
) = ArtistListItem(
    artist = artist,
    showLikedIcon = false,
    showSubtitle = showSubtitle,
    trailingContent = {
        SongMenuIconButton(
            onClick = {
                menuState.show(anchored = true) {
                    ArtistMenu(
                        originalArtist = artist,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss
                    )
                }
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = stringResource(R.string.more_options)
            )
        }
    },
    modifier = modifier
        .fillMaxWidth()
        .clickable {
            navController.navigate(AppRoutes.artist(artist.id))
        }
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryArtistGridItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    artist: Artist,
    modifier: Modifier = Modifier
) = ArtistGridItem(
    artist = artist,
    showLikedIcon = false,
    fillMaxWidth = true,
    modifier = modifier
        .fillMaxWidth()
        .mikasaFolioCombinedClickable(
            onClick = {
                navController.navigate(AppRoutes.artist(artist.id))
            },
            onLongClick = {
                menuState.show(anchored = true) {
                    ArtistMenu(
                        originalArtist = artist,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss
                    )
                }
            }
        )
)

@Composable
fun LibraryAlbumListItem(
    modifier: Modifier = Modifier,
    navController: NavController,
    menuState: MenuState,
    album: Album,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    showSubtitle: Boolean = true,
    isOffline: Boolean = false,
) = AlbumListItem(
    album = album,
    showLikedIcon = false,
    showSubtitle = showSubtitle,
    isActive = isActive,
    isPlaying = isPlaying,
    trailingContent = {
        SongMenuIconButton(
            onClick = {
                menuState.show(anchored = true) {
                    AlbumMenu(
                        originalAlbum = album,
                        navController = navController,
                        onDismiss = menuState::dismiss
                    )
                }
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = stringResource(R.string.more_options)
            )
        }
    },
    modifier = modifier
        .fillMaxWidth()
        .clickable {
            navController.navigate(AppRoutes.album(album.id, offline = isOffline))
        }
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryAlbumGridItem(
    modifier: Modifier = Modifier,
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    album: Album,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    isOffline: Boolean = false,
) = AlbumGridItem(
    album = album,
    showLikedIcon = false,
    isActive = isActive,
    isPlaying = isPlaying,
    coroutineScope = coroutineScope,
    fillMaxWidth = true,
    modifier = modifier
        .fillMaxWidth()
        .mikasaFolioCombinedClickable(
            onClick = {
                navController.navigate(AppRoutes.album(album.id, offline = isOffline))
            },
            onLongClick = {
                menuState.show(anchored = true) {
                    AlbumMenu(
                        originalAlbum = album,
                        navController = navController,
                        onDismiss = menuState::dismiss
                    )
                }
            }
        )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryContinueListeningAlbumItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    album: Album,
    isActive: Boolean,
    isPlaying: Boolean,
    size: Dp,
    onAlbumSelected: () -> Unit,
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
) {
    AlbumGridItem(
        album = album,
        showLikedIcon = false,
        isActive = isActive,
        isPlaying = isPlaying,
        coroutineScope = coroutineScope,
        size = size,
        fillMaxWidth = true,
        modifier = modifier.width(size).mikasaFolioCombinedClickable(
            onClick = {
                onAlbumSelected()
                navController.navigate(AppRoutes.album(album.id, offline = isOffline))
            },
            onLongClick = {
                onAlbumSelected()
                menuState.show(anchored = true) {
                    AlbumMenu(originalAlbum = album, navController = navController, onDismiss = menuState::dismiss)
                }
            },
        ),
    )
}

@Composable
private fun SuggestedFollowActions(
    onFollow: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clickable(onClick = onFollow)
                .size(18.dp)
                .background(MaterialTheme.colorScheme.onSurface, CircleShape),
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = stringResource(R.string.subscribe),
                tint = MaterialTheme.colorScheme.background,
                modifier = Modifier.size(12.dp),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clickable(onClick = onDismiss)
                .size(18.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.close),
                contentDescription = stringResource(R.string.remove_suggested_follow_artist),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibrarySuggestedFollowArtistItem(
    navController: NavController,
    artist: Artist,
    onFollow: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) = ArtistGridItem(
    artist = artist,
    showLikedIcon = false,
    fillMaxWidth = true,
    badges = {
        SuggestedFollowActions(onFollow = onFollow, onDismiss = onDismiss)
    },
    modifier = modifier
        .fillMaxWidth()
        .mikasaFolioCombinedClickable(
            onClick = { navController.navigate(AppRoutes.artist(artist.id)) },
            onLongClick = onDismiss,
        )
)

@Composable
fun LibrarySuggestedFollowArtistListItem(
    navController: NavController,
    artist: Artist,
    onFollow: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) = ArtistListItem(
    artist = artist,
    showLikedIcon = false,
    badges = {
        SuggestedFollowActions(onFollow = onFollow, onDismiss = onDismiss)
    },
    modifier = modifier
        .fillMaxWidth()
        .clickable { navController.navigate(AppRoutes.artist(artist.id)) },
)

@Composable
fun LibraryPlaylistListItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    playlist: Playlist,
    showSubtitle: Boolean = true,
    modifier: Modifier = Modifier
) = PlaylistListItem(
    playlist = playlist,
    showSubtitle = showSubtitle,
    trailingContent = {
        SongMenuIconButton(
            onClick = {
                menuState.show(anchored = true) {
                    if (playlist.playlist.isEditable || playlist.songCount != 0 || isSpotifyPlaylistId(playlist.id)) {
                        PlaylistMenu(
                            playlist = playlist,
                            coroutineScope = coroutineScope,
                            onDismiss = menuState::dismiss
                        )
                    } else {
                        playlist.playlist.browseId?.let { browseId ->
                            YouTubePlaylistMenu(
                                playlist = PlaylistItem(
                                    id = browseId,
                                    title = playlist.playlist.name,
                                    author = null,
                                    songCountText = null,
                                    thumbnail = playlist.playlist.thumbnailUrl.orEmpty(),
                                    playEndpoint = WatchEndpoint(
                                        playlistId = browseId,
                                        params = playlist.playlist.playEndpointParams
                                    ),
                                    shuffleEndpoint = WatchEndpoint(
                                        playlistId = browseId,
                                        params = playlist.playlist.shuffleEndpointParams
                                    ),
                                    radioEndpoint = WatchEndpoint(
                                        playlistId = "RDAMPL$browseId",
                                        params = playlist.playlist.radioEndpointParams
                                    ),
                                    isEditable = false
                                ),
                                coroutineScope = coroutineScope,
                                onDismiss = menuState::dismiss
                            )
                        }
                    }
                }
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = stringResource(R.string.more_options)
            )
        }
    },
    modifier = modifier
        .fillMaxWidth()
        .clickable {
            val browseId = playlist.playlist.browseId
            if (!playlist.playlist.isEditable && playlist.songCount == 0 && browseId != null)
                navController.navigate(AppRoutes.onlinePlaylist(browseId))
            else
                navController.navigate(AppRoutes.localPlaylist(playlist.id))
        }
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryPlaylistGridItem(
    navController: NavController,
    menuState: MenuState,
    coroutineScope: CoroutineScope,
    playlist: Playlist,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
) = PlaylistGridItem(
    playlist = playlist,
    fillMaxWidth = true,
    isActive = isActive,
    isPlaying = isPlaying,
    modifier = modifier
        .fillMaxWidth()
        .mikasaFolioCombinedClickable(
            onClick = {
                val browseId = playlist.playlist.browseId
                if (!playlist.playlist.isEditable && playlist.songCount == 0 && browseId != null)
                    navController.navigate(AppRoutes.onlinePlaylist(browseId, offline = isOffline))
                else
                    navController.navigate(AppRoutes.localPlaylist(playlist.id, offline = isOffline))
            },
            onLongClick = {
                menuState.show(anchored = true) {
                    if (playlist.playlist.isEditable || playlist.songCount != 0 || isSpotifyPlaylistId(playlist.id)) {
                        PlaylistMenu(
                            playlist = playlist,
                            coroutineScope = coroutineScope,
                            onDismiss = menuState::dismiss
                        )
                    } else {
                        playlist.playlist.browseId?.let { browseId ->
                            YouTubePlaylistMenu(
                                playlist = PlaylistItem(
                                    id = browseId,
                                    title = playlist.playlist.name,
                                    author = null,
                                    songCountText = null,
                                    thumbnail = playlist.playlist.thumbnailUrl.orEmpty(),
                                    playEndpoint = WatchEndpoint(
                                        playlistId = browseId,
                                        params = playlist.playlist.playEndpointParams
                                    ),
                                    shuffleEndpoint = WatchEndpoint(
                                        playlistId = browseId,
                                        params = playlist.playlist.shuffleEndpointParams
                                    ),
                                    radioEndpoint = WatchEndpoint(
                                        playlistId = "RDAMPL$browseId",
                                        params = playlist.playlist.radioEndpointParams
                                    ),
                                    isEditable = false
                                ),
                                coroutineScope = coroutineScope,
                                onDismiss = menuState::dismiss
                            )
                        }
                    }
                }
            }
        )
)
