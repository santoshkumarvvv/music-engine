package com.metrolist.innertube.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.GenreCard
import com.metrolist.innertube.ui.components.MetrolistIcons
import com.metrolist.innertube.ui.components.MikasaAlbumCard
import com.metrolist.innertube.ui.components.MikasaAlbumGridCard
import com.metrolist.innertube.ui.components.MikasaArtistCard
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.components.SectionTitle
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertubex.pages.BrowseLink
import java.util.Calendar
import kotlin.math.roundToInt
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

private object StarSoundMotion {
    const val Short = 260
    val EaseOutQuart = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)
    val PlacementSpec = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}

private val HorizontalEdgePadding = 20.dp
private val ShelfItemSpacing = 12.dp
private val ShelfMosaicGap = 6.dp

/**
 * StarSound-inspired HomeScreen adapted to Mikasa's Pure Black + Crimson Red palette:
 * - Smooth depth entrance + PullToRefresh
 * - Gliding crimson-red underline Mood Chips Row (StarSound IrideMoodChipsRow)
 * - Hero Spotlight Carousel
 * - 4-Row Horizontal Quick Picks Carousel (StarSound SharedQuickPicksCarousel)
 * - 2x2 Artist For You Mosaic Shelf (1.35x scale, 6dp mosaic gap)
 * - Starred 2x2 Collage + Personal Mixes + Albums & Mixes Grid + Charts + Monthly Recap + Feature Cards
 * - Index-salted LazyColumn/LazyRow keys throughout (zero duplicate-key crashes)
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
    var showShuffleFab by remember { mutableStateOf(true) }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val enterProgress = rememberMikasaEnterProgress()

    val fabNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    when {
                        available.y < -2f -> showShuffleFab = false
                        available.y > 2f -> showShuffleFab = true
                    }
                }
                return Offset.Zero
            }
        }
    }

    val pullToRefreshState = rememberPullToRefreshState()

    val displayAlbums = remember(homeState.allAlbums, homeState.allTracks) {
        if (homeState.allAlbums.isNotEmpty()) {
            homeState.allAlbums
        } else {
            homeState.allTracks
                .distinctBy { it.artist.lowercase() }
                .take(6)
                .mapIndexed { idx, track ->
                    AlbumCardData(
                        id = "mix_${idx}_${track.videoId}",
                        title = "${track.artist} Mix",
                        subtitle = track.title,
                        artworkUrl = track.thumbnail,
                        isPlaylist = true,
                    )
                }
        }
    }

    val starredThumbnails = remember(homeState.allTracks, starredVideoIds) {
        val fromStarred = homeState.allTracks
            .filter { it.videoId in starredVideoIds && !it.thumbnail.isNullOrBlank() }
            .mapNotNull { it.thumbnail }
        if (fromStarred.size >= 4) fromStarred.take(4)
        else homeState.allTracks.mapNotNull { it.thumbnail }.take(4)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF190507), MikasaColors.Obsidian, MikasaColors.PureBlack)
                )
            )
            .nestedScroll(fabNestedScrollConnection),
    ) {
        val gridSize = if (maxWidth >= 600.dp) 170.dp else 150.dp
        val forYouBoxSize = gridSize * 1.35f
        val forYouCellSize = (forYouBoxSize - ShelfMosaicGap) / 2

        PullToRefreshBox(
            isRefreshing = homeState.isRefreshing,
            onRefresh = onRefresh,
            state = pullToRefreshState,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(top = 6.dp, bottom = bottomContentPadding + 88.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = enterProgress
                        val scale = 1f - ((1f - enterProgress) * 0.016f)
                        scaleX = scale
                        scaleY = scale
                        translationY = (1f - enterProgress) * 10f
                    },
            ) {
                // StarSound-style Display Greeting + Mikasa Crimson Brand Header
                item(key = "home_top_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = HorizontalEdgePadding, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MIKASA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MikasaColors.RedBright,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = defaultGreetingTitle(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MikasaColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                tint = MikasaColors.TextSecondary,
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

                // StarSound Gliding Underline Mood Chips Row (Crimson Red Indicator)
                item(key = "home_mood_chips_glide") {
                    val moodChips = homeState.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS }
                    val chipPairs: List<Pair<BrowseLink?, String>> = remember(moodChips) {
                        listOf<Pair<BrowseLink?, String>>(null to "For you") +
                            moodChips.map { it to it.title }
                    }
                    MikasaGlidingMoodChipsRow(
                        chips = chipPairs,
                        currentValue = homeState.selectedChip,
                        onValueUpdate = onSelectChip,
                        horizontalPadding = HorizontalEdgePadding,
                    )
                }

                // Loading Skeletons (Hero + Quick Picks + Mosaic)
                if (homeState.isLoading && homeState.allTracks.isEmpty()) {
                    item(key = "home_loading_hero") {
                        MikasaSkeletonSection(gridSize = gridSize, hero = true)
                    }
                    item(key = "home_loading_songs") {
                        MikasaSkeletonSection(gridSize = gridSize, songs = true)
                    }
                    item(key = "home_loading_shelf") {
                        MikasaSkeletonSection(gridSize = gridSize, mosaic = false)
                    }
                } else if (homeState.error != null && homeState.allTracks.isEmpty()) {
                    item(key = "home_error") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MikasaColors.SurfaceCard,
                            border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = HorizontalEdgePadding),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "Couldn't load feed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MikasaColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = homeState.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MikasaColors.TextSecondary,
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onRefresh,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MikasaColors.RedPrimary,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Text("Retry", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // 1. FEATURED HERO CAROUSEL (StarSound HeroCarouselSection style)
                    val heroTracks = homeState.allTracks.take(6)
                    if (heroTracks.isNotEmpty()) {
                        item(key = "home_section_featured") {
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = HorizontalEdgePadding),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    itemsIndexed(
                                        items = heroTracks,
                                        key = { idx, track -> "hero_card_${idx}_${track.videoId}" },
                                    ) { idx, track ->
                                        MikasaHeroSpotlightCard(
                                            track = track,
                                            isActive = playerState.currentTrack?.videoId == track.videoId,
                                            isPlaying = playerState.isPlaying,
                                            onClick = { onPlayTracks(homeState.allTracks, idx, 0) },
                                            onLongClick = { onSongMoreClick(track) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. QUICK PICKS 4-ROW HORIZONTAL CAROUSEL (StarSound SharedQuickPicksCarousel style)
                    if (homeState.allTracks.isNotEmpty()) {
                        item(key = "home_section_song_row_0") {
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                SectionTitle(
                                    title = "Quick picks",
                                    label = "Picked for you",
                                    shuffleLabel = "Shuffle",
                                    onShuffleClick = { onShuffleTracks(homeState.allTracks) },
                                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                MikasaQuickPicks4RowCarousel(
                                    tracks = homeState.allTracks.take(16),
                                    activeVideoId = playerState.currentTrack?.videoId,
                                    isPlaying = playerState.isPlaying,
                                    onTrackClick = { idx -> onPlayTracks(homeState.allTracks, idx, 0) },
                                    onTrackLongClick = onSongMoreClick,
                                )
                            }
                        }
                    }

                    // 3. FOR YOU ARTISTS 2x2 MOSAIC SHELF (StarSound 1.35x Mosaic Block + Artist Carousel)
                    if (homeState.allArtists.isNotEmpty()) {
                        item(key = "home_section_for_you_mosaic") {
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                SectionTitle(
                                    title = "Artists for you",
                                    label = "2x2 Showcase",
                                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = HorizontalEdgePadding),
                                    horizontalArrangement = Arrangement.spacedBy(ShelfItemSpacing),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    itemsIndexed(
                                        items = homeState.allArtists.take(10),
                                        key = { idx, artist -> "for_you_mosaic_${idx}_${artist.browseId ?: artist.name}" },
                                    ) { artistIdx, artist ->
                                        val tileTracks = remember(artist.name, homeState.allTracks) {
                                            val matched = homeState.allTracks.filter {
                                                it.artist.contains(artist.name, ignoreCase = true)
                                            }
                                            val fallback = homeState.allTracks.drop((artistIdx * 3) % homeState.allTracks.size.coerceAtLeast(1))
                                            (matched + fallback + homeState.allTracks)
                                                .distinctBy { it.videoId }
                                                .take(3)
                                        }
                                        MikasaForYouMosaicBlock(
                                            artist = artist,
                                            tracks = tileTracks,
                                            boxSize = forYouBoxSize,
                                            cellSize = forYouCellSize,
                                            onArtistClick = { onOpenArtist(artist) },
                                            onTrackClick = { track ->
                                                val idx = homeState.allTracks.indexOfFirst { it.videoId == track.videoId }.coerceAtLeast(0)
                                                onPlayTracks(homeState.allTracks, idx, 0)
                                            },
                                            onTrackLongClick = onSongMoreClick,
                                        )
                                    }
                                }
                            }
                        }

                        // Circular Artist Carousel
                        item(key = "home_section_artist_carousel") {
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                SectionTitle(
                                    title = "Artists",
                                    label = "Discover",
                                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = HorizontalEdgePadding),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    itemsIndexed(
                                        items = homeState.allArtists.take(15),
                                        key = { i, artist -> "artist_carousel_${i}_${artist.browseId ?: artist.name}" },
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

                    // 4. FRESH FINDS & OLD FAVORITES (Starred 2x2 Collage + Personal Mixes Row)
                    if (displayAlbums.isNotEmpty()) {
                        item(key = "home_personal_mixes_section") {
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                SectionTitle(
                                    title = "Fresh finds & favorites",
                                    label = "Personal Mixes",
                                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = HorizontalEdgePadding),
                                    horizontalArrangement = Arrangement.spacedBy(ShelfItemSpacing),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    item(key = "home_personal_mixes_starred") {
                                        MikasaStarredMixCard(
                                            thumbnails = starredThumbnails,
                                            size = gridSize,
                                            onClick = {
                                                val starred = homeState.allTracks.filter { it.videoId in starredVideoIds }
                                                val target = starred.ifEmpty { homeState.allTracks }
                                                if (target.isNotEmpty()) onPlayTracks(target, 0, 0)
                                            },
                                        )
                                    }
                                    itemsIndexed(
                                        items = displayAlbums.take(10),
                                        key = { idx, album -> "personal_mix_${idx}_${album.id}" },
                                    ) { _, album ->
                                        MikasaAlbumCard(
                                            album = album,
                                            cardWidth = gridSize,
                                            onClick = { activeAlbumSheet = album },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. LIVE HOME FEED SECTIONS (Trending / New Releases / Similar To)
                    val sections = homeState.homePage?.sections.orEmpty()
                    val extraSongSections = sections.filter { it.tracks.isNotEmpty() }.drop(1).take(2)
                    extraSongSections.forEachIndexed { secIdx, section ->
                        item(key = "home_feed_songs_$secIdx") {
                            val firstTrack = section.tracks.firstOrNull()
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                SectionTitle(
                                    title = section.header.ifBlank { "Trending now" },
                                    label = if (secIdx == 0) "Daily Discover" else "Similar To",
                                    thumbnailUrl = if (secIdx > 0) firstTrack?.thumbnail else null,
                                    isArtistEndpoint = false,
                                    shuffleLabel = "Shuffle",
                                    onShuffleClick = { onShuffleTracks(section.tracks) },
                                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                MikasaQuickPicks4RowCarousel(
                                    tracks = section.tracks.take(12),
                                    activeVideoId = playerState.currentTrack?.videoId,
                                    isPlaying = playerState.isPlaying,
                                    onTrackClick = { idx -> onPlayTracks(section.tracks, idx, secIdx + 1) },
                                    onTrackLongClick = onSongMoreClick,
                                )
                            }
                        }
                    }

                    // 6. 2-COLUMN ALBUM_GRID SECTION (Albums & Mixes)
                    if (displayAlbums.isNotEmpty()) {
                        item(key = "home_section_album_grid") {
                            val gridAlbums = displayAlbums.take(6)
                            val rows = gridAlbums.chunked(2)
                            MikasaFolioAnimatedSection(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = StarSoundMotion.PlacementSpec,
                                    fadeOutSpec = null,
                                ),
                            ) {
                                SectionTitle(
                                    title = "Albums & Mixes",
                                    label = "New Release Charts",
                                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = HorizontalEdgePadding),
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
                                            if (pair.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 7. MOODS & GENRES 2-ROW GENRECARD SHELF (index-salted keys)
                    item(key = "home_moods_genre_cards") {
                        val moodChips = homeState.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS }
                        val columns = moodChips.chunked(2)
                        MikasaFolioAnimatedSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = StarSoundMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                        ) {
                            SectionTitle(
                                title = "Moods & Genres",
                                label = "Explore",
                                modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = HorizontalEdgePadding),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                itemsIndexed(
                                    items = columns,
                                    key = { colIdx, _ -> "genre_col_$colIdx" },
                                ) { _, pair ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.width(152.dp),
                                    ) {
                                        pair.forEachIndexed { idx, chip ->
                                            val shape = if (idx == 0) {
                                                RoundedCornerShape(
                                                    topStart = 16.dp,
                                                    topEnd = 16.dp,
                                                    bottomStart = 8.dp,
                                                    bottomEnd = 8.dp,
                                                )
                                            } else {
                                                RoundedCornerShape(
                                                    topStart = 8.dp,
                                                    topEnd = 8.dp,
                                                    bottomStart = 16.dp,
                                                    bottomEnd = 16.dp,
                                                )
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

                    // 8. EXPLORE MIKASA FEATURE CARDS (StarSound IrideFeatureCard style)
                    item(key = "home_mikasa_features") {
                        MikasaFolioAnimatedSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = StarSoundMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                        ) {
                            SectionTitle(
                                title = "Explore Mikasa",
                                label = "Highlights",
                                modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = HorizontalEdgePadding),
                                horizontalArrangement = Arrangement.spacedBy(ShelfItemSpacing),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                item(key = "feature_shuffle_mix") {
                                    MikasaFeatureCard(
                                        title = "Instant Shuffle Mix",
                                        subtitle = "Jump straight into a seamless 3s crossfade radio mix",
                                        icon = Icons.Rounded.Shuffle,
                                        onClick = { onShuffleTracks(homeState.allTracks) },
                                        modifier = Modifier.width(292.dp),
                                    )
                                }
                                item(key = "feature_audio_settings") {
                                    MikasaFeatureCard(
                                        title = "Engine & Updates",
                                        subtitle = "Manage Mikasa audio settings, history & app updates",
                                        icon = Icons.Rounded.BarChart,
                                        onClick = onOpenSettings,
                                        modifier = Modifier.width(292.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scroll-reactive Crimson Red Shuffle FAB
        AnimatedVisibility(
            visible = showShuffleFab && homeState.allTracks.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = fabBottomInset + 14.dp),
        ) {
            FloatingActionButton(
                onClick = { onShuffleTracks(homeState.allTracks) },
                shape = RoundedCornerShape(16.dp),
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

// -----------------------------------------------------------------------------
// StarSound-Adapted Home Visual Composables
// -----------------------------------------------------------------------------

@Composable
private fun <E> MikasaGlidingMoodChipsRow(
    chips: List<Pair<E, String>>,
    currentValue: E?,
    onValueUpdate: (E) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = HorizontalEdgePadding,
) {
    val density = LocalDensity.current
    val labelBoundsPx = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val selectedIndex = chips.indexOfFirst { it.first == currentValue }
    val targetBounds = if (selectedIndex >= 0) labelBoundsPx[selectedIndex] else null
    val chipScrollState = rememberScrollState()

    val animSpec = tween<Float>(
        durationMillis = StarSoundMotion.Short,
        easing = StarSoundMotion.EaseOutQuart,
    )
    val indicatorX by animateFloatAsState(
        targetValue = targetBounds?.first ?: 0f,
        animationSpec = animSpec,
        label = "mikasaMoodIndicatorX",
    )
    val indicatorWidth by animateFloatAsState(
        targetValue = targetBounds?.second ?: 0f,
        animationSpec = animSpec,
        label = "mikasaMoodIndicatorW",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .horizontalScroll(chipScrollState),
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
                    .width(with(density) { indicatorWidth.toDp() })
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(MikasaColors.RedPrimary),
            )
        } else {
            Spacer(Modifier.height(2.5.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MikasaHeroSpotlightCard(
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, if (isActive) MikasaColors.RedBright else MikasaColors.RedSubtleBorder),
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(296.dp)
            .height(194.dp)
            .clip(RoundedCornerShape(22.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!track.thumbnail.isNullOrBlank()) {
                AsyncImage(
                    model = track.thumbnail,
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x20000000),
                                Color(0x88140406),
                                Color(0xEB000000),
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isActive) "NOW PLAYING" else "FEATURED SPOTLIGHT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MikasaColors.RedBright,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MikasaColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MikasaColors.RedSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = CircleShape,
                    color = MikasaColors.RedPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isActive && isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MikasaQuickPicks4RowCarousel(
    tracks: List<TrackItem>,
    activeVideoId: String?,
    isPlaying: Boolean,
    onTrackClick: (Int) -> Unit,
    onTrackLongClick: (TrackItem) -> Unit,
) {
    val indexedColumns = remember(tracks) {
        tracks.mapIndexed { idx, track -> idx to track }.chunked(4)
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val colWidth = (maxWidth - 48.dp).coerceIn(268.dp, 360.dp)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(
                items = indexedColumns,
                key = { colIdx, _ -> "qp_col_$colIdx" },
            ) { _, colItems ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.width(colWidth),
                ) {
                    colItems.forEach { (trackIdx, track) ->
                        val isActive = track.videoId == activeVideoId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isActive) MikasaColors.SurfaceActiveGold
                                    else MikasaColors.SurfaceCard,
                                )
                                .border(
                                    width = if (isActive) 1.dp else 0.5.dp,
                                    color = if (isActive) MikasaColors.RedPrimary else MikasaColors.BorderSubtle,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .combinedClickable(
                                    onClick = { onTrackClick(trackIdx) },
                                    onLongClick = { onTrackLongClick(track) },
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MikasaColors.SurfaceElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!track.thumbnail.isNullOrBlank()) {
                                    AsyncImage(
                                        model = track.thumbnail,
                                        contentDescription = track.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = MikasaColors.RedBright,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0x88000000)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = MikasaColors.RedBright,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isActive) MikasaColors.RedBright else MikasaColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val subtitle = buildString {
                                    append(track.artist)
                                    if (track.duration.isNotBlank() && track.duration != "--:--") {
                                        append(" • ")
                                        append(track.duration)
                                    }
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MikasaColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { onTrackLongClick(track) },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "More options",
                                    tint = MikasaColors.TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MikasaForYouMosaicBlock(
    artist: ArtistProfile,
    tracks: List<TrackItem>,
    boxSize: Dp,
    cellSize: Dp,
    onArtistClick: () -> Unit,
    onTrackClick: (TrackItem) -> Unit,
    onTrackLongClick: (TrackItem) -> Unit,
) {
    val cells: List<Any> = remember(artist, tracks) {
        (listOf<Any>(artist) + tracks.take(3)).take(4)
    }

    Column(modifier = Modifier.width(boxSize)) {
        Column(verticalArrangement = Arrangement.spacedBy(ShelfMosaicGap)) {
            cells.chunked(2).forEach { rowCells ->
                Row(horizontalArrangement = Arrangement.spacedBy(ShelfMosaicGap)) {
                    rowCells.forEach { cell ->
                        when (cell) {
                            is ArtistProfile -> {
                                Box(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .clip(CircleShape)
                                        .background(MikasaColors.SurfaceElevated)
                                        .border(1.dp, MikasaColors.RedSubtleBorder, CircleShape)
                                        .clickable(onClick = onArtistClick),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (!cell.avatarUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = cell.avatarUrl,
                                            contentDescription = cell.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MikasaColors.RedBright,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                            is TrackItem -> {
                                Box(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MikasaColors.SurfaceCard)
                                        .border(0.75.dp, MikasaColors.BorderSubtle, RoundedCornerShape(10.dp))
                                        .combinedClickable(
                                            onClick = { onTrackClick(cell) },
                                            onLongClick = { onTrackLongClick(cell) },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (!cell.thumbnail.isNullOrBlank()) {
                                        AsyncImage(
                                            model = cell.thumbnail,
                                            contentDescription = cell.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = MikasaColors.RedBright,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
            color = MikasaColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onArtistClick),
        )
    }
}

@Composable
private fun MikasaStarredMixCard(
    thumbnails: List<String>,
    size: Dp,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(size)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(MikasaColors.RedPrimary, Color(0xFF420409)),
                    ),
                )
                .border(1.dp, MikasaColors.RedSubtleBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (thumbnails.size >= 4) {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        AsyncImage(model = thumbnails[0], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                        AsyncImage(model = thumbnails[1], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                    }
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        AsyncImage(model = thumbnails[2], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                        AsyncImage(model = thumbnails[3], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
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
                        contentDescription = "Starred",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Starred",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Starred",
            style = MaterialTheme.typography.titleSmall,
            color = MikasaColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Your favorites",
            style = MaterialTheme.typography.bodySmall,
            color = MikasaColors.TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun MikasaFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MikasaColors.SurfaceActiveGold)
                    .border(1.dp, MikasaColors.RedSubtleBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MikasaColors.RedBright,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MikasaColors.TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MikasaColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MikasaColors.TextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun MikasaFolioAnimatedSection(
    modifier: Modifier = Modifier,
    ready: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (placeholder != null) {
            AnimatedContent(
                targetState = ready,
                transitionSpec = { fadeIn(tween(StarSoundMotion.Short)) togetherWith fadeOut(tween(180)) },
                label = "mikasaHomeSectionTransition",
            ) { isReady ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isReady) content() else placeholder()
                }
            }
        } else {
            content()
        }
    }
}

@Composable
private fun MikasaSkeletonSection(
    gridSize: Dp,
    hero: Boolean = false,
    songs: Boolean = false,
    mosaic: Boolean = false,
) {
    val pulse = rememberInfiniteTransition(label = "mikasaSkeleton")
    val alpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "mikasaSkeletonAlpha",
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!hero) {
            Box(
                modifier = Modifier
                    .padding(horizontal = HorizontalEdgePadding, vertical = 8.dp)
                    .width(150.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MikasaColors.SkeletonHighlight.copy(alpha = alpha)),
            )
        }
        when {
            hero -> {
                Row(
                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .width(296.dp)
                                .height(194.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(MikasaColors.SkeletonBase.copy(alpha = alpha)),
                        )
                    }
                }
            }
            songs -> {
                Column(
                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(4) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MikasaColors.SkeletonBase.copy(alpha = alpha)),
                        )
                    }
                }
            }
            else -> {
                val count = if (mosaic) 2 else 3
                Row(
                    modifier = Modifier.padding(horizontal = HorizontalEdgePadding),
                    horizontalArrangement = Arrangement.spacedBy(ShelfItemSpacing),
                ) {
                    repeat(count) {
                        Box(
                            modifier = Modifier
                                .size(gridSize)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MikasaColors.SkeletonBase.copy(alpha = alpha)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberMikasaEnterProgress(): Float {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { target = 1f }
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(
            durationMillis = StarSoundMotion.Short,
            easing = StarSoundMotion.EaseOutQuart,
        ),
        label = "mikasaHomeEnter",
    )
    return progress
}

private fun defaultGreetingTitle(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Late night"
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
                    id.startsWith("mix_") -> emptyList()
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
                        color = MikasaColors.RedBright,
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

            HorizontalDivider(color = MikasaColors.BorderSubtle, modifier = Modifier.padding(vertical = 8.dp))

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
                    style = MaterialTheme.typography.bodyMedium,
                    color = MikasaColors.TextSecondary,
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
