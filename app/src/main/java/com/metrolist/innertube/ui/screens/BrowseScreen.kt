/** Metrolist Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import com.metrolist.innertube.ui.component.irideFolioCombinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.metrolist.innertube.innertube.models.AlbumItem
import com.metrolist.innertube.innertube.models.ArtistItem
import com.metrolist.innertube.innertube.models.PlaylistItem
import com.metrolist.innertube.LocalPlayerAwareWindowInsets
import com.metrolist.innertube.LocalPlayerConnection
import com.metrolist.innertube.constants.GridItemSize
import com.metrolist.innertube.constants.GridItemsSizeKey
import com.metrolist.innertube.constants.GridThumbnailHeight
import com.metrolist.innertube.constants.MainTopGradientKey
import com.metrolist.innertube.constants.PlayerBackgroundStyle
import com.metrolist.innertube.constants.PlayerBackgroundStyleKey
import com.metrolist.innertube.ui.component.gestureNavigationEnabled
import com.metrolist.innertube.ui.component.IridePageBackButton
import com.metrolist.innertube.ui.component.IridePageLayout
import com.metrolist.innertube.ui.component.LocalMenuState
import com.metrolist.innertube.ui.component.TopScreenGradientBackground
import com.metrolist.innertube.ui.component.YouTubeGridItem
import com.metrolist.innertube.ui.component.rememberFrostBackdrop
import com.metrolist.innertube.ui.component.shimmer.GridItemPlaceHolder
import com.metrolist.innertube.ui.component.shimmer.ShimmerHost
import com.metrolist.innertube.ui.menu.YouTubeAlbumMenu
import com.metrolist.innertube.ui.menu.YouTubeArtistMenu
import com.metrolist.innertube.ui.menu.YouTubePlaylistMenu
import com.metrolist.innertube.utils.rememberEnumPreference
import com.metrolist.innertube.utils.rememberPreference
import com.metrolist.innertube.viewmodels.BrowseViewModel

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
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

    val title by viewModel.title.collectAsState()
    val items by viewModel.items.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)

    val mainTopGradient by rememberPreference(MainTopGradientKey, defaultValue = true)
    val playerBackgroundStyle by
        rememberEnumPreference(
            PlayerBackgroundStyleKey,
            defaultValue = PlayerBackgroundStyle.BETTER_ANIMATED_GRADIENT,
        )

    val gridState = rememberLazyGridState()
    val frostBackdrop = rememberFrostBackdrop()

    Box(modifier = Modifier.fillMaxSize()) {
        IridePageLayout(
            background = {
                if (mainTopGradient) {
                    TopScreenGradientBackground(
                        mediaMetadata = mediaMetadata,
                        playerBackground = playerBackgroundStyle,
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                }
            },
            state = gridState,
            columns =
                GridCells.Adaptive(
                    minSize =
                        GridThumbnailHeight +
                            if (gridItemSize == GridItemSize.BIG) 24.dp else (-24).dp
                ),
            title = title ?: "",
            showTopBar = true,
            navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
            bottomPadding =
                LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
        ) {
            items?.let { items ->
                items(
                    items = items.distinctBy { it.id },
                    key = { "browse_${it.id}" },
                ) { item ->
                    YouTubeGridItem(
                        item = item,
                        isPlaying = isPlaying,
                        fillMaxWidth = true,
                        coroutineScope = coroutineScope,
                        modifier =
                            Modifier.irideFolioCombinedClickable(
                                onClick = {
                                    when (item) {
                                        is AlbumItem -> {
                                            navController.navigate("album/${item.id}")
                                        }

                                        is PlaylistItem -> {
                                            navController.navigate("online_playlist/${item.id}")
                                        }

                                        is ArtistItem -> {
                                            navController.navigate("artist/${item.id}")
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

                if (items.isEmpty()) {
                    items(8) {
                        ShimmerHost {
                            GridItemPlaceHolder(fillMaxWidth = true)
                        }
                    }
                }
            }
        }
    }
}
