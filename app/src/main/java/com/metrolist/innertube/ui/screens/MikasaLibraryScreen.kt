package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.MikasaAlbumCard
import com.metrolist.innertube.ui.components.MikasaArtistCard
import com.metrolist.innertube.ui.components.MikasaChipShelf
import com.metrolist.innertube.ui.components.MikasaSectionHeader
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.MikasaColors

enum class MikasaLibraryFilter(val label: String) {
    STARRED("Starred"),
    ARTISTS("Artists"),
    ALBUMS("Albums"),
    PLAYLISTS("Playlists"),
    ALL_TRACKS("All Tracks"),
}

/**
 * Metrolist-inspired Library screen with filter chips, Hero Starred card,
 * Artists carousel, Albums/Playlists collections, and Starred / All Tracks rows.
 */
@Composable
fun MikasaLibraryScreen(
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
    var selectedFilter by remember { mutableStateOf<MikasaLibraryFilter?>(null) }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val albumsOnly = remember(homeAlbums) { homeAlbums.filterNot { it.isPlaylist } }
    val playlistsOnly = remember(homeAlbums) { homeAlbums.filter { it.isPlaylist } }
    val combinedTracks = remember(starredTracks, homeTracks) {
        (starredTracks + homeTracks).distinctBy { it.videoId }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        // Header
        item(key = "lib_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MikasaColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh library",
                        tint = MikasaColors.GoldPrimary,
                    )
                }
            }
        }

        // Filter Chips (Metrolist LibraryFilterType chips)
        item(key = "lib_chips") {
            MikasaChipShelf(
                options = MikasaLibraryFilter.entries,
                selectedOption = selectedFilter,
                onSelectionChange = { selectedFilter = it },
                label = { it.label },
                allLabel = "All",
            )
        }

        // Hero Starred Card (visible on All or Starred filter)
        if (selectedFilter == null || selectedFilter == MikasaLibraryFilter.STARRED) {
            item(key = "lib_starred_hero") {
                Surface(
                    onClick = {
                        if (starredTracks.isNotEmpty()) onPlayTracks(starredTracks, 0)
                    },
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(112.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF2B2108),
                                        Color(0xFF1A160B),
                                        MikasaColors.SurfaceCard,
                                    )
                                )
                            )
                            .padding(horizontal = 18.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MikasaColors.GoldPrimary,
                                contentColor = MikasaColors.Obsidian,
                                modifier = Modifier.size(56.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Starred Tracks",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MikasaColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val countLabel = when (starredTracks.size) {
                                    0 -> "Tap the star on any song to save it"
                                    1 -> "1 saved track"
                                    else -> "${starredTracks.size} saved tracks"
                                }
                                Text(
                                    text = countLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MikasaColors.GoldChampagne,
                                )
                            }
                            if (starredTracks.isNotEmpty()) {
                                Surface(
                                    onClick = { onShuffleTracks(starredTracks) },
                                    shape = CircleShape,
                                    color = MikasaColors.SurfaceActiveGold,
                                    border = BorderStroke(1.dp, MikasaColors.GoldPrimary),
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = "Shuffle starred",
                                            tint = MikasaColors.GoldBright,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Starred Tracks List
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.STARRED) && starredTracks.isNotEmpty()) {
            item(key = "lib_starred_list") {
                Column {
                    MikasaSectionHeader(
                        title = "Starred",
                        actionLabel = "Shuffle",
                        onActionClick = { onShuffleTracks(starredTracks) },
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MikasaColors.SurfaceCard,
                        border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            starredTracks.forEachIndexed { idx, track ->
                                MikasaSongRow(
                                    track = track,
                                    isActive = playerState.currentTrack?.videoId == track.videoId,
                                    isPlaying = playerState.isPlaying,
                                    isStarred = true,
                                    onClick = { onPlayTracks(starredTracks, idx) },
                                    onMoreClick = { onSongMoreClick(track) },
                                    onStarClick = { onToggleStar(track) },
                                )
                                if (idx < starredTracks.lastIndex) {
                                    HorizontalDivider(
                                        color = MikasaColors.BorderSubtle,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Artists section
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.ARTISTS) && homeArtists.isNotEmpty()) {
            item(key = "lib_artists") {
                Column {
                    MikasaSectionHeader(title = "Artists", label = "${homeArtists.size} artists")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        itemsIndexed(homeArtists, key = { i, a -> "lib_artist_${i}_${a.browseId ?: a.name}" }) { _, artist ->
                            MikasaArtistCard(
                                artist = artist,
                                onClick = { onOpenArtist(artist) },
                            )
                        }
                    }
                }
            }
        }

        // Albums section
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.ALBUMS) && albumsOnly.isNotEmpty()) {
            item(key = "lib_albums") {
                Column {
                    MikasaSectionHeader(title = "Albums", label = "${albumsOnly.size} collections")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(albumsOnly, key = { i, a -> "lib_album_${i}_${a.id}" }) { _, album ->
                            MikasaAlbumCard(
                                album = album,
                                onClick = { activeAlbumSheet = album },
                            )
                        }
                    }
                }
            }
        }

        // Playlists section
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.PLAYLISTS) && playlistsOnly.isNotEmpty()) {
            item(key = "lib_playlists") {
                Column {
                    MikasaSectionHeader(title = "Playlists", label = "${playlistsOnly.size} playlists")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(playlistsOnly, key = { i, p -> "lib_playlist_${i}_${p.id}" }) { _, playlist ->
                            MikasaAlbumCard(
                                album = playlist,
                                onClick = { activeAlbumSheet = playlist },
                            )
                        }
                    }
                }
            }
        }

        // All Tracks section
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.ALL_TRACKS) && combinedTracks.isNotEmpty()) {
            item(key = "lib_all_tracks_header") {
                MikasaSectionHeader(
                    title = "All Tracks",
                    label = "${combinedTracks.size} tracks",
                    actionLabel = "Shuffle",
                    onActionClick = { onShuffleTracks(combinedTracks) },
                )
            }
            itemsIndexed(combinedTracks, key = { idx, t -> "lib_track_${idx}_${t.videoId}" }) { idx, track ->
                Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                    MikasaSongRow(
                        track = track,
                        isActive = playerState.currentTrack?.videoId == track.videoId,
                        isPlaying = playerState.isPlaying,
                        isStarred = track.videoId in starredVideoIds,
                        onClick = { onPlayTracks(combinedTracks, idx) },
                        onMoreClick = { onSongMoreClick(track) },
                        onStarClick = { onToggleStar(track) },
                    )
                }
            }
        }
    }

    val selectedAlbum = activeAlbumSheet
    if (selectedAlbum != null) {
        MikasaCollectionTracksSheet(
            album = selectedAlbum,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx) },
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}
