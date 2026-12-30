package com.mikasa.music.ui.screens

import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.isExplicitSong
import androidx.compose.foundation.ExperimentalFoundationApi
import com.mikasa.music.ui.component.mikasaFolioCombinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.EpisodeItem
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.PodcastItem
import com.iride.innertube.models.SongItem
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.constants.GridItemSize
import com.mikasa.music.constants.GridItemsSizeKey
import com.mikasa.music.constants.GridThumbnailHeight
import com.mikasa.music.models.toMediaMetadata
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.LocalMenuState
import com.mikasa.music.ui.component.NavigationTitle
import com.mikasa.music.ui.component.YouTubeGridItem
import com.mikasa.music.ui.component.rememberFrostBackdrop
import com.mikasa.music.ui.component.shimmer.GridItemPlaceHolder
import com.mikasa.music.ui.component.shimmer.ShimmerHost
import com.mikasa.music.ui.screens.browse.SharedBrowseGridSection
import com.mikasa.music.ui.screens.browse.SharedBrowseGridMetrics
import com.mikasa.music.ui.screens.browse.sharedBrowseGridContent
import com.mikasa.music.ui.menu.YouTubeAlbumMenu
import com.mikasa.music.ui.menu.YouTubeArtistMenu
import com.mikasa.music.ui.menu.YouTubePlaylistMenu
import com.mikasa.music.ui.menu.YouTubeSongMenu
import com.mikasa.music.utils.rememberEnumPreference
import com.mikasa.music.viewmodels.YouTubeBrowseViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun YouTubeBrowseScreen(
    navController: NavController,
    viewModel: YouTubeBrowseViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

    val browseResult by viewModel.result.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)

    val sortedSections = remember(browseResult) { browseResult?.presentationSections().orEmpty() }

    val gridState = rememberLazyGridState()
    val frostBackdrop = rememberFrostBackdrop()

    Box(modifier = Modifier.fillMaxSize()) {
        IridePageLayout(
            state = gridState,
            columns =
                GridCells.Adaptive(
                    minSize = SharedBrowseGridMetrics.minimumCellSize(
                        thumbnailHeight = GridThumbnailHeight,
                        largeItems = gridItemSize == GridItemSize.BIG,
                    )
                ),
            title = browseResult?.title.orEmpty(),
            showTopBar = true,
            navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
            bottomPadding =
                LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
        ) {
            sharedBrowseGridContent(
                sections =
                    sortedSections.map { section ->
                        SharedBrowseGridSection(
                            keyPrefix = "yt_browse",
                            items = section.items,
                            title = section.title,
                        )
                    },
                showPlaceholders = browseResult == null,
                itemKey = { it.id },
                placeholderContent = {
                    ShimmerHost {
                        GridItemPlaceHolder(fillMaxWidth = true)
                    }
                },
                sectionHeading = { title -> NavigationTitle(title = title) },
            ) { item, animatedModifier ->
                    YouTubeGridItem(
                        item = item,
                        isActive =
                            when (item) {
                                is SongItem -> mediaMetadata?.id == item.id
                                is AlbumItem -> mediaMetadata?.album?.id == item.id
                                else -> false
                            },
                        isPlaying = isPlaying,
                        fillMaxWidth = true,
                        coroutineScope = coroutineScope,
                        modifier =
                            animatedModifier.mikasaFolioCombinedClickable(
                                    explicitTrack = item.isExplicitSong(),
                                    onClick = {
                                        when (item) {
                                            is SongItem -> {
                                                if (item.id == mediaMetadata?.id) {
                                                    playerConnection.togglePlayPause()
                                                } else {
                                                    playerConnection.startRadioForSong(
                                                        item.toMediaMetadata()
                                                    )
                                                }
                                            }

                                            is AlbumItem -> {
                                                navController.navigate(AppRoutes.album(item.id))
                                            }

                                            is ArtistItem -> {
                                                navController.navigate(AppRoutes.artist(item.id))
                                            }

                                            is PlaylistItem -> {
                                                navController.navigate(AppRoutes.onlinePlaylist(item.id))
                                            }

                                            is PodcastItem -> {
                                                navController.navigate(AppRoutes.onlinePodcast(item.id))
                                            }

                                            is EpisodeItem -> {
                                                if (item.id == mediaMetadata?.id) {
                                                    playerConnection.togglePlayPause()
                                                } else {
                                                    playerConnection.startRadioForSong(
                                                        item.toMediaMetadata()
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onLongClick = {
                                        menuState.show(
                                            anchored = true,
                                        ) {
                                            when (item) {
                                                is SongItem -> {
                                                    YouTubeSongMenu(
                                                        song = item,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }

                                                is AlbumItem -> {
                                                    YouTubeAlbumMenu(
                                                        albumItem = item,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }

                                                is ArtistItem -> {
                                                    YouTubeArtistMenu(
                                                        artist = item,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }

                                                is PlaylistItem -> {
                                                    YouTubePlaylistMenu(
                                                        playlist = item,
                                                        coroutineScope = coroutineScope,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }

                                                is PodcastItem -> {
                                                    YouTubePlaylistMenu(
                                                        playlist = item.asPlaylistItem(),
                                                        coroutineScope = coroutineScope,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }

                                                is EpisodeItem -> {
                                                    YouTubeSongMenu(
                                                        song = item.asSongItem(),
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            }
                                        }
                                    },
                                ),
                    )
            }
        }
    }
}
