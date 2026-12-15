package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.metrolist.innertube.viewmodels.LibraryViewModel
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IridePageLayout
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary

enum class MikasaLibraryFilter(val label: String) {
    STARRED("Starred"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PLAYLISTS("Playlists"),
    ALL_TRACKS("All Tracks"),
}

/**
 * StarSound-faithful Library Screen adapted to Mikasa (Pure Black + Crimson Red):
 * - Editorial IridePageLayout header ("Library")
 * - Rounded monospace search box (matching StarSound library.webp)
 * - Dual action pills: Shuffle + Crimson Red Starred / In rotation chip
 * - Gliding Crimson Red IrideMoodChipsRow filter tabs
 * - Starred Tracks 2x2 collage hero card with Play & Shuffle controls
 * - Circular Artist portraits carousel
 * - 2-column square FolioShape(8dp) Albums & Playlists cover grid with monospace captions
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
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val vmStarred by viewModel.starredTracks.collectAsStateWithLifecycle()
    val vmDbTracks by viewModel.dbTracks.collectAsStateWithLifecycle()
    val vmDbArtists by viewModel.dbArtists.collectAsStateWithLifecycle()
    val vmDbAlbums by viewModel.dbAlbums.collectAsStateWithLifecycle()

    val effectiveStarred = remember(vmStarred, starredTracks) {
        vmStarred.ifEmpty { starredTracks }
    }
    val effectiveTracks = remember(homeTracks, vmDbTracks) {
        (homeTracks + vmDbTracks).distinctBy { it.videoId }
    }
    val effectiveArtists = remember(homeArtists, vmDbArtists) {
        (homeArtists + vmDbArtists).distinctBy { it.browseId ?: it.name.lowercase() }
    }
    val effectiveAlbums = remember(homeAlbums, vmDbAlbums) {
        (homeAlbums + vmDbAlbums).distinctBy { it.id }
    }

    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }
    val listState = rememberLazyListState()

    val trimmedQuery = query.trim()

    val filteredStarred = remember(effectiveStarred, trimmedQuery) {
        if (trimmedQuery.isEmpty()) effectiveStarred
        else effectiveStarred.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.artist.contains(trimmedQuery, ignoreCase = true)
        }
    }

    val filteredAllTracks = remember(effectiveTracks, effectiveStarred, trimmedQuery) {
        val merged = (effectiveStarred + effectiveTracks).distinctBy { it.videoId }
        if (trimmedQuery.isEmpty()) merged
        else merged.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.artist.contains(trimmedQuery, ignoreCase = true)
        }
    }

    val artistsList = remember(effectiveArtists, effectiveStarred, effectiveTracks, trimmedQuery) {
        val base = if (effectiveArtists.isNotEmpty()) {
            effectiveArtists
        } else {
            (effectiveStarred + effectiveTracks)
                .distinctBy { it.artist.lowercase() }
                .map { t ->
                    ArtistProfile(
                        name = t.artist.substringBefore("•").trim().ifBlank { t.artist },
                        avatarUrl = t.thumbnail,
                        browseId = t.artistBrowseId,
                    )
                }
        }
        if (trimmedQuery.isEmpty()) base
        else base.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
    }

    val albumsList = remember(effectiveAlbums, effectiveTracks, trimmedQuery) {
        val explicitAlbums = effectiveAlbums.filterNot { it.isPlaylist }
        val base = if (explicitAlbums.isNotEmpty()) {
            explicitAlbums
        } else if (effectiveAlbums.isNotEmpty()) {
            effectiveAlbums
        } else {
            effectiveTracks
                .distinctBy { it.artist.lowercase() }
                .take(8)
                .mapIndexed { idx, track ->
                    AlbumCardData(
                        id = "lib_album_${idx}_${track.videoId}",
                        title = track.albumName?.takeIf { it.isNotBlank() } ?: track.title,
                        subtitle = track.artist.substringBefore("•").trim(),
                        artworkUrl = track.thumbnail,
                        isPlaylist = false,
                        year = track.year?.toIntOrNull(),
                    )
                }
        }
        if (trimmedQuery.isEmpty()) base
        else base.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.subtitle.orEmpty().contains(trimmedQuery, ignoreCase = true)
        }
    }

    val playlistsList = remember(effectiveAlbums, effectiveTracks, trimmedQuery) {
        val explicitPlaylists = effectiveAlbums.filter { it.isPlaylist }
        val base = if (explicitPlaylists.isNotEmpty()) {
            explicitPlaylists
        } else {
            effectiveTracks
                .distinctBy { it.artist.lowercase() }
                .take(6)
                .mapIndexed { idx, track ->
                    AlbumCardData(
                        id = "mix_lib_${idx}_${track.videoId}",
                        title = "${track.artist.substringBefore("•").trim()} Mix",
                        subtitle = "Playlist • Mikasa",
                        artworkUrl = track.thumbnail,
                        isPlaylist = true,
                    )
                }
        }
        if (trimmedQuery.isEmpty()) base
        else base.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.subtitle.orEmpty().contains(trimmedQuery, ignoreCase = true)
        }
    }

    val filterPairs = remember { MikasaLibraryFilter.entries.map { it to it.label } }

    val shufflePool = remember(selectedFilter, filteredStarred, filteredAllTracks) {
        if (selectedFilter == MikasaLibraryFilter.STARRED && filteredStarred.isNotEmpty()) {
            filteredStarred
        } else {
            filteredAllTracks
        }
    }

    IridePageLayout(
        title = "Library",
        state = listState,
        bottomPadding = bottomContentPadding + 28.dp,
    ) {
        // 1. StarSound Search Box + Dual Action Pills (exact library.webp top controls)
        item(key = "library_search_and_actions") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibrarySearchBox(
                    query = query,
                    onQueryChange = { viewModel.updateQuery(it) },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Shuffle Pill
                    Surface(
                        onClick = { onShuffleTracks(shufflePool) },
                        shape = FolioShape(14.dp),
                        color = MikasaColors.SurfaceCard,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.textPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Shuffle",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontSize = 13.5.sp,
                                ),
                                color = MaterialTheme.colorScheme.textPrimary,
                            )
                        }
                    }

                    // Crimson Red Chip — Starred / In Rotation
                    val isStarredTab = selectedFilter == MikasaLibraryFilter.STARRED
                    Surface(
                        onClick = {
                            if (isStarredTab && filteredStarred.isNotEmpty()) {
                                onPlayTracks(filteredStarred, 0)
                            } else {
                                viewModel.selectFilter(MikasaLibraryFilter.STARRED)
                            }
                        },
                        shape = FolioShape(14.dp),
                        color = if (isStarredTab) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isStarredTab) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = if (starredTracks.isNotEmpty()) Icons.Rounded.Star else Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MikasaColors.RedBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (starredTracks.isNotEmpty()) "Starred · ${starredTracks.size}" else "In rotation",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontSize = 13.5.sp,
                                ),
                                color = MaterialTheme.colorScheme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // 2. Gliding Crimson Red Filter Chips (reusing StarSound IrideMoodChipsRow)
        item(key = "library_filter_chips") {
            IrideMoodChipsRow(
                chips = filterPairs,
                currentValue = selectedFilter,
                onValueUpdate = { viewModel.selectFilter(it) },
                horizontalPadding = IrideFolio.HorizontalPadding,
            )
        }

        // 3. Filter-specific StarSound Folio Views
        when (selectedFilter) {
            MikasaLibraryFilter.STARRED -> {
                // Starred Tracks 2x2 Collage Hero Card
                item(key = "library_starred_hero") {
                    StarredLibraryHeroCard(
                        starredTracks = filteredStarred,
                        fallbackTracks = homeTracks,
                        onPlay = {
                            val pool = filteredStarred.ifEmpty { homeTracks }
                            if (pool.isNotEmpty()) onPlayTracks(pool, 0)
                        },
                        onShuffle = {
                            val pool = filteredStarred.ifEmpty { homeTracks }
                            if (pool.isNotEmpty()) onShuffleTracks(pool)
                        },
                    )
                }

                // Circular Artists Strip
                if (artistsList.isNotEmpty()) {
                    item(key = "library_artists_strip") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SharedHomeSectionTitle(title = "Artists")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = artistsList.take(12),
                                    key = { idx, artist -> "lib_artist_circle_${idx}_${artist.name}" },
                                ) { _, artist ->
                                    LibraryArtistCircleItem(
                                        artist = artist,
                                        onClick = { onOpenArtist(artist) },
                                    )
                                }
                            }
                        }
                    }
                }

                // Starred Tracks List
                if (filteredStarred.isNotEmpty()) {
                    item(key = "library_starred_tracks_header") {
                        SharedHomeSectionTitle(title = "Starred tracks")
                    }
                    itemsIndexed(
                        items = filteredStarred,
                        key = { idx, track -> "lib_starred_${idx}_${track.videoId}" },
                    ) { idx, track ->
                        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                            MikasaSongRow(
                                track = track,
                                isActive = playerState.currentTrack?.videoId == track.videoId,
                                isPlaying = playerState.isPlaying,
                                isStarred = true,
                                onClick = { onPlayTracks(filteredStarred, idx) },
                                onMoreClick = { onSongMoreClick(track) },
                                onStarClick = { onToggleStar(track) },
                            )
                        }
                    }
                }

                // Horizontal Albums & Playlists Cards Row
                if (albumsList.isNotEmpty()) {
                    item(key = "library_albums_horizontal_row") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SharedHomeSectionTitle(title = "Albums & playlists")
                            val albumsRowState = rememberLazyListState()
                            LazyRow(
                                state = albumsRowState,
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = albumsList.take(12),
                                    key = { idx, album -> "lib_album_card_${idx}_${album.id}" },
                                ) { _, album ->
                                    LibraryFolioAlbumCard(
                                        album = album,
                                        onClick = { activeAlbumSheet = album },
                                        modifier = Modifier.width(156.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            MikasaLibraryFilter.ALBUMS -> {
                if (albumsList.isEmpty()) {
                    item(key = "library_albums_empty") {
                        LibraryEmptyNotice("No albums match your filter.", onRefresh)
                    }
                } else {
                    val rows = albumsList.chunked(2)
                    itemsIndexed(
                        items = rows,
                        key = { rowIdx, _ -> "lib_albums_row_$rowIdx" },
                    ) { _, pair ->
                        LibraryTwoColumnAlbumRow(
                            pair = pair,
                            onOpenAlbum = { activeAlbumSheet = it },
                        )
                    }
                }
            }

            MikasaLibraryFilter.ARTISTS -> {
                if (artistsList.isEmpty()) {
                    item(key = "library_artists_empty") {
                        LibraryEmptyNotice("No artists loaded yet.", onRefresh)
                    }
                } else {
                    val rows = artistsList.chunked(3)
                    itemsIndexed(
                        items = rows,
                        key = { rowIdx, _ -> "lib_artists_grid_row_$rowIdx" },
                    ) { _, rowArtists ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowArtists.forEach { artist ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    LibraryArtistCircleItem(
                                        artist = artist,
                                        size = 94.dp,
                                        onClick = { onOpenArtist(artist) },
                                    )
                                }
                            }
                            repeat(3 - rowArtists.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            MikasaLibraryFilter.PLAYLISTS -> {
                if (playlistsList.isEmpty()) {
                    item(key = "library_playlists_empty") {
                        LibraryEmptyNotice("No playlists found.", onRefresh)
                    }
                } else {
                    val rows = playlistsList.chunked(2)
                    itemsIndexed(
                        items = rows,
                        key = { rowIdx, _ -> "lib_playlists_row_$rowIdx" },
                    ) { _, pair ->
                        LibraryTwoColumnAlbumRow(
                            pair = pair,
                            onOpenAlbum = { activeAlbumSheet = it },
                        )
                    }
                }
            }

            MikasaLibraryFilter.ALL_TRACKS -> {
                if (filteredAllTracks.isEmpty()) {
                    item(key = "library_all_empty") {
                        LibraryEmptyNotice("No tracks available yet.", onRefresh)
                    }
                } else {
                    itemsIndexed(
                        items = filteredAllTracks,
                        key = { idx, track -> "lib_all_${idx}_${track.videoId}" },
                    ) { idx, track ->
                        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                            MikasaSongRow(
                                track = track,
                                isActive = playerState.currentTrack?.videoId == track.videoId,
                                isPlaying = playerState.isPlaying,
                                isStarred = track.videoId in starredVideoIds,
                                onClick = { onPlayTracks(filteredAllTracks, idx) },
                                onMoreClick = { onSongMoreClick(track) },
                                onStarClick = { onToggleStar(track) },
                            )
                        }
                    }
                }
            }
        }
    }

    val sheetAlbum = activeAlbumSheet
    if (sheetAlbum != null) {
        MikasaCollectionTracksSheet(
            album = sheetAlbum,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = { tracks, idx ->
                onPlayTracks(tracks, idx)
                activeAlbumSheet = null
            },
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

@Composable
private fun LibrarySearchBox(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val boxShape = FolioShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(boxShape)
            .background(MikasaColors.SurfaceCard)
            .border(0.8.dp, MaterialTheme.colorScheme.strokeItemSoft, boxShape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.textTertiary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search library",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 14.sp,
                    ),
                    color = MaterialTheme.colorScheme.textTertiary,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.textPrimary,
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 14.sp,
                ),
                cursorBrush = SolidColor(MikasaColors.RedPrimary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun StarredLibraryHeroCard(
    starredTracks: List<TrackItem>,
    fallbackTracks: List<TrackItem>,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
) {
    val collageThumbs = remember(starredTracks, fallbackTracks) {
        val primary = starredTracks.mapNotNull { it.thumbnail?.takeIf { u -> u.isNotBlank() } }
        val extra = fallbackTracks.mapNotNull { it.thumbnail?.takeIf { u -> u.isNotBlank() } }
        (primary + extra).distinct().take(4)
    }

    val cardShape = FolioShape(16.dp)
    Surface(
        shape = cardShape,
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF28070C), MikasaColors.SurfaceCard)
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 2x2 Starred Artwork Collage
            val thumbShape = FolioShape(10.dp)
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(thumbShape)
                    .background(MikasaColors.Obsidian)
                    .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, thumbShape),
                contentAlignment = Alignment.Center,
            ) {
                if (collageThumbs.isEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MikasaColors.RedPrimary,
                        modifier = Modifier.size(36.dp),
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            AsyncImage(
                                model = collageThumbs[0],
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            AsyncImage(
                                model = collageThumbs.getOrElse(1) { collageThumbs[0] },
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            AsyncImage(
                                model = collageThumbs.getOrElse(2) { collageThumbs[0] },
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            AsyncImage(
                                model = collageThumbs.getOrElse(3) { collageThumbs[0] },
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MikasaColors.RedBright,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "STARRED COLLECTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        letterSpacing = 1.sp,
                    ),
                    color = MikasaColors.RedBright,
                )
                Text(
                    text = "Starred Tracks",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = if (starredTracks.isNotEmpty()) "${starredTracks.size} saved songs"
                    else "Tap ★ on any song to save",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                    ),
                    color = MaterialTheme.colorScheme.textSecondary,
                    maxLines = 1,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Surface(
                        onClick = onPlay,
                        shape = CircleShape,
                        color = MikasaColors.RedPrimary,
                        contentColor = Color.White,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Play",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                    Surface(
                        onClick = onShuffle,
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
                        contentColor = MaterialTheme.colorScheme.textPrimary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Shuffle",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryArtistCircleItem(
    artist: ArtistProfile,
    onClick: () -> Unit,
    size: Dp = 84.dp,
) {
    Column(
        modifier = Modifier
            .width(size + 6.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!artist.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artist.avatarUrl,
                    contentDescription = artist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Exact 2-column square Folio cover grid matching StarSound library.webp:
 * 1:1 FolioShape(8dp) cover, hairline border, bold monospace title, muted monospace "Artist • Year".
 */
@Composable
private fun LibraryTwoColumnAlbumRow(
    pair: List<AlbumCardData>,
    onOpenAlbum: (AlbumCardData) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        pair.forEach { album ->
            LibraryFolioAlbumCard(
                album = album,
                onClick = { onOpenAlbum(album) },
                modifier = Modifier.weight(1f),
            )
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun LibraryFolioAlbumCard(
    album: AlbumCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val coverShape = FolioShape(8.dp)
    Column(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(coverShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, coverShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!album.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = album.artworkUrl,
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.textTertiary,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val subtitleText = listOfNotNull(
            album.subtitle?.takeIf { it.isNotBlank() },
            album.year?.toString(),
        ).joinToString(" • ").ifBlank { if (album.isPlaylist) "Playlist" else "Album" }
        Text(
            text = subtitleText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 12.sp,
            ),
            color = MaterialTheme.colorScheme.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LibraryEmptyNotice(
    message: String,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
            ),
            color = MaterialTheme.colorScheme.textSecondary,
            textAlign = TextAlign.Center,
        )
        Surface(
            onClick = onRefresh,
            shape = FolioShape(10.dp),
            color = MaterialTheme.colorScheme.fillSelected,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        ) {
            Text(
                text = "Refresh feed",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = folioTypewriterFontFamily(),
                ),
                color = MikasaColors.RedSoft,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}
