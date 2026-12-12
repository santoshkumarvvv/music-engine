package com.metrolist.innertube.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import coil.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.MetrolistIcons
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.IrideFolio
import com.metrolist.innertube.ui.theme.IrideMotion
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary
import com.metrolist.innertubex.pages.BrowseLink
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val DEFAULT_MIKASA_MOOD_CHIPS: List<BrowseLink> = listOf(
    BrowseLink(id = "mood_sad", title = "Sad"),
    BrowseLink(id = "mood_sleep", title = "Sleep"),
    BrowseLink(id = "mood_romantic", title = "Romantic"),
    BrowseLink(id = "mood_focus", title = "Focus"),
    BrowseLink(id = "mood_workout", title = "Workout"),
    BrowseLink(id = "mood_party", title = "Party"),
    BrowseLink(id = "mood_chill", title = "Chill"),
    BrowseLink(id = "mood_pop", title = "Pop"),
    BrowseLink(id = "mood_hiphop", title = "Hip-Hop"),
    BrowseLink(id = "mood_indie", title = "Indie"),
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
)

/**
 * StarSound-faithful HomeScreen adapted to Mikasa's Pure Black (#000000) + Crimson Red (#E50914)
 * theme and InnerTubeEngine / PlayerUiState backend.
 *
 * Preserves original StarSound component architecture & names:
 * - IridePageLayout
 * - IrideFolioSection
 * - HeroCarouselSection
 * - SharedHomeSectionTitle / IrideFolioShelfHeader / HomeSimilarityTitle
 * - SharedQuickPicksCarousel (4-row HorizontalPager + dot indicator)
 * - IrideMoodChipsRow (monospace text-only tabs + single gliding crimson underline)
 * - forYouBlock / forYouMiniTile (2x2 artist+releases mosaic)
 * - IrideFolioMediaShelf
 * - IrideFeatureCard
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
    var showShuffleFab by remember { mutableStateOf(false) }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val screenProgress = rememberEnterProgress()

    val fabNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    when {
                        available.y < -12f -> showShuffleFab = false
                        available.y > 12f -> showShuffleFab = true
                    }
                }
                return Offset.Zero
            }
        }
    }

    val pullToRefreshState = rememberPullToRefreshState()

    val heroArtists = remember(homeState.allArtists, homeState.allTracks) {
        if (homeState.allArtists.isNotEmpty()) {
            homeState.allArtists.take(8)
        } else {
            homeState.allTracks
                .distinctBy { it.artist.lowercase() }
                .take(6)
                .map { track ->
                    ArtistProfile(
                        name = track.artist.substringBefore("•").trim().ifBlank { track.artist },
                        avatarUrl = track.thumbnail,
                        browseId = track.artistBrowseId,
                    )
                }
        }
    }

    val pickedSongs = remember(homeState.allTracks) {
        homeState.allTracks.distinctBy { it.videoId }.take(20)
    }

    val moodMixItems = remember(homeState.allAlbums, homeState.allTracks, homeState.selectedChip) {
        val chipLabel = homeState.selectedChip?.title
        if (homeState.allAlbums.isNotEmpty()) {
            homeState.allAlbums.take(10)
        } else {
            homeState.allTracks
                .distinctBy { it.artist.lowercase() }
                .take(8)
                .mapIndexed { idx, track ->
                    val prefix = if (!chipLabel.isNullOrBlank()) "$chipLabel Mix" else "${track.artist.substringBefore("•").trim()} Mix"
                    AlbumCardData(
                        id = "mix_${idx}_${track.videoId}",
                        title = if (idx == 0 && !chipLabel.isNullOrBlank()) "$chipLabel Mix" else prefix,
                        subtitle = track.artist,
                        artworkUrl = track.thumbnail,
                        isPlaylist = true,
                    )
                }
        }
    }

    val starredThumbnails = remember(homeState.allTracks, starredVideoIds) {
        val starred = homeState.allTracks
            .filter { it.videoId in starredVideoIds && !it.thumbnail.isNullOrBlank() }
            .mapNotNull { it.thumbnail }
        if (starred.size >= 4) starred.take(4)
        else (starred + homeState.allTracks.mapNotNull { it.thumbnail }).distinct().take(4)
    }

    val moodChips = remember(homeState.chips) {
        homeState.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS }
    }

    val moodChipPairs = remember(moodChips) {
        moodChips.map { it to it.title }
    }

    val feedSections = remember(homeState.homePage) {
        homeState.homePage?.sections.orEmpty().filter { sec ->
            sec.tracks.isNotEmpty() || sec.albums.isNotEmpty() || sec.artists.isNotEmpty()
        }
    }

    val dailyDiscoverTracks = remember(homeState.allTracks, pickedSongs) {
        val pickedIds = pickedSongs.take(8).map { it.videoId }.toSet()
        val remaining = homeState.allTracks.filterNot { it.videoId in pickedIds }
        (if (remaining.size >= 4) remaining else homeState.allTracks.reversed())
            .distinctBy { it.videoId }
            .take(16)
    }

    val communityPlaylists = remember(homeState.allAlbums, homeState.allTracks) {
        val playlists = homeState.allAlbums.filter { it.isPlaylist }
        if (playlists.size >= 4) {
            playlists.distinctBy { it.id }.take(10)
        } else {
            val generated = homeState.allTracks
                .distinctBy { it.artist.lowercase() }
                .drop(2)
                .take(8)
                .mapIndexed { idx, track ->
                    val artistName = track.artist.substringBefore("•").trim().ifBlank { track.artist }
                    AlbumCardData(
                        id = "community_pl_${idx}_${track.videoId}",
                        title = "$artistName Essentials",
                        subtitle = "Community playlist",
                        artworkUrl = track.thumbnail,
                        isPlaylist = true,
                    )
                }
            (playlists + generated).distinctBy { it.id }.take(10)
        }
    }

    val similarArtistShelves = remember(heroArtists, homeState.allTracks, homeState.allAlbums, feedSections) {
        val hasFeedSimilar = feedSections.any {
            val h = it.header.lowercase()
            h.contains("similar to") || h.contains("simile a")
        }
        if (hasFeedSimilar || heroArtists.isEmpty()) {
            emptyList()
        } else {
            heroArtists.take(2).mapIndexed { idx, artist ->
                val slice = homeState.allTracks
                    .filterNot { it.artist.equals(artist.name, ignoreCase = true) }
                    .let { list ->
                        if (list.isEmpty()) homeState.allTracks else list
                    }
                    .drop(idx * 4)
                    .take(12)
                artist to HomeSectionData(
                    header = "Similar to ${artist.name}",
                    items = emptyList(),
                    tracks = slice,
                    artists = heroArtists.filterNot { it.name.equals(artist.name, ignoreCase = true) }.take(6),
                    albums = homeState.allAlbums.drop(idx * 3).take(6),
                )
            }
        }
    }

    val chartCards = remember(homeState.allTracks, homeState.allAlbums) {
        val tracks = homeState.allTracks
        if (tracks.isEmpty()) emptyList()
        else listOf(
            Triple("Top 100 · Global", "${tracks.size} tracks", tracks.take(12)),
            Triple("New Releases", "Fresh drops", tracks.drop(4).ifEmpty { tracks }.take(12)),
            Triple("Trending Now", "In rotation", tracks.reversed().take(12)),
            Triple("Mikasa Daily", "Curated chart", tracks.shuffled(kotlin.random.Random(32)).take(12)),
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .nestedScroll(fabNestedScrollConnection),
    ) {
        val currentGridHeight = if (maxWidth >= 600.dp) 172.dp else 152.dp
        val forYouBoxScale = 1.35f
        val forYouCellGap = IrideFolio.ShelfMosaicGap
        val forYouBoxSize = currentGridHeight * forYouBoxScale
        val forYouCellSize = (forYouBoxSize - forYouCellGap) / 2

        PullToRefreshBox(
            isRefreshing = homeState.isRefreshing,
            onRefresh = onRefresh,
            state = pullToRefreshState,
            modifier = Modifier.fillMaxSize(),
        ) {
            IridePageLayout(
                title = "Home",
                state = lazyListState,
                bottomPadding = bottomContentPadding + 28.dp,
                screenProgress = screenProgress,
            ) {
                // Loading Skeleton State
                if (homeState.isLoading && homeState.allTracks.isEmpty() && homeState.homePage == null) {
                    item(key = "home_skeleton_hero") {
                        IrideFolioSectionSkeleton(
                            thumbnailSize = currentGridHeight,
                            hero = true,
                        )
                    }
                    item(key = "home_skeleton_picks") {
                        IrideFolioSectionSkeleton(
                            thumbnailSize = currentGridHeight,
                            songs = true,
                        )
                    }
                    item(key = "home_skeleton_mood") {
                        IrideFolioSectionSkeleton(
                            thumbnailSize = currentGridHeight,
                            controls = true,
                        )
                    }
                    return@IridePageLayout
                }

                // Error Empty State
                if (homeState.error != null && homeState.allTracks.isEmpty() && homeState.homePage == null) {
                    item(key = "home_feed_unavailable") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 56.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MikasaColors.RedPrimary,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = homeState.error,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                ),
                                color = MaterialTheme.colorScheme.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = onRefresh,
                                shape = FolioShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MikasaColors.RedPrimary,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Retry",
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    return@IridePageLayout
                }

                // 1. HeroCarouselSection — "Artists for you" (exact StarSound home.webp top shelf)
                if (heroArtists.isNotEmpty()) {
                    item(key = "hero_carousel") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "hero_carousel",
                            ready = true,
                        ) {
                            HeroCarouselSection(
                                items = heroArtists,
                                onArtistClick = onOpenArtist,
                            )
                        }
                    }
                }

                // 2. SharedQuickPicksCarousel — "Picked for you" (4-row HorizontalPager + dot indicator)
                if (pickedSongs.isNotEmpty()) {
                    item(key = "picked_for_you_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "picked_for_you_section",
                            ready = true,
                        ) {
                            SharedHomeSectionTitle(title = "Picked for you")
                            SharedQuickPicksCarousel(
                                items = pickedSongs,
                                playerState = playerState,
                                onTrackClick = { idx -> onPlayTracks(pickedSongs, idx, 0) },
                                onMoreClick = onSongMoreClick,
                            )
                        }
                    }
                }

                // 3. IrideMoodChipsRow + Mixes Shelf — "Mixes for your mood"
                item(key = "your_mood_section") {
                    IrideFolioSection(
                        modifier = Modifier.animateItem(
                            fadeInSpec = null,
                            placementSpec = IrideMotion.PlacementSpec,
                            fadeOutSpec = null,
                        ),
                        sectionKey = "your_mood_section",
                        ready = true,
                    ) {
                        IrideFolioShelfHeader(
                            title = "Mixes for your mood",
                            showNavigationArrow = false,
                        )

                        IrideMoodChipsRow(
                            chips = moodChipPairs,
                            currentValue = homeState.selectedChip,
                            onValueUpdate = { chip ->
                                if (chip == homeState.selectedChip) {
                                    onSelectChip(null)
                                } else {
                                    onSelectChip(chip)
                                }
                            },
                            horizontalPadding = IrideFolio.HorizontalPadding,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val moodMixesState = rememberLazyListState()
                        LazyRow(
                            state = moodMixesState,
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            itemsIndexed(
                                items = moodMixItems,
                                key = { index, mix -> "mood_mix_${index}_${mix.id}" },
                            ) { _, mix ->
                                StarSoundMoodMixCard(
                                    album = mix,
                                    size = currentGridHeight,
                                    onClick = { activeAlbumSheet = mix },
                                )
                            }
                        }
                    }
                }

                // 4. For You 2x2 Mosaic Shelf — forYouBlock + forYouMiniTile
                if (heroArtists.isNotEmpty() && homeState.allTracks.size >= 4) {
                    item(key = "for_you_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "for_you_section",
                            ready = true,
                        ) {
                            IrideFolioShelfHeader(
                                title = "For you",
                                showNavigationArrow = false,
                            )

                            val forYouState = rememberLazyListState()
                            LazyRow(
                                state = forYouState,
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = heroArtists.take(6),
                                    key = { index, artist -> "for_you_${index}_${artist.name}" },
                                ) { artistIdx, artist ->
                                    val matchingTracks = remember(artist.name, homeState.allTracks, artistIdx) {
                                        val direct = homeState.allTracks.filter {
                                            it.artist.contains(artist.name, ignoreCase = true)
                                        }
                                        val rotated = if (homeState.allTracks.isNotEmpty()) {
                                            val start = (artistIdx * 3) % homeState.allTracks.size
                                            (homeState.allTracks.drop(start) + homeState.allTracks.take(start))
                                        } else {
                                            emptyList()
                                        }
                                        (direct + rotated).distinctBy { it.videoId }.take(3)
                                    }

                                    forYouBlock(
                                        artist = artist,
                                        tracks = matchingTracks,
                                        recommendedAlbum = homeState.allAlbums.getOrNull(artistIdx),
                                        boxSize = forYouBoxSize,
                                        cellSize = forYouCellSize,
                                        cellGap = forYouCellGap,
                                        onArtistClick = { onOpenArtist(artist) },
                                        onTrackClick = { track ->
                                            val idx = homeState.allTracks.indexOfFirst { it.videoId == track.videoId }
                                            if (idx >= 0) onPlayTracks(homeState.allTracks, idx, 0)
                                            else onPlayTracks(listOf(track), 0, 0)
                                        },
                                        onTrackLongClick = onSongMoreClick,
                                        onAlbumClick = { album -> activeAlbumSheet = album },
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. "Fresh finds & old favorites" — Starred 2x2 Collage + Personal Mixes
                item(key = "home_personal_mixes_section") {
                    IrideFolioSection(
                        modifier = Modifier.animateItem(
                            fadeInSpec = null,
                            placementSpec = IrideMotion.PlacementSpec,
                            fadeOutSpec = null,
                        ),
                        sectionKey = "home_personal_mixes_section",
                        ready = true,
                    ) {
                        IrideFolioShelfHeader(
                            title = "Fresh finds & old favorites",
                            showNavigationArrow = false,
                        )

                        val personalMixesState = rememberLazyListState()
                        LazyRow(
                            state = personalMixesState,
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            item(key = "home_personal_mixes_starred") {
                                StarredCollageCard(
                                    thumbnails = starredThumbnails,
                                    starredCount = starredVideoIds.size,
                                    size = currentGridHeight,
                                    onClick = {
                                        val starredList = homeState.allTracks.filter { it.videoId in starredVideoIds }
                                        if (starredList.isNotEmpty()) {
                                            onPlayTracks(starredList, 0, 0)
                                        } else if (homeState.allTracks.isNotEmpty()) {
                                            onShuffleTracks(homeState.allTracks)
                                        }
                                    },
                                )
                            }
                            itemsIndexed(
                                items = moodMixItems.take(8),
                                key = { index, mix -> "home_personal_mix_${index}_${mix.id}" },
                            ) { _, mix ->
                                StarSoundAlbumTile(
                                    album = mix,
                                    size = currentGridHeight,
                                    onClick = { activeAlbumSheet = mix },
                                )
                            }
                        }
                    }
                }

                // 6. Dynamic YouTube Music Feed Sections via HomeSimilarityTitle + IrideFolioMediaShelf
                feedSections.forEachIndexed { secIdx, section ->
                    val headerLower = section.header.lowercase()
                    val isSimilar = headerLower.contains("similar to") || headerLower.contains("simile a")
                    val similarityTarget = if (isSimilar) {
                        section.header
                            .substringAfter(':', section.header)
                            .replace(Regex("^(?i)(similar to|simile a)\\s*"), "")
                            .trim()
                            .ifBlank { section.header }
                    } else {
                        section.header
                    }
                    val similarityThumb = section.artists.firstOrNull()?.avatarUrl
                        ?: section.albums.firstOrNull()?.artworkUrl
                        ?: section.tracks.firstOrNull()?.thumbnail

                    item(key = "home_section_${secIdx}_${section.header}") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "home_section_$secIdx",
                            ready = true,
                        ) {
                            if (isSimilar) {
                                HomeSimilarityTitle(
                                    name = similarityTarget,
                                    thumbnailUrl = similarityThumb,
                                    isArtist = section.artists.isNotEmpty() || section.albums.isEmpty(),
                                    onClick = section.artists.firstOrNull()?.let { firstArtist ->
                                        { onOpenArtist(firstArtist) }
                                    },
                                )
                            } else {
                                IrideFolioShelfHeader(
                                    title = section.header,
                                    showNavigationArrow = false,
                                )
                            }

                            IrideFolioMediaShelf(
                                section = section,
                                sectionIndex = secIdx + 1,
                                tileSize = currentGridHeight,
                                playerState = playerState,
                                onPlayTracks = onPlayTracks,
                                onSongMoreClick = onSongMoreClick,
                                onOpenArtist = onOpenArtist,
                                onOpenAlbum = { activeAlbumSheet = it },
                            )
                        }
                    }
                }

                // 7. Your Daily Discover — daily_discover_section (StarSound SharedQuickPicksCarousel)
                if (dailyDiscoverTracks.isNotEmpty()) {
                    item(key = "daily_discover_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "daily_discover_section",
                            ready = true,
                        ) {
                            IrideFolioShelfHeader(
                                title = "Your daily discover",
                                showNavigationArrow = false,
                            )
                            SharedQuickPicksCarousel(
                                items = dailyDiscoverTracks,
                                playerState = playerState,
                                onTrackClick = { idx -> onPlayTracks(dailyDiscoverTracks, idx, 2) },
                                onMoreClick = onSongMoreClick,
                            )
                        }
                    }
                }

                // 8. From the Community — community_playlists_section
                if (communityPlaylists.isNotEmpty()) {
                    item(key = "community_playlists_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "community_playlists_section",
                            ready = true,
                        ) {
                            IrideFolioShelfHeader(
                                title = "From the community",
                                showNavigationArrow = false,
                            )
                            val communityState = rememberLazyListState()
                            LazyRow(
                                state = communityState,
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = communityPlaylists,
                                    key = { index, pl -> "community_playlist_${index}_${pl.id}" },
                                ) { _, playlist ->
                                    StarSoundAlbumTile(
                                        album = playlist,
                                        size = currentGridHeight,
                                        onClick = { activeAlbumSheet = playlist },
                                    )
                                }
                            }
                        }
                    }
                }

                // 9. Similar To Artist Recommendations — similar_to_* with 48dp HomeSimilarityTitle
                similarArtistShelves.forEachIndexed { simIdx, (artist, sectionData) ->
                    item(key = "similar_to_${simIdx}_${artist.name}") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "similar_to_${simIdx}_${artist.name}",
                            ready = true,
                        ) {
                            HomeSimilarityTitle(
                                name = artist.name,
                                thumbnailUrl = artist.avatarUrl,
                                isArtist = true,
                                onClick = { onOpenArtist(artist) },
                            )
                            IrideFolioMediaShelf(
                                section = sectionData,
                                sectionIndex = feedSections.size + simIdx + 3,
                                tileSize = currentGridHeight,
                                playerState = playerState,
                                onPlayTracks = onPlayTracks,
                                onSongMoreClick = onSongMoreClick,
                                onOpenArtist = onOpenArtist,
                                onOpenAlbum = { activeAlbumSheet = it },
                            )
                        }
                    }
                }

                // 10. New Release Charts — home_charts (NewReleaseChartsShelf)
                if (chartCards.isNotEmpty()) {
                    item(key = "home_charts") {
                        NewReleaseChartsShelf(
                            charts = chartCards,
                            onChartClick = { chartTracks ->
                                if (chartTracks.isNotEmpty()) onPlayTracks(chartTracks, 0, 0)
                            },
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                        )
                    }
                }

                // 11. Monthly Reverie Archive — reverie_section (ReverieHomeCard)
                if (homeState.allTracks.isNotEmpty()) {
                    item(key = "reverie_section") {
                        IrideFolioSection(
                            sectionKey = "reverie_section",
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                        ) {
                            SharedHomeSectionTitle(title = "Reverie")
                            val archiveState = rememberLazyListState()
                            LazyRow(
                                state = archiveState,
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                item(key = "reverie_current_month") {
                                    ReverieHomeCard(
                                        starredCount = starredVideoIds.size,
                                        trackCount = homeState.allTracks.size,
                                        onClick = {
                                            val pool = homeState.allTracks
                                                .filter { it.videoId in starredVideoIds }
                                                .ifEmpty { homeState.allTracks }
                                            onShuffleTracks(pool)
                                        },
                                        modifier = Modifier.width(300.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // 12. "Only on Mikasa" — StarSound IrideFeatureCard shelf
                item(key = "iride_features_section") {
                    IrideFolioSection(
                        modifier = Modifier.animateItem(
                            fadeInSpec = null,
                            placementSpec = IrideMotion.PlacementSpec,
                            fadeOutSpec = null,
                        ),
                        sectionKey = "iride_features_section",
                        ready = true,
                    ) {
                        SharedHomeSectionTitle(title = "Only on Mikasa")
                        val featuresState = rememberLazyListState()
                        LazyRow(
                            state = featuresState,
                            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                        ) {
                            item(key = "feature_shuffle_mix") {
                                IrideFeatureCard(
                                    title = "Instant Crimson Mix",
                                    subtitle = "Shuffle ${homeState.allTracks.size.coerceAtLeast(1)} loaded tracks",
                                    icon = Icons.Rounded.Shuffle,
                                    onClick = { onShuffleTracks(homeState.allTracks) },
                                    modifier = Modifier.width(296.dp),
                                )
                            }
                            item(key = "feature_stats_settings") {
                                IrideFeatureCard(
                                    title = "Listening & Engine",
                                    subtitle = "Playback, updates and preferences",
                                    icon = Icons.Rounded.BarChart,
                                    onClick = onOpenSettings,
                                    modifier = Modifier.width(296.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subtle Crimson Shuffle FAB (auto-hides cleanly while scrolling)
        AnimatedVisibility(
            visible = showShuffleFab && homeState.allTracks.isNotEmpty(),
            enter = fadeIn(tween(IrideMotion.Short)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = fabBottomInset + 14.dp),
        ) {
            FloatingActionButton(
                onClick = { onShuffleTracks(homeState.allTracks) },
                shape = FolioShape(16.dp),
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

    val sheetAlbum = activeAlbumSheet
    if (sheetAlbum != null) {
        MikasaCollectionTracksSheet(
            album = sheetAlbum,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = { tracks, idx ->
                onPlayTracks(tracks, idx, 0)
                activeAlbumSheet = null
            },
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

/**
 * StarSound IridePageLayout — Pure Black editorial scroll container where the bold display title
 * sits at index 0 and scrolls naturally with the content, with zero opaque top bar chrome.
 */
@Composable
fun IridePageLayout(
    title: String,
    state: LazyListState,
    bottomPadding: Dp,
    screenProgress: Float = 1f,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        state = state,
        contentPadding = PaddingValues(top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .graphicsLayer {
                alpha = screenProgress.coerceIn(0f, 1f)
                val scale = 0.985f + (0.015f * screenProgress.coerceIn(0f, 1f))
                scaleX = scale
                scaleY = scale
            },
    ) {
        item(key = "iride_page_title_$title") {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = IrideFolio.TitleFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding)
                    .padding(top = 8.dp, bottom = 2.dp),
            )
        }
        content()
    }
}

/**
 * StarSound IrideFolioSection — unified section entrance container.
 */
@Composable
fun IrideFolioSection(
    sectionKey: String,
    modifier: Modifier = Modifier,
    ready: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var revealed by remember(sectionKey) { mutableStateOf(false) }
    LaunchedEffect(sectionKey, ready) {
        if (ready) revealed = true
    }
    val progress by animateFloatAsState(
        targetValue = if (revealed && ready) 1f else 0.92f,
        animationSpec = tween(IrideMotion.Short, easing = IrideMotion.EaseOutQuart),
        label = "irideSection_$sectionKey",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = if (ready) progress else 1f
            },
    ) {
        if (!ready && placeholder != null) {
            placeholder()
        } else {
            content()
        }
    }
}

/**
 * StarSound HeroCarouselSection — "Artists for you" peeking HorizontalPager with rounded full-bleed
 * artist spotlight cards, bottom dark gradient scrim, bold monospace artist name, monospace
 * "Explore artist" subtitle, and centered CarouselPageIndicator dots underneath.
 */
@Composable
fun HeroCarouselSection(
    items: List<ArtistProfile>,
    onArtistClick: (ArtistProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val cardShape = FolioShape(14.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        IrideFolioShelfHeader(
            title = "Artists for you",
            showNavigationArrow = false,
        )
        HorizontalPager(
            state = pagerState,
            key = { page -> "hero_page_${page}_${items.getOrNull(page)?.name.orEmpty()}" },
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            pageSpacing = IrideFolio.ShelfItemSpacing,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val artist = items.getOrNull(page) ?: return@HorizontalPager
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .clip(cardShape)
                    .background(MikasaColors.SurfaceCard)
                    .clickable { onArtistClick(artist) }
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard), cardShape),
            ) {
                if (!artist.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = artist.avatarUrl,
                        contentDescription = artist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF2D0A0E), MikasaColors.SurfaceCard, MikasaColors.PureBlack)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MikasaColors.RedSoft.copy(alpha = 0.7f),
                            modifier = Modifier.size(56.dp),
                        )
                    }
                }

                // Bottom editorial scrim matching StarSound HeroCard
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.50f to Color.Transparent,
                                1f to Color(0xD90A0A0D),
                            )
                        ),
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = artist.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MikasaColors.RedPrimary),
                        )
                        Text(
                            text = "Explore artist",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontSize = 12.5.sp,
                            ),
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        CarouselPageIndicator(
            pageCount = items.size,
            currentPage = pagerState.currentPage,
        )
    }
}

/**
 * StarSound SharedHomeSectionTitle — bold editorial heading aligned to 20dp horizontal padding.
 */
@Composable
fun SharedHomeSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    IrideFolioShelfHeader(
        title = title,
        onClick = onClick,
        showNavigationArrow = false,
        modifier = modifier,
    )
}

/**
 * StarSound IrideFolioShelfHeader — consistent section header with optional label and thumbnail.
 */
@Composable
fun IrideFolioShelfHeader(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    thumbnail: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showNavigationArrow: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = IrideFolio.HorizontalPadding)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (thumbnail != null) {
            thumbnail()
        }
        Column(modifier = Modifier.weight(1f)) {
            if (!label.isNullOrBlank()) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        letterSpacing = 0.8.sp,
                    ),
                    color = MikasaColors.RedSoft,
                    maxLines = 1,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = IrideFolio.SectionTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showNavigationArrow && onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * StarSound HomeSimilarityTitle — "SIMILAR TO" header with circular artist or FolioShape(5dp)
 * album thumbnail.
 */
@Composable
fun HomeSimilarityTitle(
    name: String,
    thumbnailUrl: String?,
    isArtist: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = if (isArtist) CircleShape else FolioShape(5.dp)
    IrideFolioShelfHeader(
        label = "Similar to",
        title = name,
        thumbnail = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(shape)
                    .background(MikasaColors.SurfaceCard)
                    .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, shape),
                contentAlignment = Alignment.Center,
            ) {
                if (!thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = thumbnailUrl,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
        onClick = onClick,
        showNavigationArrow = false,
        modifier = modifier,
    )
}

/**
 * StarSound SharedQuickPicksCarousel — HorizontalPager grouping songs into 4-row vertical pages
 * with monospace typography, crisp FolioShape(6dp) artwork, 3-dot trailing action, and centered
 * CarouselPageIndicator underneath (matching StarSound home.webp).
 */
@Composable
fun SharedQuickPicksCarousel(
    items: List<TrackItem>,
    playerState: PlayerUiState,
    onTrackClick: (Int) -> Unit,
    onMoreClick: (TrackItem) -> Unit,
    modifier: Modifier = Modifier,
    rowsPerPage: Int = 4,
) {
    if (items.isEmpty()) return
    val pages = remember(items, rowsPerPage) { items.chunked(rowsPerPage) }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            key = { page -> "qp_page_$page" },
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { pageIdx ->
            val pageTracks = pages[pageIdx]
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pageTracks.forEachIndexed { rowIdx, track ->
                    val globalIndex = pageIdx * rowsPerPage + rowIdx
                    val isActive = playerState.currentTrack?.videoId == track.videoId
                    StarSoundQuickPickRow(
                        track = track,
                        isActive = isActive,
                        isPlaying = isActive && playerState.isPlaying,
                        onClick = { onTrackClick(globalIndex) },
                        onMoreClick = { onMoreClick(track) },
                    )
                }
            }
        }
        if (pages.size > 1) {
            Spacer(modifier = Modifier.height(12.dp))
            CarouselPageIndicator(
                pageCount = pages.size,
                currentPage = pagerState.currentPage,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StarSoundQuickPickRow(
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    val thumbShape = FolioShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FolioShape(8.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onMoreClick,
            )
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(thumbShape)
                .background(MikasaColors.SurfaceCard)
                .border(
                    width = if (isActive) 1.dp else 0.6.dp,
                    color = if (isActive) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeItemSoft,
                    shape = thumbShape,
                ),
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
                    tint = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (isActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.GraphicEq else MetrolistIcons.Play,
                        contentDescription = null,
                        tint = MikasaColors.RedBright,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = IrideFolio.ShelfItemFontSize,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isActive) MikasaColors.RedBright else MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 12.5.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.textPrimary.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * StarSound IrideMoodChipsRow — horizontally scrollable monospace text-only mood selector with a
 * single shared Crimson Red underline that glides and resizes smoothly between labels.
 */
@Composable
fun <E> IrideMoodChipsRow(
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
    val indicatorAnimSpec = tween<Float>(
        durationMillis = IrideMotion.Short,
        easing = IrideMotion.EaseOutQuart,
    )
    val indicatorX by animateFloatAsState(
        targetValue = targetBounds?.first ?: 0f,
        animationSpec = indicatorAnimSpec,
        label = "moodChipIndicatorX",
    )
    val indicatorWidth by animateFloatAsState(
        targetValue = targetBounds?.second ?: 0f,
        animationSpec = indicatorAnimSpec,
        label = "moodChipIndicatorWidth",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .horizontalScroll(chipScrollState),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(horizontalPadding))
            chips.forEachIndexed { index, (value, label) ->
                val isSelected = currentValue == value
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 14.sp,
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.textPrimary
                    else MaterialTheme.colorScheme.textTertiary,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            onValueUpdate(value)
                        }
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
        Spacer(Modifier.height(2.dp))
        if (targetBounds != null) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorX.roundToInt(), 0) }
                    .width(with(density) { indicatorWidth.toDp() })
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(MikasaColors.RedPrimary),
            )
        } else {
            Spacer(Modifier.height(2.dp))
        }
    }
}

/**
 * StarSound forYouBlock — 2x2 artist + releases mosaic (top-left CircleShape artist portrait via
 * forYouMiniTile + recommended release/song tiles via forYouRecommendedTile) with centered bold
 * monospace artist label underneath.
 */
@Composable
fun forYouBlock(
    artist: ArtistProfile,
    tracks: List<TrackItem>,
    recommendedAlbum: AlbumCardData?,
    boxSize: Dp,
    cellSize: Dp,
    cellGap: Dp,
    onArtistClick: () -> Unit,
    onTrackClick: (TrackItem) -> Unit,
    onTrackLongClick: (TrackItem) -> Unit,
    onAlbumClick: (AlbumCardData) -> Unit,
) {
    Column(modifier = Modifier.width(boxSize)) {
        Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
            Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                forYouMiniTile(
                    thumbnailUrl = artist.avatarUrl,
                    title = artist.name,
                    isArtist = true,
                    size = cellSize,
                    onClick = onArtistClick,
                    onLongClick = onArtistClick,
                )
                val t0 = tracks.getOrNull(0)
                if (recommendedAlbum != null) {
                    forYouRecommendedTile(
                        thumbnailUrl = recommendedAlbum.artworkUrl ?: t0?.thumbnail,
                        title = recommendedAlbum.title,
                        size = cellSize,
                        onClick = { onAlbumClick(recommendedAlbum) },
                        onLongClick = { if (t0 != null) onTrackLongClick(t0) },
                    )
                } else {
                    forYouRecommendedTile(
                        thumbnailUrl = t0?.thumbnail,
                        title = t0?.title.orEmpty(),
                        size = cellSize,
                        onClick = { if (t0 != null) onTrackClick(t0) else onArtistClick() },
                        onLongClick = { if (t0 != null) onTrackLongClick(t0) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                val t1 = tracks.getOrNull(1)
                val t2 = tracks.getOrNull(2)
                forYouMiniTile(
                    thumbnailUrl = t1?.thumbnail,
                    title = t1?.title.orEmpty(),
                    isArtist = false,
                    size = cellSize,
                    onClick = { if (t1 != null) onTrackClick(t1) else onArtistClick() },
                    onLongClick = { if (t1 != null) onTrackLongClick(t1) },
                )
                forYouRecommendedTile(
                    thumbnailUrl = t2?.thumbnail,
                    title = t2?.title.orEmpty(),
                    size = cellSize,
                    onClick = { if (t2 != null) onTrackClick(t2) else onArtistClick() },
                    onLongClick = { if (t2 != null) onTrackLongClick(t2) },
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 14.sp,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * StarSound forYouMiniTile — half-grid mosaic tile for artist CircleShape / local song FolioShape(6dp).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun forYouMiniTile(
    thumbnailUrl: String?,
    title: String,
    isArtist: Boolean,
    size: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val tileShape = if (isArtist) CircleShape else FolioShape(6.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(tileShape)
            .background(MikasaColors.SurfaceCard)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .border(
                width = 0.5.dp,
                color = if (isArtist) MaterialTheme.colorScheme.strokeCard
                else MaterialTheme.colorScheme.strokeItemSoft,
                shape = tileShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * StarSound forYouRecommendedTile — standalone half-grid recommended album/release mosaic tile
 * with FolioShape(6dp) and crisp strokeCard hairline overlay border.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun forYouRecommendedTile(
    thumbnailUrl: String?,
    title: String,
    size: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val tileShape = FolioShape(6.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(tileShape)
            .background(MikasaColors.SurfaceCard)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .border(
                width = 0.6.dp,
                color = MaterialTheme.colorScheme.strokeCard,
                shape = tileShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * StarSound NewReleaseChartsShelf — horizontal shelf of 172dp editorial chart posters with
 * FolioShape(8dp), rank/chart typography, and Crimson Red accent geometry.
 */
@Composable
fun NewReleaseChartsShelf(
    charts: List<Triple<String, String, List<TrackItem>>>,
    onChartClick: (List<TrackItem>) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (charts.isEmpty()) return
    IrideFolioSection(
        sectionKey = "home_charts",
        modifier = modifier,
    ) {
        SharedHomeSectionTitle(title = "New release charts")
        val chartsState = rememberLazyListState()
        LazyRow(
            state = chartsState,
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(
                items = charts,
                key = { idx, (title, _, _) -> "home_chart_${idx}_$title" },
            ) { idx, (title, subtitle, tracks) ->
                val cardShape = FolioShape(8.dp)
                val coverThumb = tracks.firstOrNull()?.thumbnail
                Column(
                    modifier = Modifier
                        .width(172.dp)
                        .clickable { onChartClick(tracks) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(cardShape)
                            .background(MikasaColors.SurfaceCard)
                            .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, cardShape),
                    ) {
                        if (!coverThumb.isNullOrBlank()) {
                            AsyncImage(
                                model = coverThumb,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color(0x88000000),
                                        0.5f to Color(0x661A0407),
                                        1f to Color(0xE6050507),
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CHART 0${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MikasaColors.RedBright,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(MikasaColors.RedPrimary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Play chart",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                    ),
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * StarSound ReverieHomeCard — editorial print-finish monthly recap card adapted to Mikasa
 * Pure Black + Crimson Red with FolioShape(6dp), monospace edition header, bold display title,
 * geometric Canvas print figure, and circular 36dp Crimson Play CTA.
 */
@Composable
fun ReverieHomeCard(
    starredCount: Int,
    trackCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val calendar = remember { Calendar.getInstance() }
    val editionCode = remember {
        SimpleDateFormat("MM.yyyy", Locale.US).format(calendar.time)
    }
    val monthLabel = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = FolioShape(6.dp),
        color = Color(0xFF100A0C),
        contentColor = MaterialTheme.colorScheme.textPrimary,
        border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp)) {
                Text(
                    text = "EDITION $editionCode",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                    ),
                    color = MikasaColors.RedSoft,
                )
                Text(
                    text = "REVERIE",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 38.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // Editorial concentric vinyl & crimson geometric print figure
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clipToBounds(),
            ) {
                val center = Offset(size.width * 0.72f, size.height * 0.54f)
                val maxRadius = size.minDimension * 0.88f
                val rings = 6
                for (r in 1..rings) {
                    val radius = maxRadius * (r / rings.toFloat())
                    drawCircle(
                        color = if (r == 2) MikasaColors.RedPrimary.copy(alpha = 0.85f)
                        else Color.White.copy(alpha = 0.14f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = if (r == 2) 3.dp.toPx() else 1.dp.toPx()),
                    )
                }
                drawCircle(
                    color = MikasaColors.RedPrimary,
                    radius = 12.dp.toPx(),
                    center = center,
                )
                drawLine(
                    color = MikasaColors.RedBright.copy(alpha = 0.55f),
                    start = Offset(20.dp.toPx(), size.height * 0.54f),
                    end = Offset(center.x - maxRadius * 0.35f, size.height * 0.54f),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (starredCount > 0) "$starredCount starred · $trackCount in rotation"
                        else "Play monthly mix · $trackCount tracks",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 11.sp,
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MikasaColors.RedPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Reverie",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * StarSound IrideFolioMediaShelf — routes track-heavy feed sections into SharedQuickPicksCarousel
 * and album/playlist/artist sections into horizontal FolioShape(8dp) shelves.
 */
@Composable
fun IrideFolioMediaShelf(
    section: HomeSectionData,
    sectionIndex: Int,
    tileSize: Dp,
    playerState: PlayerUiState,
    onPlayTracks: (tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
    onOpenAlbum: (AlbumCardData) -> Unit,
) {
    when {
        section.tracks.isNotEmpty() && section.albums.isEmpty() && section.artists.isEmpty() -> {
            SharedQuickPicksCarousel(
                items = section.tracks.take(16),
                playerState = playerState,
                onTrackClick = { idx -> onPlayTracks(section.tracks, idx, sectionIndex) },
                onMoreClick = onSongMoreClick,
            )
        }
        section.albums.isNotEmpty() -> {
            LazyRow(
                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = section.albums,
                    key = { index, album -> "shelf_album_${sectionIndex}_${index}_${album.id}" },
                ) { _, album ->
                    StarSoundAlbumTile(
                        album = album,
                        size = tileSize,
                        onClick = { onOpenAlbum(album) },
                    )
                }
            }
        }
        section.artists.isNotEmpty() -> {
            LazyRow(
                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = section.artists,
                    key = { index, artist -> "shelf_artist_${sectionIndex}_${index}_${artist.name}" },
                ) { _, artist ->
                    StarSoundArtistCircleTile(
                        artist = artist,
                        size = 112.dp,
                        onClick = { onOpenArtist(artist) },
                    )
                }
            }
        }
        section.tracks.isNotEmpty() -> {
            SharedQuickPicksCarousel(
                items = section.tracks.take(12),
                playerState = playerState,
                onTrackClick = { idx -> onPlayTracks(section.tracks, idx, sectionIndex) },
                onMoreClick = onSongMoreClick,
            )
        }
    }
}

@Composable
private fun StarSoundMoodMixCard(
    album: AlbumCardData,
    size: Dp,
    onClick: () -> Unit,
) {
    val cardShape = FolioShape(8.dp)
    Column(
        modifier = Modifier
            .width(size)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(cardShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, cardShape),
        ) {
            if (!album.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = album.artworkUrl,
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF330A0F), MikasaColors.SurfaceCard)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MikasaColors.RedSoft,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            // StarSound poster starburst accent badge in crimson red
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MikasaColors.RedPrimary.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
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
                    fontSize = 11.5.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StarSoundAlbumTile(
    album: AlbumCardData,
    size: Dp,
    onClick: () -> Unit,
) {
    val cardShape = FolioShape(8.dp)
    Column(
        modifier = Modifier
            .width(size)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(cardShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, cardShape),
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
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val caption = listOfNotNull(album.subtitle?.takeIf { it.isNotBlank() }, album.year?.toString())
            .joinToString(" • ")
        if (caption.isNotBlank()) {
            Text(
                text = caption,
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
}

@Composable
private fun StarSoundArtistCircleTile(
    artist: ArtistProfile,
    size: Dp,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(size)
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
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StarredCollageCard(
    thumbnails: List<String>,
    starredCount: Int,
    size: Dp,
    onClick: () -> Unit,
) {
    val cardShape = FolioShape(8.dp)
    Column(
        modifier = Modifier
            .width(size)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(cardShape)
                .background(MikasaColors.SurfaceCard)
                .border(1.dp, MikasaColors.RedSubtleBorder, cardShape),
        ) {
            if (thumbnails.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3A080E), MikasaColors.Obsidian)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MikasaColors.RedBright,
                        modifier = Modifier.size(44.dp),
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AsyncImage(
                            model = thumbnails[0],
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        AsyncImage(
                            model = thumbnails.getOrElse(1) { thumbnails[0] },
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AsyncImage(
                            model = thumbnails.getOrElse(2) { thumbnails[0] },
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        AsyncImage(
                            model = thumbnails.getOrElse(3) { thumbnails[0] },
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.34f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MikasaColors.RedPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Starred",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = "Starred",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
        )
        Text(
            text = if (starredCount > 0) "$starredCount tracks" else "Quick mix",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 11.5.sp,
            ),
            color = MikasaColors.RedSoft,
            maxLines = 1,
        )
    }
}

/**
 * StarSound IrideFeatureCard — crisp bordered horizontal feature surface with FolioShape(6dp),
 * 44dp bordered icon frame, title, subtitle, and forward arrow.
 */
@Composable
fun IrideFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = FolioShape(6.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .border(
                        width = 1.dp,
                        color = MikasaColors.RedSubtleBorder,
                        shape = FolioShape(5.dp),
                    )
                    .background(MaterialTheme.colorScheme.fillSelected, FolioShape(5.dp)),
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 14.5.sp,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                    ),
                    color = MaterialTheme.colorScheme.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * StarSound CarouselPageIndicator — centered pagination dots with animated active pill.
 */
@Composable
fun CarouselPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    val visibleCount = pageCount.coerceAtMost(7)
    if (visibleCount <= 1) return
    val clampedCurrent = currentPage.coerceIn(0, visibleCount - 1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IrideFolio.ShelfPagerFooterHeight),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(visibleCount) { idx ->
            val isSelected = idx == clampedCurrent
            val width by animateDpAsState(
                targetValue = if (isSelected) 16.dp else 5.dp,
                animationSpec = tween(IrideMotion.Short, easing = IrideMotion.EaseOutQuart),
                label = "dotWidth_$idx",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MikasaColors.RedPrimary
                        else Color.White.copy(alpha = 0.28f)
                    ),
            )
        }
    }
}

@Composable
private fun IrideFolioSectionSkeleton(
    thumbnailSize: Dp,
    hero: Boolean = false,
    songs: Boolean = false,
    controls: Boolean = false,
) {
    val infinite = rememberInfiniteTransition(label = "folioSkeleton")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    val baseColor = MikasaColors.SkeletonBase.copy(alpha = pulse)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(164.dp)
                .height(22.dp)
                .clip(FolioShape(6.dp))
                .background(baseColor),
        )
        when {
            hero -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(184.dp)
                        .clip(FolioShape(14.dp))
                        .background(baseColor),
                )
            }
            songs -> {
                repeat(4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(FolioShape(6.dp))
                                .background(baseColor),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(14.dp)
                                    .clip(FolioShape(4.dp))
                                    .background(baseColor),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.42f)
                                    .height(11.dp)
                                    .clip(FolioShape(4.dp))
                                    .background(baseColor),
                            )
                        }
                    }
                }
            }
            controls -> {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(16.dp)
                                .clip(FolioShape(4.dp))
                                .background(baseColor),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .size(thumbnailSize)
                                .clip(FolioShape(8.dp))
                                .background(baseColor),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberEnterProgress(): Float {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { target = 1f }
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(IrideMotion.Short, easing = IrideMotion.EaseOutQuart),
        label = "homeEnterProgress",
    )
    return progress
}

/**
 * Loads and displays tracks inside any tapped Album or Playlist card in a StarSound-styled sheet.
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
