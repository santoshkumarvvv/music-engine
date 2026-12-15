package com.metrolist.innertube.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.HomeFeedRepository
import com.metrolist.innertube.discovery.MoodMixes
import com.metrolist.innertube.discovery.MoodRosetteBadge
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.SimilarRecommendation
import com.metrolist.innertube.ui.component.HomeSimilarityTitle
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioMediaShelf
import com.metrolist.innertube.ui.component.IrideFolioSection
import com.metrolist.innertube.ui.component.IrideFolioSectionSkeleton
import com.metrolist.innertube.ui.component.IrideFolioShelfHeader
import com.metrolist.innertube.ui.component.IridePageLayout
import com.metrolist.innertube.ui.component.ReverieHomeCard
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.component.SharedQuickPicksCarousel
import com.metrolist.innertube.ui.component.StarSoundAlbumTile
import com.metrolist.innertube.ui.components.MetrolistIcons
import com.metrolist.innertube.ui.components.MikasaFeaturedCard
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.screens.playlist.NewReleaseChartsShelf
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary
import com.metrolist.innertube.ui.utils.IrideMotion
import com.metrolist.innertube.ui.utils.IrideTabEntrance
import com.metrolist.innertube.ui.utils.rememberEnterProgress
import com.metrolist.innertube.ui.utils.rememberReducedMotion
import com.metrolist.innertube.utils.compactHomeTitle
import com.metrolist.innertube.viewmodels.ChartDirectoryViewModel
import com.metrolist.innertube.viewmodels.HomeViewModel
import com.metrolist.innertube.viewmodels.MonthlyReverieViewModel
import com.metrolist.innertubex.pages.BrowseLink
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException

val DEFAULT_MIKASA_MOOD_CHIPS: List<BrowseLink> = MoodMixes.defaultChips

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
    val heroCarouselItems: List<HeroCarouselItem.ArtistRadio> = emptyList(),
    val forYouShelves: List<ForYouShelfItem> = emptyList(),
    val similarRecommendations: List<SimilarRecommendation> = emptyList(),
    val dailyDiscover: List<DailyDiscoverItem> = emptyList(),
    val communityPlaylists: List<CommunityPlaylistItem> = emptyList(),
    val moodMixes: List<AlbumCardData> = emptyList(),
    val accountPlaylists: List<AlbumCardData> = emptyList(),
)

/**
 * StarSound Folio HomeScreen wired onto Mikasa's ported StarSound Factory
 * (viewmodels/, models/, db/, playback/, discovery/, data/remote/, ui/component/, ui/utils/,
 * ui/theme/FolioShape.kt, ui/screens/HeroCarouselSection.kt, ui/screens/playlist/NewReleaseCharts.kt)
 * backed by Mikasa's untouched InnerTubeEngine & MusicPlayerController.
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
    viewModel: HomeViewModel = hiltViewModel(),
    chartViewModel: ChartDirectoryViewModel = hiltViewModel(),
    reverieViewModel: MonthlyReverieViewModel = hiltViewModel(),
) {
    val lazyListState = rememberLazyListState()
    val homeReducedMotion = rememberReducedMotion()
    var showShuffleFab by remember { mutableStateOf(false) }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    LaunchedEffect(homeState, starredVideoIds) {
        viewModel.bindHomeState(homeState, starredVideoIds)
        chartViewModel.updateFromTracks(homeState.allTracks)
        reverieViewModel.updateMetrics(starredVideoIds.size, homeState.allTracks.size)
    }

    val screenProgress = if (IrideTabEntrance.wasRevealed("home")) {
        1f
    } else {
        rememberEnterProgress(
            play = true,
            durationMillis = IrideMotion.Short,
            easing = IrideMotion.EaseOutQuart,
        ).also { if (it >= 1f) IrideTabEntrance.markRevealed("home") }
    }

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

    val heroCarouselItems by viewModel.heroCarouselItems.collectAsStateWithLifecycle()
    val pickedSongs by viewModel.quickPicks.collectAsStateWithLifecycle()
    val dailyDiscover by viewModel.dailyDiscover.collectAsStateWithLifecycle()
    val communityPlaylists by viewModel.communityPlaylists.collectAsStateWithLifecycle()
    val forYouShelves by viewModel.forYouShelves.collectAsStateWithLifecycle()
    val feedSections by viewModel.feedSections.collectAsStateWithLifecycle()
    val similarRecommendations by viewModel.similarRecommendations.collectAsStateWithLifecycle()
    val dailyCharts by chartViewModel.charts.collectAsStateWithLifecycle()
    val reverieEdition by reverieViewModel.currentEdition.collectAsStateWithLifecycle()
    val vmMoodMixes by viewModel.moodMixes.collectAsStateWithLifecycle()

    val moodMixItems = remember(vmMoodMixes, homeState.moodMixes, homeState.allAlbums, homeState.allTracks, homeState.selectedChip) {
        val liveMixes = vmMoodMixes.ifEmpty { homeState.moodMixes }
        if (liveMixes.isNotEmpty()) {
            liveMixes.take(10)
        } else if (homeState.allAlbums.isNotEmpty()) {
            homeState.allAlbums.take(10)
        } else {
            val chipLabel = homeState.selectedChip?.title
            homeState.allTracks
                .distinctBy { it.artist.lowercase() }
                .take(8)
                .mapIndexed { idx, track ->
                    val prefix = if (!chipLabel.isNullOrBlank()) "$chipLabel Mix"
                    else "${track.artist.substringBefore("•").trim()} Mix"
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

    val moodChipPairs = remember(homeState.chips) {
        MoodMixes.chips(homeState.chips).map { it to it.title }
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
                if (homeState.isLoading && homeState.allTracks.isEmpty() && homeState.homePage == null) {
                    item(key = "home_skeleton_hero") {
                        IrideFolioSectionSkeleton(currentGridHeight, hero = true)
                    }
                    item(key = "home_skeleton_picks") {
                        IrideFolioSectionSkeleton(currentGridHeight, songs = true)
                    }
                    item(key = "home_skeleton_mood") {
                        IrideFolioSectionSkeleton(currentGridHeight, controls = true)
                    }
                    return@IridePageLayout
                }

                if (homeState.error != null && homeState.allTracks.isEmpty() && homeState.homePage == null) {
                    item(key = "home_feed_status") {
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

                // 1. Featured Spotlight Banner Card
                val featuredTrack = pickedSongs.firstOrNull() ?: homeState.allTracks.firstOrNull()
                if (featuredTrack != null) {
                    item(key = "home_featured_banner") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "home_featured_banner",
                            ready = true,
                        ) {
                            MikasaFeaturedCard(
                                track = featuredTrack,
                                onPlayClick = {
                                    val pool = pickedSongs.ifEmpty { homeState.allTracks }
                                    val startIdx = pool.indexOfFirst { it.videoId == featuredTrack.videoId }.coerceAtLeast(0)
                                    onPlayTracks(pool, startIdx, 0)
                                },
                            )
                        }
                    }
                }

                // 2. SharedQuickPicksCarousel ("Picked for you" song list)
                if (pickedSongs.isNotEmpty()) {
                    item(key = "picked_for_you_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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

                // 3. "Inspired by your favorite artists" horizontal row
                val inspiredArtists = homeState.allArtists.ifEmpty {
                    heroCarouselItems.map { it.sourceProfile ?: ArtistProfile(name = it.artistName, avatarUrl = it.coverUrl, browseId = it.artistId) }
                }.distinctBy { it.browseId ?: it.name.lowercase() }.take(12)
                if (inspiredArtists.isNotEmpty()) {
                    item(key = "inspired_by_artists_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "inspired_by_artists_section",
                            ready = true,
                        ) {
                            SharedHomeSectionTitle(title = "Inspired by your favorite artists")
                            val inspiredState = rememberLazyListState()
                            LazyRow(
                                state = inspiredState,
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = inspiredArtists,
                                    key = { idx, artist -> "inspired_artist_${idx}_${artist.name}" },
                                ) { _, artist ->
                                    InspiredArtistHomeCard(
                                        artist = artist,
                                        size = currentGridHeight,
                                        onClick = { onOpenArtist(artist) },
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Country Chart Grid with Flags and "Top 100" labels
                if (dailyCharts.isNotEmpty()) {
                    item(key = "home_charts") {
                        NewReleaseChartsShelf(
                            charts = dailyCharts,
                            onChartClick = { chartTracks ->
                                if (chartTracks.isNotEmpty()) onPlayTracks(chartTracks, 0, 0)
                            },
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                        )
                    }
                }

                // 3. IrideMoodChipsRow + Mood Mixes ("Mixes for your mood")
                item(key = "your_mood_section") {
                    IrideFolioSection(
                        modifier = Modifier.animateItem(
                            fadeInSpec = null,
                            placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
                                if (chip == homeState.selectedChip) onSelectChip(null)
                                else onSelectChip(chip)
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

                // 4. For You 2x2 Mosaic Shelf — forYouBlock + forYouMiniTile + forYouRecommendedTile
                if (forYouShelves.isNotEmpty()) {
                    item(key = "for_you_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
                                    items = forYouShelves,
                                    key = { index, shelf -> "for_you_${index}_${shelf.artist.id}" },
                                ) { _, shelf ->
                                    forYouBlock(
                                        artist = shelf.sourceProfile,
                                        tracks = shelf.tracks,
                                        recommendedAlbum = shelf.recommendedAlbum,
                                        boxSize = forYouBoxSize,
                                        cellSize = forYouCellSize,
                                        cellGap = forYouCellGap,
                                        onArtistClick = { onOpenArtist(shelf.sourceProfile) },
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
                            placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
                        compactHomeTitle(
                            section.header
                                .substringAfter(':', section.header)
                                .replace(Regex("^(?i)(similar to|simile a)\\s*"), "")
                                .ifBlank { section.header }
                        )
                    } else {
                        compactHomeTitle(section.header)
                    }
                    val similarityThumb = section.artists.firstOrNull()?.avatarUrl
                        ?: section.albums.firstOrNull()?.artworkUrl
                        ?: section.tracks.firstOrNull()?.thumbnail

                    item(key = "home_section_${secIdx}_${section.header}") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
                                    title = similarityTarget,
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

                // 7. Your Daily Discover — daily_discover_section
                if (dailyDiscover.isNotEmpty()) {
                    item(key = "daily_discover_section") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "daily_discover_section",
                            ready = true,
                        ) {
                            IrideFolioShelfHeader(
                                title = "Your daily discover",
                                showNavigationArrow = false,
                            )
                            val discoverTracks = remember(dailyDiscover) {
                                dailyDiscover.map { it.recommendation }
                            }
                            SharedQuickPicksCarousel(
                                items = discoverTracks,
                                playerState = playerState,
                                onTrackClick = { idx -> onPlayTracks(discoverTracks, idx, 2) },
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
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
                                    key = { index, cp -> "community_playlist_${index}_${cp.playlist.id}" },
                                ) { _, cp ->
                                    StarSoundAlbumTile(
                                        album = cp.playlist,
                                        size = currentGridHeight,
                                        onClick = { activeAlbumSheet = cp.playlist },
                                    )
                                }
                            }
                        }
                    }
                }

                // 9. Similar To Artist Recommendations — similar_to_* with 48dp HomeSimilarityTitle
                similarRecommendations.forEachIndexed { simIdx, rec ->
                    val artistProfile = rec.sourceArtist
                    item(key = "similar_to_${simIdx}_${rec.title.id}") {
                        IrideFolioSection(
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
                                fadeOutSpec = null,
                            ),
                            sectionKey = "similar_to_${simIdx}_${rec.title.id}",
                            ready = true,
                        ) {
                            HomeSimilarityTitle(
                                name = rec.title.title,
                                thumbnailUrl = rec.thumbnailUrl,
                                isArtist = true,
                                onClick = artistProfile?.let { profile -> { onOpenArtist(profile) } },
                            )
                            IrideFolioMediaShelf(
                                section = HomeSectionData(
                                    header = "Similar to ${rec.title.title}",
                                    items = emptyList(),
                                    tracks = rec.items,
                                    artists = rec.artists,
                                    albums = rec.albums,
                                ),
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



                // 11. Monthly Reverie Archive — reverie_section (ReverieHomeCard with Anton font)
                if (homeState.allTracks.isNotEmpty()) {
                    item(key = "reverie_section") {
                        IrideFolioSection(
                            sectionKey = "reverie_section",
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
                                        edition = reverieEdition,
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
                            placementSpec = if (homeReducedMotion) null else IrideMotion.PlacementSpec,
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
 * StarSound IrideMoodChipsRow — horizontally scrollable monospace text-only mood selector with a
 * single shared Crimson Red underline gliding smoothly between labels.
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
    val reducedMotion = rememberReducedMotion()
    val chipScrollState = rememberScrollState()
    val indicatorAnimSpec = tween<Float>(
        durationMillis = if (reducedMotion) 0 else IrideMotion.Short,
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
 * StarSound forYouBlock — 2x2 artist + releases mosaic delegating to standalone
 * forYouMiniTile and forYouRecommendedTile components.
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

            MoodRosetteBadge(
                petals = 11,
                sharpness = 0.85f,
                tint = MikasaColors.RedPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(30.dp),
            )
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
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, cardShape),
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
                        color = MaterialTheme.colorScheme.strokeCard,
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
            HomeFeedRepository.loadCollectionTracks(album)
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


@Composable
private fun InspiredArtistHomeCard(
    artist: ArtistProfile,
    size: Dp,
    onClick: () -> Unit,
) {
    val cardShape = FolioShape(12.dp)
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
            if (!artist.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artist.avatarUrl,
                    contentDescription = artist.name,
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            1f to Color(0xCC09090B),
                        )
                    ),
            )
            Text(
                text = "MIX",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontSize = 10.sp,
                ),
                color = MikasaColors.RedBright,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Artist mix",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 11.sp,
            ),
            color = MaterialTheme.colorScheme.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
