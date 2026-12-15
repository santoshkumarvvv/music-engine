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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary
import com.metrolist.innertube.viewmodels.LibraryViewModel

enum class MikasaLibraryFilter(val label: String) {
    STARRED("Starred"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PLAYLISTS("Playlists"),
    ALL_TRACKS("All"),
}

/**
 * Freshly built Mikasa Library screen wired onto untouched v1.0.42 LibraryViewModel + Room DB.
 * Layout:
 * - Library header + rounded search bar
 * - Shuffle and In rotation action buttons
 * - Five filter tabs with Starred selected and crimson red underline
 * - Starred Collection card (album covers, Starred Tracks title, red Play & dark Shuffle buttons)
 * - Artists circular photo row
 * - Albums & playlists cover cards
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

    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val effectiveStarred = remember(vmStarred, starredTracks) {
        vmStarred.ifEmpty { starredTracks }
    }
    val effectiveTracks = remember(homeTracks, vmDbTracks) {
        (homeTracks + vmDbTracks).distinctBy { it.videoId }
    }
    val effectiveArtists = remember(homeArtists, vmDbArtists, effectiveTracks) {
        val primary = (homeArtists + vmDbArtists).distinctBy { it.browseId ?: it.name.lowercase() }
        if (primary.isNotEmpty()) primary
        else effectiveTracks
            .distinctBy { it.artist.substringBefore(",").trim().lowercase() }
            .take(12)
            .map {
                ArtistProfile(
                    name = it.artist.substringBefore(",").trim(),
                    avatarUrl = it.thumbnail,
                    browseId = it.artistBrowseId,
                )
            }
    }
    val effectiveAlbums = remember(homeAlbums, vmDbAlbums, effectiveTracks) {
        val merged = (homeAlbums + vmDbAlbums).distinctBy { it.id }
        if (merged.isNotEmpty()) merged
        else effectiveTracks.distinctBy { it.artist.lowercase() }.take(8).mapIndexed { idx, t ->
            AlbumCardData(
                id = "lib_auto_${idx}_${t.videoId}",
                title = t.title,
                subtitle = t.artist,
                artworkUrl = t.thumbnail,
                isPlaylist = idx % 2 == 1,
            )
        }
    }

    val q = query.trim()
    val filteredStarred = remember(effectiveStarred, q) {
        if (q.isEmpty()) effectiveStarred
        else effectiveStarred.filter { it.title.contains(q, true) || it.artist.contains(q, true) }
    }
    val filteredTracks = remember(effectiveTracks, q) {
        if (q.isEmpty()) effectiveTracks
        else effectiveTracks.filter { it.title.contains(q, true) || it.artist.contains(q, true) }
    }
    val filteredArtists = remember(effectiveArtists, q) {
        if (q.isEmpty()) effectiveArtists
        else effectiveArtists.filter { it.name.contains(q, true) }
    }
    val filteredAlbums = remember(effectiveAlbums, q) {
        if (q.isEmpty()) effectiveAlbums
        else effectiveAlbums.filter {
            it.title.contains(q, true) || (it.subtitle?.contains(q, true) == true)
        }
    }
    val filteredPlaylists = remember(filteredAlbums) {
        filteredAlbums.filter { it.isPlaylist }.ifEmpty { filteredAlbums }
    }

    val filterPairs = remember { MikasaLibraryFilter.entries.map { it to it.label } }
    val shufflePool = remember(filteredStarred, filteredTracks) {
        filteredStarred.ifEmpty { filteredTracks }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
        contentPadding = PaddingValues(
            top = 10.dp,
            bottom = bottomContentPadding + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header + Search Bar + Shuffle & In rotation buttons
        item(key = "lib_top_block") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.6).sp,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )

                LibrarySearchInput(
                    query = query,
                    onQueryChange = { viewModel.setQuery(it) },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = { if (shufflePool.isNotEmpty()) onShuffleTracks(shufflePool) },
                        shape = FolioShape(14.dp),
                        color = MikasaColors.SurfaceCard,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                        modifier = Modifier.weight(1f).height(46.dp),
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
                                    fontFamily = SatoshiFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                ),
                                color = MaterialTheme.colorScheme.textPrimary,
                                maxLines = 1,
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            if (filteredTracks.isNotEmpty()) onPlayTracks(filteredTracks, 0)
                            else viewModel.selectFilter(MikasaLibraryFilter.STARRED)
                        },
                        shape = FolioShape(14.dp),
                        color = MikasaColors.SurfaceCard,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                        modifier = Modifier.weight(1f).height(46.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MikasaColors.RedBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "In rotation",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = SatoshiFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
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

        // Five Filter Tabs with red underline beneath active tab (Starred default)
        item(key = "lib_filter_tabs") {
            IrideMoodChipsRow(
                chips = filterPairs,
                currentValue = selectedFilter,
                onValueUpdate = { viewModel.selectFilter(it) },
                horizontalPadding = IrideFolio.HorizontalPadding,
            )
        }

        when (selectedFilter) {
            MikasaLibraryFilter.STARRED -> {
                // Starred Collection Hero Card
                item(key = "lib_starred_collection_card") {
                    StarredCollectionCard(
                        starredTracks = filteredStarred,
                        fallbackTracks = filteredTracks,
                        onPlay = {
                            val pool = filteredStarred.ifEmpty { filteredTracks }
                            if (pool.isNotEmpty()) onPlayTracks(pool, 0)
                        },
                        onShuffle = {
                            val pool = filteredStarred.ifEmpty { filteredTracks }
                            if (pool.isNotEmpty()) onShuffleTracks(pool)
                        },
                    )
                }

                // Artists Circle Row
                if (filteredArtists.isNotEmpty()) {
                    item(key = "lib_artists_row") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SharedHomeSectionTitle(title = "Artists")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = filteredArtists.take(12),
                                    key = { idx, artist -> "lib_artist_${idx}_${artist.name}" },
                                ) { _, artist ->
                                    LibraryArtistCircle(
                                        artist = artist,
                                        onClick = { onOpenArtist(artist) },
                                    )
                                }
                            }
                        }
                    }
                }

                // Starred Track rows if user has starred tracks
                if (filteredStarred.isNotEmpty()) {
                    item(key = "lib_starred_list_title") {
                        SharedHomeSectionTitle(title = "Starred tracks")
                    }
                    itemsIndexed(
                        items = filteredStarred.take(20),
                        key = { idx, t -> "lib_star_track_${idx}_${t.videoId}" },
                    ) { idx, track ->
                        val active = playerState.currentTrack?.videoId == track.videoId
                        Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                            MikasaSongRow(
                                track = track,
                                isCurrentTrack = active,
                                isPlaying = active && playerState.isPlaying,
                                isStarred = track.videoId in starredVideoIds,
                                onClick = { onPlayTracks(filteredStarred, idx) },
                                onToggleStar = { onToggleStar(track) },
                                onMoreClick = { onSongMoreClick(track) },
                            )
                        }
                    }
                }

                // Albums & playlists 2-column cover cards
                if (filteredAlbums.isNotEmpty()) {
                    item(key = "lib_albums_header") {
                        SharedHomeSectionTitle(title = "Albums & playlists")
                    }
                    val albumRows = filteredAlbums.take(8).chunked(2)
                    itemsIndexed(
                        items = albumRows,
                        key = { rowIdx, _ -> "lib_album_pair_$rowIdx" },
                    ) { _, pair ->
                        LibraryAlbumPairRow(
                            pair = pair,
                            onOpenAlbum = { activeAlbumSheet = it },
                        )
                    }
                }
            }

            MikasaLibraryFilter.ALBUMS -> {
                if (filteredAlbums.isEmpty()) {
                    item(key = "lib_empty_albums") { LibraryEmptyState("No albums found.", onRefresh) }
                } else {
                    itemsIndexed(filteredAlbums.chunked(2), key = { idx, _ -> "tab_alb_$idx" }) { _, pair ->
                        LibraryAlbumPairRow(pair = pair, onOpenAlbum = { activeAlbumSheet = it })
                    }
                }
            }

            MikasaLibraryFilter.ARTISTS -> {
                if (filteredArtists.isEmpty()) {
                    item(key = "lib_empty_artists") { LibraryEmptyState("No artists found.", onRefresh) }
                } else {
                    itemsIndexed(filteredArtists.chunked(3), key = { idx, _ -> "tab_art_$idx" }) { _, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            row.forEach { artist ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    LibraryArtistCircle(artist = artist, onClick = { onOpenArtist(artist) })
                                }
                            }
                            repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }

            MikasaLibraryFilter.PLAYLISTS -> {
                if (filteredPlaylists.isEmpty()) {
                    item(key = "lib_empty_pl") { LibraryEmptyState("No playlists found.", onRefresh) }
                } else {
                    itemsIndexed(filteredPlaylists.chunked(2), key = { idx, _ -> "tab_pl_$idx" }) { _, pair ->
                        LibraryAlbumPairRow(pair = pair, onOpenAlbum = { activeAlbumSheet = it })
                    }
                }
            }

            MikasaLibraryFilter.ALL_TRACKS -> {
                if (filteredTracks.isEmpty()) {
                    item(key = "lib_empty_all") { LibraryEmptyState("No tracks loaded yet.", onRefresh) }
                } else {
                    itemsIndexed(filteredTracks, key = { idx, t -> "tab_all_${idx}_${t.videoId}" }) { idx, track ->
                        val active = playerState.currentTrack?.videoId == track.videoId
                        Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                            MikasaSongRow(
                                track = track,
                                isCurrentTrack = active,
                                isPlaying = active && playerState.isPlaying,
                                isStarred = track.videoId in starredVideoIds,
                                onClick = { onPlayTracks(filteredTracks, idx) },
                                onToggleStar = { onToggleStar(track) },
                                onMoreClick = { onSongMoreClick(track) },
                            )
                        }
                    }
                }
            }
        }
    }

    val openSheetAlbum = activeAlbumSheet
    if (openSheetAlbum != null) {
        MikasaCollectionTracksSheet(
            album = openSheetAlbum,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = onPlayTracks,
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

@Composable
private fun LibrarySearchInput(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val shape = FolioShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(shape)
            .background(MikasaColors.SurfaceCard)
            .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.textSecondary,
            modifier = Modifier.size(19.dp),
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = "Search library...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 13.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.textTertiary,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(MikasaColors.RedBright),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.textPrimary,
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 13.5.sp,
                ),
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
private fun StarredCollectionCard(
    starredTracks: List<TrackItem>,
    fallbackTracks: List<TrackItem>,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
) {
    val covers = remember(starredTracks, fallbackTracks) {
        val a = starredTracks.mapNotNull { it.thumbnail?.takeIf { u -> u.isNotBlank() } }
        val b = fallbackTracks.mapNotNull { it.thumbnail?.takeIf { u -> u.isNotBlank() } }
        (a + b).distinct().take(2)
    }
    val shape = FolioShape(16.dp)

    Surface(
        shape = shape,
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
                        listOf(Color(0xFF23080C), MikasaColors.SurfaceCard)
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Dual album cover artwork tile
            val artShape = FolioShape(10.dp)
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(artShape)
                    .background(MikasaColors.Obsidian)
                    .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, artShape),
                contentAlignment = Alignment.Center,
            ) {
                if (covers.isEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MikasaColors.RedPrimary,
                        modifier = Modifier.size(34.dp),
                    )
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = covers[0],
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        AsyncImage(
                            model = covers.getOrElse(1) { covers[0] },
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x40000000)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Starred Collection",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        fontSize = 11.sp,
                    ),
                    color = MikasaColors.RedSoft,
                    maxLines = 1,
                )
                Text(
                    text = "Starred Tracks",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (starredTracks.isEmpty()) "${fallbackTracks.size} ready to play"
                    else "${starredTracks.size} saved tracks",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 11.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.textSecondary,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = onPlay,
                        shape = FolioShape(10.dp),
                        color = MikasaColors.RedPrimary,
                        modifier = Modifier.weight(1f).height(36.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Play",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SatoshiFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }

                    Surface(
                        onClick = onShuffle,
                        shape = FolioShape(10.dp),
                        color = MikasaColors.SurfaceElevated,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                        modifier = Modifier.weight(1f).height(36.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Shuffle",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SatoshiFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryArtistCircle(
    artist: ArtistProfile,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(78.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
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
                    tint = MaterialTheme.colorScheme.textTertiary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = SatoshiFontFamily,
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

@Composable
private fun LibraryAlbumPairRow(
    pair: List<AlbumCardData>,
    onOpenAlbum: (AlbumCardData) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        pair.forEach { album ->
            LibraryCoverCard(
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
private fun LibraryCoverCard(
    album: AlbumCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = FolioShape(10.dp)
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, shape),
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
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = SatoshiFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = album.subtitle?.takeIf { it.isNotBlank() }
                ?: if (album.isPlaylist) "Playlist" else "Album",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 11.5.sp,
            ),
            color = MaterialTheme.colorScheme.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LibraryEmptyState(
    message: String,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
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
                text = "Refresh",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MikasaColors.RedSoft,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}
