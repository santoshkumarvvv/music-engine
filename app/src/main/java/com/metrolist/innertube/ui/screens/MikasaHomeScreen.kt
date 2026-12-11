package com.metrolist.innertube.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.MikasaAlbumCard
import com.metrolist.innertube.ui.components.MikasaArtistCard
import com.metrolist.innertube.ui.components.ChipShelf
import com.metrolist.innertube.ui.components.MikasaFeaturedCard
import com.metrolist.innertube.ui.components.GenreCard
import com.metrolist.innertube.ui.components.SectionTitle
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertubex.pages.BrowseLink
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val DEFAULT_MIKASA_MOOD_CHIPS: List<BrowseLink> = listOf(
    BrowseLink(id = "mood_pop", title = "Pop"),
    BrowseLink(id = "mood_house", title = "House"),
    BrowseLink(id = "mood_deep_house", title = "Deep House"),
    BrowseLink(id = "mood_bollywood", title = "Bollywood"),
    BrowseLink(id = "mood_chill", title = "Chill"),
    BrowseLink(id = "mood_lofi", title = "Lo-Fi"),
    BrowseLink(id = "mood_workout", title = "Workout"),
    BrowseLink(id = "mood_party", title = "Party"),
    BrowseLink(id = "mood_romantic", title = "Romantic"),
    BrowseLink(id = "mood_focus", title = "Focus"),
    BrowseLink(id = "mood_hiphop", title = "Hip-Hop"),
    BrowseLink(id = "mood_indie", title = "Indie"),
)

data class MikasaHomeState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val chips: List<BrowseLink> = DEFAULT_MIKASA_MOOD_CHIPS,
    val selectedChip: BrowseLink? = null,
    val homePage: HomePage? = null,
    val allTracks: List<TrackItem> = emptyList(),
    val allArtists: List<ArtistProfile> = emptyList(),
    val allAlbums: List<AlbumCardData> = emptyList(),
)

/**
 * Metrolist-inspired Jetpack Compose HomeScreen for Mikasa:
 * - PullToRefreshBox + scroll-reactive Shuffle & Refresh Floating Action Buttons
 * - Mood/Genre ChipShelf wired to InnerTubeEngine.home(params)
 * - Featured Banner, Artist Carousel, Picked For You Song Rows, and Album/Playlist Shelves
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MikasaHomeScreen(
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
    val listState = rememberLazyListState()
    var showFloatingActions by remember { mutableStateOf(true) }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val fabNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    when {
                        available.y < -1.5f -> showFloatingActions = false
                        available.y > 1.5f -> showFloatingActions = true
                    }
                }
                return Offset.Zero
            }
        }
    }

    val pullToRefreshState = rememberPullToRefreshState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF14120D), MikasaColors.Obsidian, MikasaColors.PureBlack)
                )
            )
            .nestedScroll(fabNestedScrollConnection),
    ) {
        PullToRefreshBox(
            isRefreshing = homeState.isRefreshing,
            onRefresh = onRefresh,
            state = pullToRefreshState,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = bottomContentPadding + 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Top Brand Header
                item(key = "home_top_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MikasaColors.SurfaceActiveGold,
                            border = BorderStroke(1.2.dp, MikasaColors.GoldPrimary),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = "Mikasa",
                                    tint = MikasaColors.GoldBright,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mikasa",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MikasaColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "YouTube Music • SABR Audio",
                                style = MaterialTheme.typography.labelSmall,
                                color = MikasaColors.GoldPrimary,
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = MikasaColors.TextSecondary,
                            )
                        }
                    }
                }

                // Mood / Genre Horizontal ChipShelf (always visible — Pop, House, Deep House + live YouTube Music moods)
                item(key = "home_chips") {
                    val moodChips = homeState.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS }
                    ChipShelf(
                        options = moodChips,
                        selectedOption = homeState.selectedChip,
                        onSelectionChange = onSelectChip,
                        label = { it.title },
                        allLabel = "For you",
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                }

                // Loading state
                if (homeState.isLoading && homeState.allTracks.isEmpty()) {
                    item(key = "home_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MikasaColors.GoldPrimary)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Loading Mikasa feed…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MikasaColors.TextSecondary,
                                )
                            }
                        }
                    }
                } else if (homeState.error != null && homeState.allTracks.isEmpty()) {
                    // Error Box with Retry (like Metrolist HomeScreen ErrorBox)
                    item(key = "home_error") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MikasaColors.SurfaceCard,
                            border = BorderStroke(1.dp, MikasaColors.ErrorRed.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "Unable to load Home feed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MikasaColors.ErrorRed,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = homeState.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MikasaColors.TextSecondary,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = onRefresh,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MikasaColors.GoldPrimary,
                                        contentColor = MikasaColors.Obsidian,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Try again", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // 1) Featured Banner
                    val spotlight = homeState.allTracks.firstOrNull()
                    if (spotlight != null) {
                        item(key = "home_featured") {
                            MikasaFeaturedCard(
                                track = spotlight,
                                onPlayClick = {
                                    val queue = buildList {
                                        add(spotlight)
                                        addAll(homeState.allTracks.filterNot { it.videoId == spotlight.videoId })
                                    }
                                    onPlayTracks(queue, 0, 0)
                                },
                            )
                        }
                    }

                    // 2) Artist Carousel Shelf (horizontal circular avatars)
                    if (homeState.allArtists.isNotEmpty()) {
                        item(key = "home_artist_carousel") {
                            Column {
                                SectionTitle(
                                    title = "Inspired by your favorite artists",
                                    label = "Artists",
                                    thumbnailUrl = homeState.allArtists.firstOrNull()?.avatarUrl,
                                    isArtistEndpoint = true,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    items(
                                        items = homeState.allArtists.take(14),
                                        key = { it.browseId ?: it.name },
                                    ) { artist ->
                                        MikasaArtistCard(
                                            artist = artist,
                                            onClick = { onOpenArtist(artist) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3) Render every HomePage section (Songs, Albums/Playlists, Artists)
                    val sections = homeState.homePage?.sections.orEmpty()
                    var trackSectionIdx = 0

                    sections.forEachIndexed { idx, section ->
                        when {
                            section.albums.isNotEmpty() && section.albums.size >= section.tracks.size -> {
                                item(key = "section_albums_${idx}_${section.header}") {
                                    Column {
                                        SectionTitle(
                                            title = section.header,
                                            label = "Collections",
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            items(
                                                items = section.albums.take(12),
                                                key = { "${idx}_${it.id}" },
                                            ) { album ->
                                                MikasaAlbumCard(
                                                    album = album,
                                                    onClick = { activeAlbumSheet = album },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            section.tracks.isNotEmpty() -> {
                                val secIndex = trackSectionIdx++
                                item(key = "section_songs_${idx}_${section.header}") {
                                    Column {
                                        SectionTitle(
                                            title = section.header,
                                            label = if (secIndex == 0) "Quick Picks" else "Listen Again",
                                            shuffleLabel = "Shuffle",
                                            onShuffleClick = { onShuffleTracks(section.tracks) },
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = MikasaColors.SurfaceCard,
                                            border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp),
                                        ) {
                                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                                section.tracks.take(8).forEachIndexed { songIdx, track ->
                                                    MikasaSongRow(
                                                        track = track,
                                                        isActive = playerState.currentTrack?.videoId == track.videoId,
                                                        isPlaying = playerState.isPlaying,
                                                        isStarred = track.videoId in starredVideoIds,
                                                        onClick = { onPlayTracks(section.tracks, songIdx, secIndex) },
                                                        onMoreClick = { onSongMoreClick(track) },
                                                        onStarClick = { onToggleStar(track) },
                                                    )
                                                    if (songIdx < minOf(section.tracks.size, 8) - 1) {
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

                            section.artists.isNotEmpty() -> {
                                item(key = "section_artists_${idx}_${section.header}") {
                                    Column {
                                        SectionTitle(
                                            title = section.header,
                                            label = "Artists",
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        ) {
                                            items(
                                                items = section.artists,
                                                key = { "${idx}_${it.browseId ?: it.name}" },
                                            ) { artist ->
                                                MikasaArtistCard(
                                                    artist = artist,
                                                    onClick = { onOpenArtist(artist) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Moods & Genres GenreCard shelf (Metrolist HomeComponents.GenreCard pattern)
                    item(key = "home_moods_genre_cards") {
                        val moodChips = homeState.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS }
                        val columns = moodChips.chunked(2)
                        Column {
                            SectionTitle(
                                title = "Moods & Genres",
                                label = "Explore",
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(columns, key = { col -> col.joinToString("_") { it.id } }) { pair ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.width(152.dp),
                                    ) {
                                        pair.forEachIndexed { idx, chip ->
                                            val shape = if (idx == 0) {
                                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                                            } else {
                                                RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                                            }
                                            GenreCard(
                                                title = chip.title,
                                                selected = homeState.selectedChip == chip,
                                                shape = shape,
                                                onClick = {
                                                    onSelectChip(if (homeState.selectedChip == chip) null else chip)
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Fallback Picked For You song shelf if home sections had only albums/playlists
                    if (trackSectionIdx == 0 && homeState.allTracks.isNotEmpty()) {
                        item(key = "home_fallback_picked") {
                            Column {
                                SectionTitle(
                                    title = "Picked for you",
                                    label = "Quick Picks",
                                    shuffleLabel = "Shuffle",
                                    onShuffleClick = { onShuffleTracks(homeState.allTracks) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MikasaColors.SurfaceCard,
                                    border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                ) {
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        homeState.allTracks.take(12).forEachIndexed { idx, track ->
                                            MikasaSongRow(
                                                track = track,
                                                isActive = playerState.currentTrack?.videoId == track.videoId,
                                                isPlaying = playerState.isPlaying,
                                                isStarred = track.videoId in starredVideoIds,
                                                onClick = { onPlayTracks(homeState.allTracks, idx, 0) },
                                                onMoreClick = { onSongMoreClick(track) },
                                                onStarClick = { onToggleStar(track) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scroll-reactive Floating Action Buttons (inspired directly by Metrolist HomeScreen.kt)
        AnimatedVisibility(
            visible = showFloatingActions && homeState.allTracks.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = fabBottomInset + 14.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SmallFloatingActionButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(12.dp),
                    containerColor = MikasaColors.SurfaceActiveGold,
                    contentColor = MikasaColors.GoldChampagne,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh feed",
                    )
                }
                FloatingActionButton(
                    onClick = { onShuffleTracks(homeState.allTracks) },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MikasaColors.GoldPrimary,
                    contentColor = MikasaColors.Obsidian,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle all",
                    )
                }
            }
        }
    }

    // Inline Album / Playlist tracks ModalBottomSheet
    val selectedAlbum = activeAlbumSheet
    if (selectedAlbum != null) {
        MikasaCollectionTracksSheet(
            album = selectedAlbum,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

/**
 * Loads and displays tracks inside any tapped Album or Playlist card in a Material 3 sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MikasaCollectionTracksSheet(
    album: AlbumCardData,
    playerState: PlayerUiState,
    starredVideoIds: Set<String>,
    onDismiss: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onToggleStar: (TrackItem) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tracks by remember(album.id) { mutableStateOf<List<TrackItem>>(emptyList()) }
    var isLoading by remember(album.id) { mutableStateOf(true) }

    LaunchedEffect(album.id) {
        isLoading = true
        tracks = try {
            withContext(Dispatchers.IO) {
                val id = album.id
                val fetched = when {
                    id.startsWith("MPRE") -> runCatching { InnerTubeEngine.albumTracks(id) }.getOrDefault(emptyList())
                    id.startsWith("VL") || id.startsWith("PL") || id.startsWith("RD") || album.isPlaylist -> {
                        runCatching { InnerTubeEngine.playlistTracks(id) }.getOrDefault(emptyList())
                    }
                    else -> runCatching { InnerTubeEngine.browseTracks(id) }.getOrDefault(emptyList())
                }
                if (fetched.isNotEmpty()) {
                    fetched
                } else {
                    InnerTubeEngine.search("${album.title} ${album.subtitle.orEmpty()}").tracks.take(15)
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emptyList()
        } finally {
            isLoading = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MikasaColors.Obsidian,
        contentColor = MikasaColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (album.isPlaylist) "PLAYLIST" else "ALBUM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MikasaColors.GoldPrimary,
                    )
                    Text(
                        text = album.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MikasaColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!album.subtitle.isNullOrBlank()) {
                        Text(
                            text = album.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MikasaColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (tracks.isNotEmpty()) {
                    Surface(
                        onClick = { onPlayTracks(tracks, 0) },
                        shape = CircleShape,
                        color = MikasaColors.GoldPrimary,
                        contentColor = MikasaColors.Obsidian,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play all")
                        }
                    }
                }
            }

            HorizontalDivider(color = MikasaColors.BorderSubtle, modifier = Modifier.padding(vertical = 8.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MikasaColors.GoldPrimary)
                }
            } else if (tracks.isEmpty()) {
                Text(
                    text = "No tracks found for this collection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MikasaColors.TextSecondary,
                    modifier = Modifier.padding(24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(360.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    itemsIndexed(tracks, key = { _, t -> t.videoId }) { index, track ->
                        MikasaSongRow(
                            track = track,
                            isActive = playerState.currentTrack?.videoId == track.videoId,
                            isPlaying = playerState.isPlaying,
                            isStarred = track.videoId in starredVideoIds,
                            onClick = { onPlayTracks(tracks, index) },
                            onMoreClick = { onSongMoreClick(track) },
                            onStarClick = { onToggleStar(track) },
                        )
                    }
                }
            }
        }
    }
}
