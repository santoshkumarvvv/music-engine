/** Mikasa Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package com.mikasa.music.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.mikasa.music.ui.component.irideFolioCombinedClickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.R
import com.mikasa.music.constants.CONTENT_TYPE_LIST
import com.mikasa.music.constants.MainTopGradientKey
import com.mikasa.music.db.entities.Album
import com.mikasa.music.db.entities.Artist
import com.mikasa.music.db.entities.Playlist
import com.mikasa.music.db.entities.Song
import com.mikasa.music.extensions.toMediaItem
import com.mikasa.music.playback.queues.ListQueue
import com.mikasa.music.ui.component.AlbumGridItem
import com.mikasa.music.ui.component.AlbumListItem
import com.mikasa.music.ui.component.ArtistGridItem
import com.mikasa.music.ui.component.ArtistListItem
import com.mikasa.music.ui.component.ChipsRow
import com.mikasa.music.ui.component.EmptyPlaceholder
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.searchGenreChipsGridItems
import com.mikasa.music.ui.component.DefaultSearchGenreChips
import com.mikasa.music.ui.component.LibraryListPage
import com.mikasa.music.ui.component.LibraryPageMenuAction
import com.mikasa.music.ui.component.SongMenuIconButton
import com.mikasa.music.ui.component.LocalMenuState
import com.mikasa.music.ui.component.NavigationTitle
import com.mikasa.music.ui.component.PlaylistGridItem
import com.mikasa.music.ui.component.PlaylistListItem
import com.mikasa.music.ui.component.SongGridItem
import com.mikasa.music.ui.component.SongListItem
import com.mikasa.music.ui.menu.AlbumMenu
import com.mikasa.music.ui.menu.ArtistMenu
import com.mikasa.music.ui.menu.PlaylistMenu
import com.mikasa.music.ui.menu.SongMenu
import com.mikasa.music.utils.rememberPreference
import com.mikasa.music.viewmodels.LocalFilter
import com.mikasa.music.viewmodels.LocalSearchViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.drop

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LocalSearchScreen(
    query: String,
    navController: NavController,
    onDismiss: () -> Unit,
    isFromCache: Boolean = false,
    pureBlack: Boolean,
    header: (@Composable () -> Unit)? = null,
    onScrollChanged: (Boolean) -> Unit = {},
    pageMenuSections: List<List<LibraryPageMenuAction>> = emptyList(),
    lazyListState: LazyListState = rememberLazyListState(),
    onSelectGenre: ((String) -> Unit)? = null,
    viewModel: LocalSearchViewModel = hiltViewModel(),
) {
    val queueSearchedSongsStr = stringResource(R.string.queue_searched_songs)
    val keyboardController = LocalSoftwareKeyboardController.current
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

    val searchFilter by viewModel.filter.collectAsState()
    val result by viewModel.result.collectAsState()

    val mainTopGradient by rememberPreference(MainTopGradientKey, defaultValue = true)

    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.firstVisibleItemIndex > 0 }.collect(onScrollChanged)
    }

    LaunchedEffect(Unit) {
        if (header != null) return@LaunchedEffect
        snapshotFlow { lazyListState.firstVisibleItemScrollOffset }
            .drop(1)
            .collect {
                keyboardController?.hide()
            }
    }

    LaunchedEffect(query) {
        viewModel.query.value = query
    }

    val configuration = LocalWindowInfo.current
    val isLandscape = configuration.containerSize.width > configuration.containerSize.height

    val chipsRow: @Composable () -> Unit = {
        ChipsRow(
            chips =
                listOf(
                    LocalFilter.ALL to stringResource(R.string.filter_smart_search),
                    LocalFilter.SONG to stringResource(R.string.filter_songs),
                    LocalFilter.ALBUM to stringResource(R.string.filter_albums),
                    LocalFilter.ARTIST to stringResource(R.string.filter_artists),
                    LocalFilter.PLAYLIST to stringResource(R.string.filter_playlists),
                    LocalFilter.DOWNLOAD to stringResource(R.string.filter_downloaded),
                ),
            currentValue = searchFilter,
            onValueUpdate = { viewModel.filter.value = it },
            horizontalPadding = 20.dp,
            useIrideStyle = true,
        )
    }

    if (header != null) {
        IridePageLayout(
            titleRes = R.string.search,
            state = lazyListState,
            bottomPadding =
                LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
            showTopBar = true,
            contentHorizontalPadding = 0.dp,
            menuSections = pageMenuSections,
            modifier =
                Modifier.fillMaxSize()
                    .background(
                        when {
                            pureBlack -> Color.Black
                            mainTopGradient -> Color.Transparent
                            else -> MaterialTheme.colorScheme.background
                        }
                    )
                    .let { base ->
                        if (isLandscape) {
                            base.windowInsetsPadding(
                                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
                            )
                        } else {
                            base
                        }
                    },
        ) {
            item(key = "search_header") { header() }
            item(key = "local_search_chips") { chipsRow() }
            if (query.isBlank() && onSelectGenre != null) {
                searchGenreChipsGridItems(
                    genres = DefaultSearchGenreChips,
                    onGenreClick = onSelectGenre,
                )
            }
            localSearchResultItems(
                result = result,
                navController = navController,
                menuState = menuState,
                onDismiss = onDismiss,
                isFromCache = isFromCache,
                isPlaying = isPlaying,
                mediaMetadata = mediaMetadata,
                queueSearchedSongsStr = queueSearchedSongsStr,
                onFilterChange = { viewModel.filter.value = it },
                playerConnection = playerConnection,
                coroutineScope = coroutineScope,
                haptic = haptic,
                useIrideStyle = true,
            )
        }
        return
    }

    IridePageLayout(
        titleRes = R.string.search,
        state = lazyListState,
        modifier =
            Modifier.fillMaxSize()
                .background(
                    when {
                        pureBlack -> Color.Black
                        mainTopGradient -> Color.Transparent
                        else -> MaterialTheme.colorScheme.background
                    }
                )
                .let { base ->
                    if (isLandscape) {
                        base.windowInsetsPadding(
                            WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
                        )
                    } else {
                        base
                    }
                },
        bottomPadding =
            LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
    ) {
        item(key = "local_search_chips") { chipsRow() }

        localSearchResultItems(
            result = result,
            navController = navController,
            menuState = menuState,
            onDismiss = onDismiss,
            isFromCache = isFromCache,
            isPlaying = isPlaying,
            mediaMetadata = mediaMetadata,
            queueSearchedSongsStr = queueSearchedSongsStr,
            onFilterChange = { viewModel.filter.value = it },
            playerConnection = playerConnection,
            coroutineScope = coroutineScope,
            haptic = haptic,
            useIrideStyle = true,
        )
    }
}

private fun LazyListScope.localSearchResultItems(
    result: com.mikasa.music.viewmodels.LocalSearchResult,
    navController: NavController,
    menuState: com.mikasa.music.ui.component.MenuState,
    onDismiss: () -> Unit,
    isFromCache: Boolean,
    isPlaying: Boolean,
    mediaMetadata: com.mikasa.music.models.MediaMetadata?,
    queueSearchedSongsStr: String,
    onFilterChange: (LocalFilter) -> Unit,
    playerConnection: com.mikasa.music.playback.PlayerConnection,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    haptic: HapticFeedback,
    useIrideStyle: Boolean = false,
) {
    if (result.filter == LocalFilter.ALL) {
        result.map.forEach { (filter, items) ->
            item(key = "title_$filter") {
                NavigationTitle(
                    title =
                        stringResource(
                            when (filter) {
                                LocalFilter.SONG -> R.string.filter_songs
                                LocalFilter.ALBUM -> R.string.filter_albums
                                LocalFilter.ARTIST -> R.string.filter_artists
                                LocalFilter.PLAYLIST -> R.string.filter_playlists
                                LocalFilter.ALL,
                                LocalFilter.DOWNLOAD -> error("")
                            }
                        ),
                    useIrideStyle = useIrideStyle,
                    onClick = { onFilterChange(filter) },
                )
            }

            item(key = "row_$filter") {
                LazyRow(
                    contentPadding =
                        PaddingValues(
                            start = if (useIrideStyle) 20.dp else 16.dp,
                            end = 8.dp,
                        )
                ) {
                    items(
                        items = items.distinctBy { it.id },
                        key = { "search_local_grid_${it.id}" },
                    ) { item ->
                        when (item) {
                            is Song ->
                                SongGridItem(
                                    song = item,
                                    isActive = item.id == mediaMetadata?.id,
                                    isPlaying = isPlaying,
                                    modifier =
                                        Modifier.irideFolioCombinedClickable(
                                            onClick = {
                                                if (item.id == mediaMetadata?.id) {
                                                    playerConnection.togglePlayPause()
                                                } else {
                                                    val songs =
                                                        result.map
                                                            .getOrDefault(
                                                                LocalFilter.SONG,
                                                                emptyList(),
                                                            )
                                                            .filterIsInstance<Song>()
                                                            .map { it.toMediaItem() }
                                                    playerConnection.playQueue(
                                                        ListQueue(
                                                            title = queueSearchedSongsStr,
                                                            items = songs,
                                                            startIndex =
                                                                songs.indexOfFirst {
                                                                    it.mediaId == item.id
                                                                },
                                                        )
                                                    )
                                                }
                                            },
                                            onLongClick = {
                                                menuState.show(anchored = true) {
                                                    SongMenu(
                                                        originalSong = item,
                                                        navController = navController,
                                                        onDismiss = {
                                                            onDismiss()
                                                            menuState.dismiss()
                                                        },
                                                        isFromCache = isFromCache,
                                                    )
                                                }
                                            },
                                        ),
                                )

                            is Album ->
                                AlbumGridItem(
                                    album = item,
                                    isActive = item.id == mediaMetadata?.album?.id,
                                    isPlaying = isPlaying,
                                    coroutineScope = coroutineScope,
                                    modifier =
                                        Modifier.irideFolioCombinedClickable(
                                            onClick = {
                                                onDismiss()
                                                navController.navigate("album/${item.id}")
                                            },
                                            onLongClick = {
                                                menuState.show(anchored = true) {
                                                    AlbumMenu(
                                                        originalAlbum = item,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ),
                                )

                            is Artist ->
                                ArtistGridItem(
                                    artist = item,
                                    modifier =
                                        Modifier.irideFolioCombinedClickable(
                                            onClick = {
                                                onDismiss()
                                                navController.navigate("artist/${item.id}")
                                            },
                                            onLongClick = {
                                                menuState.show(anchored = true) {
                                                    ArtistMenu(
                                                        originalArtist = item,
                                                        coroutineScope = coroutineScope,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ),
                                )

                            is Playlist ->
                                PlaylistGridItem(
                                    playlist = item,
                                    modifier =
                                        Modifier.irideFolioCombinedClickable(
                                            onClick = {
                                                onDismiss()
                                                navController.navigate("local_playlist/${item.id}")
                                            },
                                            onLongClick = {
                                                menuState.show(anchored = true) {
                                                    PlaylistMenu(
                                                        playlist = item,
                                                        coroutineScope = coroutineScope,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ),
                                )
                        }
                    }
                }
            }
        }

        if (result.query.isNotEmpty() && result.map.isEmpty()) {
            item(key = "no_result") {
                EmptyPlaceholder(
                    icon = R.drawable.search,
                    text = stringResource(R.string.no_results_found),
                )
            }
        }
        return
    }

    result.map.forEach { (_, items) ->
        items(
            items = items.distinctBy { it.id },
            key = { "search_local_${it.id}" },
            contentType = { CONTENT_TYPE_LIST },
        ) { item ->
            when (item) {
                is Song -> {
                    SongListItem(
                        song = item,
                        isActive = item.id == mediaMetadata?.id,
                        isPlaying = isPlaying,
                        trailingContent = {
                            SongMenuIconButton(
                                onClick = {
                                    menuState.show(anchored = true) {
                                        SongMenu(
                                            originalSong = item,
                                            navController = navController,
                                            onDismiss = {
                                                onDismiss()
                                                menuState.dismiss()
                                            },
                                            isFromCache = isFromCache,
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = null,
                                )
                            }
                        },
                        modifier =
                            Modifier.irideFolioCombinedClickable(
                                    onClick = {
                                        if (item.id == mediaMetadata?.id) {
                                            playerConnection.togglePlayPause()
                                        } else {
                                            val songs =
                                                result.map
                                                    .getOrDefault(LocalFilter.SONG, emptyList())
                                                    .filterIsInstance<Song>()
                                                    .map { it.toMediaItem() }
                                            playerConnection.playQueue(
                                                ListQueue(
                                                    title = queueSearchedSongsStr,
                                                    items = songs,
                                                    startIndex =
                                                        songs.indexOfFirst {
                                                            it.mediaId == item.id
                                                        },
                                                )
                                            )
                                        }
                                    },
                                    onLongClick = {
                                        menuState.show(anchored = true) {
                                            SongMenu(
                                                originalSong = item,
                                                navController = navController,
                                                onDismiss = {
                                                    onDismiss()
                                                    menuState.dismiss()
                                                },
                                                isFromCache = isFromCache,
                                            )
                                        }
                                    },
                                )
                                .animateItem(),
                    )
                }

                is Album -> {
                    AlbumListItem(
                        album = item,
                        isActive = item.id == mediaMetadata?.album?.id,
                        isPlaying = isPlaying,
                        modifier =
                            Modifier.clickable {
                                    onDismiss()
                                    navController.navigate("album/${item.id}")
                                }
                                .animateItem(),
                    )
                }

                is Artist -> {
                    ArtistListItem(
                        artist = item,
                        modifier =
                            Modifier.clickable {
                                    onDismiss()
                                    navController.navigate("artist/${item.id}")
                                }
                                .animateItem(),
                    )
                }

                is Playlist -> {
                    PlaylistListItem(
                        playlist = item,
                        modifier =
                            Modifier.clickable {
                                    onDismiss()
                                    navController.navigate("local_playlist/${item.id}")
                                }
                                .animateItem(),
                    )
                }
            }
        }
    }

    if (result.query.isNotEmpty() && result.map.isEmpty()) {
        item(key = "no_result") {
            EmptyPlaceholder(
                icon = R.drawable.search,
                text = stringResource(R.string.no_results_found),
            )
        }
    }
}
