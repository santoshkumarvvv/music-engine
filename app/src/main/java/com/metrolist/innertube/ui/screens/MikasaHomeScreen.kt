package com.metrolist.innertube.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioShelfHeader
import com.metrolist.innertube.ui.components.MetrolistIcons
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary
import com.metrolist.innertubex.pages.BrowseLink
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val DEFAULT_MIKASA_MOOD_CHIPS: List<BrowseLink> = listOf(
    BrowseLink(id = "mood_chill", title = "Chill"),
    BrowseLink(id = "mood_focus", title = "Focus"),
    BrowseLink(id = "mood_workout", title = "Workout"),
    BrowseLink(id = "mood_party", title = "Party"),
    BrowseLink(id = "mood_romantic", title = "Romantic"),
    BrowseLink(id = "mood_sad", title = "Sad"),
    BrowseLink(id = "mood_sleep", title = "Sleep"),
    BrowseLink(id = "mood_pop", title = "Pop"),
    BrowseLink(id = "mood_hiphop", title = "Hip-Hop"),
    BrowseLink(id = "mood_bollywood", title = "Bollywood"),
    BrowseLink(id = "mood_lofi", title = "Lo-Fi"),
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
    val moodMixes: List<AlbumCardData> = emptyList(),
)

/**
 * StarSound Folio HomeScreen adapted to Mikasa (Pure Black + Crimson Red, FolioShape 6-8dp,
 * 20dp horizontal padding) backed by Mikasa's untouched InnerTubeEngine & MusicPlayerController.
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
    val lazyListState = rememberLazyListState()
    var showShuffleFab by remember { mutableStateOf(true) }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val fabNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y < -12f) showShuffleFab = false
                    else if (available.y > 12f) showShuffleFab = true
                }
                return Offset.Zero
            }
        }
    }

    val quickPicks = remember(homeState.allTracks) {
        homeState.allTracks.distinctBy { it.videoId }.take(16)
    }
    val starredFromFeed = remember(homeState.allTracks, starredVideoIds) {
        homeState.allTracks.filter { it.videoId in starredVideoIds }
    }
    val heroItems = remember(homeState.allAlbums, homeState.allTracks) {
        homeState.allAlbums.take(6)
    }
    val moodChipPairs = remember(homeState.chips) {
        homeState.chips.map { it to it.title }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .nestedScroll(fabNestedScrollConnection),
    ) {
        PullToRefreshBox(
            isRefreshing = homeState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomContentPadding + 28.dp),
            ) {
                // Editorial Folio Top Header
                item(key = "mikasa_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = IrideFolio.HorizontalPadding,
                                end = 12.dp,
                                top = 14.dp,
                                bottom = 6.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MIKASA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    letterSpacing = 1.6.sp,
                                ),
                                color = MikasaColors.RedBright,
                            )
                            Text(
                                text = "Home",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.textPrimary,
                            )
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                tint = MaterialTheme.colorScheme.textSecondary,
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.textPrimary,
                            )
                        }
                    }
                }

                // 1. Gliding Crimson Red Mood Chips
                if (moodChipPairs.isNotEmpty()) {
                    item(key = "mikasa_mood_chips") {
                        MikasaMoodChipsRow(
                            chips = moodChipPairs,
                            currentValue = homeState.selectedChip,
                            onValueUpdate = { chip ->
                                val next = if (homeState.selectedChip?.id == chip.id) null else chip
                                onSelectChip(next)
                            },
                            horizontalPadding = IrideFolio.HorizontalPadding,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }

                // Loading / Error state
                if (homeState.isLoading && homeState.allTracks.isEmpty()) {
                    item(key = "mikasa_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 72.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = MikasaColors.RedPrimary)
                        }
                    }
                } else if (homeState.error != null && homeState.allTracks.isEmpty()) {
                    item(key = "mikasa_error") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = homeState.error,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                ),
                                color = MaterialTheme.colorScheme.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                onClick = onRefresh,
                                shape = FolioShape(8.dp),
                                color = MikasaColors.RedPrimary,
                                contentColor = Color.White,
                            ) {
                                Text(
                                    text = "Retry",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                    ),
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }

                // 2. Hero Carousel (StarSound Folio Cards)
                if (heroItems.isNotEmpty()) {
                    item(key = "mikasa_hero_carousel") {
                        IrideFolioShelfHeader(
                            title = "Featured Editions",
                            showNavigationArrow = false,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                        ) {
                            items(heroItems, key = { "hero_${it.id}" }) { album ->
                                MikasaHeroCard(
                                    album = album,
                                    onClick = { activeAlbumSheet = album },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }

                // 3. Quick Picks (4-song columns horizontal shelf)
                if (quickPicks.isNotEmpty()) {
                    item(key = "mikasa_quick_picks") {
                        IrideFolioShelfHeader(
                            title = "Quick picks",
                            onPlayAllClick = { onPlayTracks(quickPicks, 0, 0) },
                        )
                        val pages = remember(quickPicks) { quickPicks.chunked(4) }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            itemsIndexed(pages, key = { idx, _ -> "qp_col_$idx" }) { pageIdx, group ->
                                Column(
                                    modifier = Modifier.width(304.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    group.forEachIndexed { rowIdx, track ->
                                        val globalIdx = pageIdx * 4 + rowIdx
                                        MikasaSongRow(
                                            track = track,
                                            isActive = playerState.currentTrack?.videoId == track.videoId,
                                            isPlaying = playerState.isPlaying,
                                            isStarred = track.videoId in starredVideoIds,
                                            onClick = { onPlayTracks(quickPicks, globalIdx, 0) },
                                            onMoreClick = { onSongMoreClick(track) },
                                            onStarClick = { onToggleStar(track) },
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }

                // 4. Starred Tracks 2x2 Collage Card
                if (starredFromFeed.isNotEmpty()) {
                    item(key = "mikasa_starred_collage") {
                        IrideFolioShelfHeader(
                            title = "Starred Rotation",
                            showNavigationArrow = false,
                        )
                        MikasaStarredCollageCard(
                            tracks = starredFromFeed,
                            onPlay = { onPlayTracks(starredFromFeed, 0, -1) },
                            onShuffle = { onShuffleTracks(starredFromFeed) },
                            modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding),
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }

                // 5. Mood Mixes Shelf
                if (homeState.moodMixes.isNotEmpty()) {
                    item(key = "mikasa_mood_mixes") {
                        IrideFolioShelfHeader(
                            title = "Mixes for your mood",
                            showNavigationArrow = false,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                        ) {
                            items(homeState.moodMixes, key = { "mood_${it.id}" }) { mix ->
                                MikasaFolioAlbumCard(
                                    album = mix,
                                    onClick = { activeAlbumSheet = mix },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }

                // 6. Artists Circle Carousel
                if (homeState.allArtists.isNotEmpty()) {
                    item(key = "mikasa_artists") {
                        IrideFolioShelfHeader(
                            title = "Artists in your orbit",
                            showNavigationArrow = false,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(
                                items = homeState.allArtists.take(16),
                                key = { "artist_${it.browseId ?: it.name}" },
                            ) { artist ->
                                Column(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clickable { onOpenArtist(artist) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    AsyncImage(
                                        model = artist.avatarUrl,
                                        contentDescription = artist.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(CircleShape)
                                            .background(MikasaColors.SurfaceCard)
                                            .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = artist.name,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = folioTypewriterFontFamily(),
                                        ),
                                        color = MaterialTheme.colorScheme.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }

                // 7. Dynamic InnerTube Home Sections
                val feedSections = homeState.homePage?.sections.orEmpty()
                itemsIndexed(
                    items = feedSections,
                    key = { idx, sec -> "feed_sec_${idx}_${sec.header}" },
                ) { secIdx, section ->
                    if (section.albums.isNotEmpty()) {
                        IrideFolioShelfHeader(
                            title = section.header,
                            showNavigationArrow = false,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                        ) {
                            items(section.albums, key = { "sec_${secIdx}_alb_${it.id}" }) { album ->
                                MikasaFolioAlbumCard(
                                    album = album,
                                    onClick = { activeAlbumSheet = album },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    } else if (section.tracks.isNotEmpty() && secIdx > 0) {
                        IrideFolioShelfHeader(
                            title = section.header,
                            onPlayAllClick = { onPlayTracks(section.tracks, 0, secIdx) },
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            section.tracks.take(6).forEachIndexed { tIdx, track ->
                                MikasaSongRow(
                                    track = track,
                                    isActive = playerState.currentTrack?.videoId == track.videoId,
                                    isPlaying = playerState.isPlaying,
                                    isStarred = track.videoId in starredVideoIds,
                                    onClick = { onPlayTracks(section.tracks, tIdx, secIdx) },
                                    onMoreClick = { onSongMoreClick(track) },
                                    onStarClick = { onToggleStar(track) },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }
            }
        }

        // Floating Crimson Red Shuffle FAB
        AnimatedVisibility(
            visible = showShuffleFab && homeState.allTracks.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = fabBottomInset + 14.dp),
        ) {
            FloatingActionButton(
                onClick = { onShuffleTracks(homeState.allTracks) },
                shape = FolioShape(14.dp),
                containerColor = MikasaColors.RedPrimary,
                contentColor = Color.White,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle all",
                )
            }
        }
    }

    activeAlbumSheet?.let { album ->
        MikasaCollectionTracksSheet(
            album = album,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, -1) },
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

@Composable
private fun MikasaHeroCard(
    album: AlbumCardData,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = FolioShape(8.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = Modifier
            .width(248.dp)
            .height(144.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = album.artworkUrl,
                contentDescription = album.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.86f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
            ) {
                Text(
                    text = if (album.isPlaylist) "PLAYLIST" else "ALBUM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        letterSpacing = 1.sp,
                    ),
                    color = MikasaColors.RedBright,
                )
                Text(
                    text = album.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!album.subtitle.isNullOrBlank()) {
                    Text(
                        text = album.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                        ),
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun MikasaFolioAlbumCard(
    album: AlbumCardData,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = album.artworkUrl,
            contentDescription = album.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(FolioShape(8.dp))
                .background(MikasaColors.SurfaceCard)
                .border(0.6.dp, MaterialTheme.colorScheme.strokeItemSoft, FolioShape(8.dp)),
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = folioTypewriterFontFamily(),
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!album.subtitle.isNullOrBlank()) {
            Text(
                text = album.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MikasaStarredCollageCard(
    tracks: List<TrackItem>,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbs = remember(tracks) { tracks.mapNotNull { it.thumbnail }.take(4) }
    Surface(
        onClick = onPlay,
        shape = FolioShape(8.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MikasaColors.RedSubtleBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .size(72.dp)
                    .clip(FolioShape(6.dp))
                    .background(MikasaColors.Obsidian),
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    AsyncImage(
                        model = thumbs.getOrNull(0),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                    AsyncImage(
                        model = thumbs.getOrNull(1) ?: thumbs.getOrNull(0),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
                Row(modifier = Modifier.weight(1f)) {
                    AsyncImage(
                        model = thumbs.getOrNull(2) ?: thumbs.getOrNull(0),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                    AsyncImage(
                        model = thumbs.getOrNull(3) ?: thumbs.getOrNull(1) ?: thumbs.getOrNull(0),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "STARRED TRACKS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        letterSpacing = 1.sp,
                    ),
                    color = MikasaColors.RedBright,
                )
                Text(
                    text = "${tracks.size} saved favorites",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.textPrimary,
                )
            }
            IconButton(onClick = onShuffle) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle starred",
                    tint = MikasaColors.RedBright,
                )
            }
        }
    }
}

/**
 * StarSound-style horizontally scrollable monospace text-only mood selector with a
 * gliding Crimson Red underline indicator (distinct name avoids colliding with HomeScreen.kt).
 */
@Composable
fun <E> MikasaMoodChipsRow(
    chips: List<Pair<E, String>>,
    currentValue: E?,
    onValueUpdate: (E) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = IrideFolio.HorizontalPadding,
) {
    val density = LocalDensity.current
    val labelBoundsPx = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val selectedIndex = chips.indexOfFirst { it.first == currentValue }
    val targetBounds = if (selectedIndex >= 0) labelBoundsPx[selectedIndex] else null
    val chipScrollState = rememberScrollState()

    val indicatorX by animateDpAsState(
        targetValue = with(density) { (targetBounds?.first ?: 0f).toDp() },
        animationSpec = tween(durationMillis = 220),
        label = "mikasa_mood_indicator_x",
    )
    val indicatorWidth by animateDpAsState(
        targetValue = with(density) { (targetBounds?.second ?: 0f).toDp() },
        animationSpec = tween(durationMillis = 220),
        label = "mikasa_mood_indicator_w",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(chipScrollState)
            .padding(horizontal = horizontalPadding),
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                chips.forEachIndexed { index, (value, label) ->
                    val isSelected = value == currentValue
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) MikasaColors.RedBright else MaterialTheme.colorScheme.textTertiary,
                        modifier = Modifier
                            .onGloballyPositioned { coords ->
                                labelBoundsPx[index] = coords.positionInParent().x to coords.size.width.toFloat()
                            }
                            .clickable { onValueUpdate(value) }
                            .padding(vertical = 8.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .height(2.dp)
                    .fillMaxWidth(),
            ) {
                if (selectedIndex >= 0 && indicatorWidth > 0.dp) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(with(density) { indicatorX.toPx() }.roundToInt(), 0) }
                            .width(indicatorWidth)
                            .height(2.dp)
                            .background(MikasaColors.RedPrimary),
                    )
                }
            }
        }
    }
}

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
                val primary = if (album.isPlaylist) {
                    InnerTubeEngine.playlistTracks(album.id)
                } else {
                    InnerTubeEngine.albumTracks(album.id)
                }
                primary.ifEmpty { InnerTubeEngine.browseTracks(album.id) }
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
        contentColor = MaterialTheme.colorScheme.textPrimary,
        shape = FolioShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (album.isPlaylist) "PLAYLIST" else "ALBUM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            letterSpacing = 1.sp,
                        ),
                        color = MikasaColors.RedBright,
                    )
                    Text(
                        text = album.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!album.subtitle.isNullOrBlank()) {
                        Text(
                            text = album.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                            ),
                            color = MaterialTheme.colorScheme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (tracks.isNotEmpty()) {
                    Surface(
                        onClick = { onPlayTracks(tracks, 0) },
                        shape = CircleShape,
                        color = MikasaColors.RedPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(MetrolistIcons.Play, contentDescription = "Play all")
                        }
                    }
                }
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.strokeItemSoft,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MikasaColors.RedPrimary)
                }
            } else if (tracks.isEmpty()) {
                Text(
                    text = "No tracks found for this collection.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                    ),
                    color = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.padding(24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    itemsIndexed(
                        items = tracks,
                        key = { index, t -> "sheet_track_${index}_${t.videoId}" },
                    ) { index, track ->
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
