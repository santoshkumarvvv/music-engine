package com.metrolist.innertube.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.metrolist.innertube.data.remote.HomeFeedRepository
import com.metrolist.innertube.discovery.MoodMixes
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.SimilarRecommendation
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioSectionSkeleton
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.screens.playlist.NewReleaseChartsShelf
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary
import com.metrolist.innertube.viewmodels.ChartDirectoryViewModel
import com.metrolist.innertube.viewmodels.HomeViewModel
import com.metrolist.innertube.viewmodels.MonthlyReverieViewModel
import com.metrolist.innertubex.pages.BrowseLink
import com.metrolist.innertubex.pages.HomePage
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
 * Freshly built Mikasa Home screen wired onto the untouched v1.0.42 engine interfaces.
 * Layout order:
 * 1. Top Home header
 * 2. Featured banner card (artist/concert spotlight)
 * 3. Picked for you (4-row song list with square thumbnails & two text lines)
 * 4. Inspired by your favorite artists (horizontal row of circular portraits)
 * 5. Country Top 100 Chart Grid (2-column cards with flags & Top 100 labels)
 * 6. Mood filter chips & curated mix shelf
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
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }
    val pullState = rememberPullToRefreshState()

    val heroItems by viewModel.heroCarouselItems.collectAsStateWithLifecycle()
    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val dailyCharts by chartViewModel.charts.collectAsStateWithLifecycle()
    val vmMoodMixes by viewModel.moodMixes.collectAsStateWithLifecycle()

    LaunchedEffect(homeState.allTracks) {
        if (homeState.allTracks.isNotEmpty()) {
            chartViewModel.updateFromTracks(homeState.allTracks)
            reverieViewModel.refresh(starredVideoIds.size, homeState.allTracks.size)
        }
    }

    val pickedTracks = remember(quickPicks, homeState.allTracks) {
        quickPicks.ifEmpty { homeState.allTracks }
    }

    val inspiredArtists = remember(homeState.allArtists, heroItems, pickedTracks) {
        val fromHome = homeState.allArtists
        val fromHero = heroItems.map {
            it.sourceProfile ?: ArtistProfile(
                name = it.artistName,
                avatarUrl = it.coverUrl,
                browseId = it.artistId,
            )
        }
        val fromTracks = pickedTracks
            .distinctBy { it.artist.substringBefore(",").trim().lowercase() }
            .take(10)
            .map {
                ArtistProfile(
                    name = it.artist.substringBefore(",").trim(),
                    avatarUrl = it.thumbnail,
                    browseId = it.artistBrowseId,
                )
            }
        (fromHome + fromHero + fromTracks)
            .filter { it.name.isNotBlank() }
            .distinctBy { it.browseId ?: it.name.lowercase() }
            .take(14)
    }

    val moodChipPairs = remember(homeState.chips) {
        MoodMixes.chips(homeState.chips).map { it to it.title }
    }

    val mixShelf = remember(vmMoodMixes, homeState.moodMixes, homeState.allAlbums, pickedTracks) {
        vmMoodMixes
            .ifEmpty { homeState.moodMixes }
            .ifEmpty { homeState.allAlbums }
            .ifEmpty {
                pickedTracks.distinctBy { it.artist.lowercase() }.take(8).mapIndexed { idx, t ->
                    AlbumCardData(
                        id = "mix_${idx}_${t.videoId}",
                        title = "${t.artist.substringBefore(",").trim()} Mix",
                        subtitle = t.artist,
                        artworkUrl = t.thumbnail,
                        isPlaylist = true,
                    )
                }
            }
            .take(10)
    }

    PullToRefreshBox(
        isRefreshing = homeState.isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 10.dp,
                bottom = bottomContentPadding + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Top editorial header
            item(key = "home_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = IrideFolio.HorizontalPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = SatoshiFontFamily,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.6).sp,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MikasaColors.SurfaceCard)
                            .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.textSecondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            if (homeState.isLoading && pickedTracks.isEmpty()) {
                item(key = "home_skeleton_1") { IrideFolioSectionSkeleton(152.dp, hero = true) }
                item(key = "home_skeleton_2") { IrideFolioSectionSkeleton(152.dp, songs = true) }
                item(key = "home_skeleton_3") { IrideFolioSectionSkeleton(152.dp, controls = true) }
            } else if (pickedTracks.isEmpty()) {
                item(key = "home_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = homeState.error ?: "Unable to load feed right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MikasaColors.RedPrimary,
                                contentColor = Color.White,
                            ),
                            shape = FolioShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                // 1. Featured Banner Card
                val leadArtist = heroItems.firstOrNull()
                val leadTrack = pickedTracks.first()
                item(key = "home_featured_banner") {
                    MikasaHeroBannerCard(
                        title = leadArtist?.artistName?.takeIf { it.isNotBlank() } ?: leadTrack.title,
                        subtitle = if (leadArtist != null) leadTrack.title else leadTrack.artist,
                        artworkUrl = leadArtist?.coverUrl?.takeIf { it.isNotBlank() } ?: leadTrack.thumbnail,
                        onPlayClick = { onPlayTracks(pickedTracks, 0, 0) },
                        onShuffleClick = { onShuffleTracks(pickedTracks) },
                    )
                }

                // 2. Picked for you (4-row song list)
                item(key = "home_picked_for_you") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SharedHomeSectionTitle(title = "Picked for you")
                        PickedForYouListSection(
                            tracks = pickedTracks.take(12),
                            playerState = playerState,
                            onTrackClick = { idx -> onPlayTracks(pickedTracks, idx, 0) },
                            onMoreClick = onSongMoreClick,
                        )
                    }
                }

                // 3. Inspired by your favorite artists (horizontal row of circular photos)
                if (inspiredArtists.isNotEmpty()) {
                    item(key = "home_inspired_artists") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SharedHomeSectionTitle(title = "Inspired by your favorite artists")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = inspiredArtists,
                                    key = { idx, artist -> "home_artist_circle_${idx}_${artist.name}" },
                                ) { _, artist ->
                                    HomeArtistCircleCard(
                                        artist = artist,
                                        onClick = { onOpenArtist(artist) },
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Country Chart Grid (2 columns with flags and Top 100 labels)
                if (dailyCharts.isNotEmpty()) {
                    item(key = "home_charts") {
                        NewReleaseChartsShelf(
                            charts = dailyCharts,
                            onChartClick = { tracks ->
                                if (tracks.isNotEmpty()) onPlayTracks(tracks, 0, 0)
                            },
                        )
                    }
                }

                // 5. Mood Filter Chips & Mixes Shelf
                item(key = "home_mood_mixes") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SharedHomeSectionTitle(title = "Mixes for your mood")
                        IrideMoodChipsRow(
                            chips = moodChipPairs,
                            currentValue = homeState.selectedChip,
                            onValueUpdate = { chip ->
                                onSelectChip(if (chip == homeState.selectedChip) null else chip)
                            },
                            horizontalPadding = IrideFolio.HorizontalPadding,
                        )
                        if (mixShelf.isNotEmpty()) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                itemsIndexed(
                                    items = mixShelf,
                                    key = { idx, mix -> "home_mix_${idx}_${mix.id}" },
                                ) { _, mix ->
                                    HomeMixSquareCard(
                                        album = mix,
                                        onClick = { activeAlbumSheet = mix },
                                    )
                                }
                            }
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
            onPlayTracks = { tracks, idx -> onPlayTracks(tracks, idx, 0) },
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}

@Composable
private fun MikasaHeroBannerCard(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
) {
    val shape = FolioShape(20.dp)
    Surface(
        onClick = onPlayClick,
        shape = shape,
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding)
            .height(216.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artworkUrl,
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
                            0f to Color(0x38000000),
                            0.52f to Color(0x99120507),
                            1f to Color(0xF009090B),
                        )
                    ),
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCC09090B),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
            ) {
                Text(
                    text = "FEATURED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.5.sp,
                    ),
                    color = MikasaColors.RedBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = SatoshiFontFamily,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 27.sp,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 12.5.sp,
                        ),
                        color = MikasaColors.RedSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onShuffleClick,
                        shape = CircleShape,
                        color = Color(0xCC18181E),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Surface(
                        onClick = onPlayClick,
                        shape = CircleShape,
                        color = MikasaColors.RedPrimary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play featured",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickedForYouListSection(
    tracks: List<TrackItem>,
    playerState: PlayerUiState,
    onTrackClick: (Int) -> Unit,
    onMoreClick: (TrackItem) -> Unit,
) {
    val pages = remember(tracks) { tracks.chunked(4) }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
        pageSpacing = 14.dp,
        modifier = Modifier.fillMaxWidth(),
    ) { pageIdx ->
        val pageTracks = pages[pageIdx]
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pageTracks.forEachIndexed { localIdx, track ->
                val globalIdx = pageIdx * 4 + localIdx
                val isCurrent = playerState.currentTrack?.videoId == track.videoId
                PickedSongRowItem(
                    track = track,
                    isActive = isCurrent,
                    isPlaying = isCurrent && playerState.isPlaying,
                    onClick = { onTrackClick(globalIdx) },
                    onMoreClick = { onMoreClick(track) },
                )
            }
        }
    }
}

@Composable
private fun PickedSongRowItem(
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    val thumbShape = FolioShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FolioShape(12.dp))
            .background(if (isActive) MaterialTheme.colorScheme.fillSelected else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(thumbShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, thumbShape),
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
                    tint = MaterialTheme.colorScheme.textTertiary,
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
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = SatoshiFontFamily,
                    fontSize = 15.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (isActive) MikasaColors.RedSoft else MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 12.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(34.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun HomeArtistCircleCard(
    artist: ArtistProfile,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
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
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = SatoshiFontFamily,
                fontSize = 12.5.sp,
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
private fun HomeMixSquareCard(
    album: AlbumCardData,
    onClick: () -> Unit,
) {
    val shape = FolioShape(10.dp)
    Column(
        modifier = Modifier
            .width(148.dp)
            .clickable(onClick = onClick),
    ) {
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
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = album.subtitle?.takeIf { it.isNotBlank() } ?: "Mix",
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

/**
 * Clean horizontal filter tab row with crisp crimson underline beneath the active item.
 */
@Composable
fun <E> IrideMoodChipsRow(
    chips: List<Pair<E, String>>,
    currentValue: E?,
    onValueUpdate: (E) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = IrideFolio.HorizontalPadding,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        chips.forEach { (value, label) ->
            val selected = value == currentValue
            Column(
                modifier = Modifier
                    .clickable { onValueUpdate(value) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) MaterialTheme.colorScheme.textPrimary else MaterialTheme.colorScheme.textSecondary,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .width(if (selected) 28.dp else 0.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (selected) MikasaColors.RedPrimary else Color.Transparent),
                )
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(FolioShape(10.dp))
                        .background(MikasaColors.SurfaceCard)
                        .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, FolioShape(10.dp)),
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
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.textTertiary)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = album.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = album.subtitle?.takeIf { it.isNotBlank() } ?: "Collection",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.textSecondary,
                        maxLines = 1,
                    )
                }
                if (tracks.isNotEmpty()) {
                    Surface(
                        onClick = {
                            onPlayTracks(tracks, 0)
                            onDismiss()
                        },
                        shape = CircleShape,
                        color = MikasaColors.RedPrimary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play all", tint = Color.White)
                        }
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MikasaColors.RedPrimary, strokeWidth = 2.5.dp)
                }
            } else if (tracks.isEmpty()) {
                Text(
                    text = "No tracks found for this collection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(tracks, key = { idx, t -> "sheet_track_${idx}_${t.videoId}" }) { idx, track ->
                        val active = playerState.currentTrack?.videoId == track.videoId
                        MikasaSongRow(
                            track = track,
                            isCurrentTrack = active,
                            isPlaying = active && playerState.isPlaying,
                            isStarred = track.videoId in starredVideoIds,
                            onClick = {
                                onPlayTracks(tracks, idx)
                                onDismiss()
                            },
                            onToggleStar = { onToggleStar(track) },
                            onMoreClick = { onSongMoreClick(track) },
                        )
                    }
                }
            }
        }
    }
}
