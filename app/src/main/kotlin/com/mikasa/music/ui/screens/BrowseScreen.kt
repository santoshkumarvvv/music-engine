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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.PlaylistItem
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.constants.GridItemSize
import com.mikasa.music.constants.GridItemsSizeKey
import com.mikasa.music.constants.GridThumbnailHeight
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.LocalMenuState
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
import com.mikasa.music.utils.rememberEnumPreference
import com.mikasa.music.viewmodels.BrowseViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    navController: NavController,
    browseId: String?,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()

    val title by viewModel.title.collectAsState()
    val items by viewModel.items.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)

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
            title = title ?: "",
            showTopBar = true,
            navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
            bottomPadding =
                LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
        ) {
            sharedBrowseGridContent(
                sections =
                    items?.let { browseItems ->
                        listOf(
                            SharedBrowseGridSection(
                                keyPrefix = "browse",
                                items = browseItems.distinctBy { it.id },
                            ),
                        )
                    }.orEmpty(),
                showPlaceholders = items?.isEmpty() == true,
                itemKey = { it.id },
                animateItems = false,
                placeholderContent = {
                    ShimmerHost {
                        GridItemPlaceHolder(fillMaxWidth = true)
                    }
                },
            ) { item, gridModifier ->
                    YouTubeGridItem(
                        item = item,
                        isPlaying = isPlaying,
                        fillMaxWidth = true,
                        coroutineScope = coroutineScope,
                        modifier =
                            gridModifier.mikasaFolioCombinedClickable(
                                explicitTrack = item.isExplicitSong(),
                                onClick = {
                                    when (item) {
                                        is AlbumItem -> {
                                            navController.navigate(AppRoutes.album(item.id))
                                        }

                                        is PlaylistItem -> {
                                            navController.navigate(AppRoutes.onlinePlaylist(item.id))
                                        }

                                        is ArtistItem -> {
                                            navController.navigate(AppRoutes.artist(item.id))
                                        }

                                        else -> {}
                                    }
                                },
                                onLongClick = {
                                    menuState.show(anchored = true) {
                                        when (item) {
                                            is AlbumItem -> {
                                                YouTubeAlbumMenu(
                                                    albumItem = item,
                                                    navController = navController,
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

                                            is ArtistItem -> {
                                                YouTubeArtistMenu(
                                                    artist = item,
                                                    onDismiss = menuState::dismiss,
                                                )
                                            }

                                            else -> {}
                                        }
                                    }
                                },
                            ),
                    )
            }
        }
    }
}
