package com.metrolist.innertube.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.MikasaAlbumGridCard
import com.metrolist.innertube.ui.components.MikasaArtistCard
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.components.SectionTitle
import com.metrolist.innertube.ui.theme.MikasaColors
import kotlin.math.roundToInt

enum class MikasaLibraryFilter(val label: String) {
    STARRED("Starred"),
    ARTISTS("Artists"),
    ALBUMS("Albums"),
    PLAYLISTS("Playlists"),
    ALL_TRACKS("All Tracks"),
}

private val LibraryHorizontalPadding = 20.dp
private val LibraryEaseOutQuart = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)

/**
 * StarSound-inspired Library Screen adapted for Mikasa (Pure Black + Crimson Red):
 * - 20dp horizontal padding & FolioShape 6-8dp / rounded 16-20dp cards
 * - Gliding crimson-red segmented chip bar
 * - 2x2 Artwork Collage Starred Tracks Hero Card with Play & Shuffle CTAs
 * - Circular Artists Carousel
 * - 2-Column Playlists & Albums Grids
 * - Index-salted LazyColumn/LazyRow keys throughout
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
    val starredArtwork = remember(starredTracks, homeTracks) {
        val fromStarred = starredTracks.mapNotNull { it.thumbnail?.takeIf(String::isNotBlank) }
        if (fromStarred.size >= 4) fromStarred.take(4)
        else (fromStarred + homeTracks.mapNotNull { it.thumbnail?.takeIf(String::isNotBlank) }).distinct().take(4)
    }

    LazyColumn(
        contentPadding = PaddingValues(top = 6.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF190507), MikasaColors.Obsidian, MikasaColors.PureBlack)
                )
            ),
    ) {
        // StarSound Editorial Header
        item(key = "lib_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LibraryHorizontalPadding, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "COLLECTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MikasaColors.RedBright,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MikasaColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MikasaColors.SurfaceActiveGold,
                    border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
                ) {
                    Text(
                        text = "${starredTracks.size} starred",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MikasaColors.RedSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh library",
                        tint = MikasaColors.RedBright,
                    )
                }
            }
        }

        // Gliding Crimson-Red Filter Chips Row (matching HomeScreen IrideMoodChipsRow)
        item(key = "lib_chips") {
            val filterChips: List<Pair<MikasaLibraryFilter?, String>> = remember {
                listOf<Pair<MikasaLibraryFilter?, String>>(null to "All") +
                    MikasaLibraryFilter.entries.map { it to it.label }
            }
            MikasaLibraryGlidingChips(
                chips = filterChips,
                currentValue = selectedFilter,
                onValueUpdate = { selectedFilter = it },
                horizontalPadding = LibraryHorizontalPadding,
            )
        }

        // 1. Starred Tracks Hero Card (StarSound 2x2 Collage + Crimson Play & Shuffle)
        if (selectedFilter == null || selectedFilter == MikasaLibraryFilter.STARRED) {
            item(key = "lib_starred_hero") {
                val playTarget = starredTracks.ifEmpty { combinedTracks }
                Surface(
                    onClick = { if (playTarget.isNotEmpty()) onPlayTracks(playTarget, 0) },
                    shape = RoundedCornerShape(20.dp),
                    color = MikasaColors.SurfaceCard,
                    border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LibraryHorizontalPadding),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF32080D), Color(0xFF190A0D), MikasaColors.SurfaceCard)
                                )
                            )
                            .padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            // 2x2 Collage Tile (FolioShape 8dp)
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(MikasaColors.RedPrimary, Color(0xFF470409))
                                        )
                                    )
                                    .border(1.dp, MikasaColors.RedSubtleBorder, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (starredArtwork.size >= 4) {
                                    Column(Modifier.fillMaxSize()) {
                                        Row(Modifier.weight(1f).fillMaxWidth()) {
                                            AsyncImage(model = starredArtwork[0], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                                            AsyncImage(model = starredArtwork[1], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                                        }
                                        Row(Modifier.weight(1f).fillMaxWidth()) {
                                            AsyncImage(model = starredArtwork[2], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                                            AsyncImage(model = starredArtwork[3], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0x66000000)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Starred",
                                        tint = Color.White,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "STARRED COLLECTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MikasaColors.RedBright,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Starred Tracks",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MikasaColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (starredTracks.isEmpty()) "Tap ★ on any track to save"
                                    else "${starredTracks.size} saved • Ready for offline queue",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MikasaColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = { if (playTarget.isNotEmpty()) onPlayTracks(playTarget, 0) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MikasaColors.RedPrimary,
                                        contentColor = Color.White,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Text("Play", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Surface(
                                        onClick = { if (playTarget.isNotEmpty()) onShuffleTracks(playTarget) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MikasaColors.SurfaceElevated,
                                        contentColor = MikasaColors.RedSoft,
                                        border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Text("Shuffle", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (starredTracks.isNotEmpty()) {
                item(key = "lib_starred_list") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(
                            title = "Saved Songs",
                            label = "Starred",
                            shuffleLabel = "Shuffle",
                            onShuffleClick = { onShuffleTracks(starredTracks) },
                            modifier = Modifier.padding(horizontal = LibraryHorizontalPadding),
                        )
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MikasaColors.SurfaceCard,
                            border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = LibraryHorizontalPadding),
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
        }

        // 2. Circular Artists Carousel
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.ARTISTS) && homeArtists.isNotEmpty()) {
            item(key = "lib_artists") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(
                        title = "Artists",
                        label = "Following",
                        modifier = Modifier.padding(horizontal = LibraryHorizontalPadding),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = LibraryHorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        itemsIndexed(
                            items = homeArtists,
                            key = { i, a -> "lib_artist_${i}_${a.browseId ?: a.name}" },
                        ) { _, artist ->
                            MikasaArtistCard(
                                artist = artist,
                                onClick = { onOpenArtist(artist) },
                            )
                        }
                    }
                }
            }
        }

        // 3. Playlists 2-Column Rounded Grid
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.PLAYLISTS) && playlistsOnly.isNotEmpty()) {
            item(key = "lib_playlists_grid") {
                val rows = playlistsOnly.take(8).chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(
                        title = "Playlists",
                        label = "Curated Mixes",
                        modifier = Modifier.padding(horizontal = LibraryHorizontalPadding),
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LibraryHorizontalPadding),
                    ) {
                        rows.forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                pair.forEach { playlist ->
                                    MikasaAlbumGridCard(
                                        album = playlist,
                                        onClick = { activeAlbumSheet = playlist },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 4. Albums 2-Column Rounded Grid
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.ALBUMS) && albumsOnly.isNotEmpty()) {
            item(key = "lib_albums_grid") {
                val rows = albumsOnly.take(8).chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(
                        title = "Albums",
                        label = "Releases",
                        modifier = Modifier.padding(horizontal = LibraryHorizontalPadding),
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LibraryHorizontalPadding),
                    ) {
                        rows.forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                pair.forEach { album ->
                                    MikasaAlbumGridCard(
                                        album = album,
                                        onClick = { activeAlbumSheet = album },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 5. All Tracks List
        if ((selectedFilter == null || selectedFilter == MikasaLibraryFilter.ALL_TRACKS) && combinedTracks.isNotEmpty()) {
            item(key = "lib_all_tracks_header") {
                SectionTitle(
                    title = "All Tracks",
                    label = "${combinedTracks.size} Songs",
                    shuffleLabel = "Shuffle",
                    onShuffleClick = { onShuffleTracks(combinedTracks) },
                    modifier = Modifier.padding(horizontal = LibraryHorizontalPadding),
                )
            }
            itemsIndexed(
                items = combinedTracks,
                key = { idx, t -> "lib_track_${idx}_${t.videoId}" },
            ) { idx, track ->
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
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
            onPlayTracks = onPlayTracks,
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

@Composable
private fun <E> MikasaLibraryGlidingChips(
    chips: List<Pair<E, String>>,
    currentValue: E?,
    onValueUpdate: (E) -> Unit,
    horizontalPadding: Dp = LibraryHorizontalPadding,
) {
    val density = LocalDensity.current
    val labelBoundsPx = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val selectedIndex = chips.indexOfFirst { it.first == currentValue }
    val targetBounds = if (selectedIndex >= 0) labelBoundsPx[selectedIndex] else null
    val scrollState = rememberScrollState()

    val animSpec = tween<Float>(durationMillis = 260, easing = LibraryEaseOutQuart)
    val indicatorX by animateFloatAsState(targetBounds?.first ?: 0f, animSpec, label = "libChipX")
    val indicatorW by animateFloatAsState(targetBounds?.second ?: 0f, animSpec, label = "libChipW")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .horizontalScroll(scrollState),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(horizontalPadding))
            chips.forEachIndexed { index, (value, label) ->
                val isSelected = currentValue == value
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = if (isSelected) MikasaColors.RedBright else MikasaColors.TextMuted,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onValueUpdate(value) }
                        .padding(vertical = 6.dp)
                        .onGloballyPositioned { coords ->
                            labelBoundsPx[index] =
                                coords.positionInParent().x to coords.size.width.toFloat()
                        },
                )
                if (index != chips.lastIndex) Spacer(Modifier.width(20.dp))
            }
            Spacer(Modifier.width(horizontalPadding))
        }
        Spacer(Modifier.height(3.dp))
        if (targetBounds != null) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorX.roundToInt(), 0) }
                    .width(with(density) { indicatorW.toDp() })
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(MikasaColors.RedPrimary),
            )
        } else {
            Spacer(Modifier.height(2.5.dp))
        }
    }
}
