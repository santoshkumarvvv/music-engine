package com.metrolist.innertube.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.MikasaAlbumCard
import com.metrolist.innertube.ui.components.MikasaArtistCard
import com.metrolist.innertube.ui.components.MikasaChipShelf
import com.metrolist.innertube.ui.components.MikasaSectionHeader
import com.metrolist.innertube.ui.components.MikasaSongRow
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.viewmodels.OnlineSearchViewModel
import com.metrolist.innertubex.pages.SearchFilter

private enum class MikasaSearchTabFilter(val label: String, val filter: SearchFilter?) {
    SONGS("Songs", SearchFilter.SONGS),
    ARTISTS("Artists", SearchFilter.ARTISTS),
    ALBUMS("Albums", SearchFilter.ALBUMS),
    PLAYLISTS("Playlists", SearchFilter.COMMUNITY_PLAYLISTS),
}

/**
 * Metrolist-inspired Search screen with pill-shaped rounded search input, filter chips,
 * recent search history, horizontal Artists/Albums results, and playable Songs list.
 */
@Composable
fun MikasaSearchScreen(
    searchHistory: List<String>,
    playerState: PlayerUiState,
    starredVideoIds: Set<String>,
    bottomContentPadding: Dp,
    onSaveHistory: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onToggleStar: (TrackItem) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
    viewModel: OnlineSearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val vmFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()
    val vmHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val effectiveHistory = remember(vmHistory, searchHistory) {
        (vmHistory + searchHistory).distinct().take(15)
    }
    val selectedFilter = MikasaSearchTabFilter.entries.firstOrNull { it.filter == vmFilter }
    var activeAlbumSheet by remember { mutableStateOf<AlbumCardData?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        // Screen Header
        Text(
            text = "Search",
            style = MaterialTheme.typography.headlineLarge,
            color = MikasaColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        )

        // Pill Search Bar (Metrolist SearchBar aesthetic in Obsidian & Gold)
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MikasaColors.SurfaceElevated,
            border = BorderStroke(
                width = 1.dp,
                color = if (query.isNotEmpty()) MikasaColors.GoldPrimary else MikasaColors.BorderSubtle,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = MikasaColors.GoldPrimary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search songs, artists, albums…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MikasaColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = {
                            viewModel.onQueryChange(it, immediate = false)
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MikasaColors.TextPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        cursorBrush = SolidColor(MikasaColors.GoldBright),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                val trimmed = query.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSaveHistory(trimmed)
                                    viewModel.submitQuery(trimmed)
                                }
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearQuery() },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = MikasaColors.TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Filter Chips (All / Songs / Artists / Albums / Playlists)
        MikasaChipShelf(
            options = MikasaSearchTabFilter.entries,
            selectedOption = selectedFilter,
            onSelectionChange = { viewModel.selectFilter(it?.filter) },
            label = { it.label },
            allLabel = "All",
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                query.isBlank() -> {
                    // Recent Search History (like Metrolist SearchScreen)
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (effectiveHistory.isNotEmpty()) {
                            item(key = "history_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Recent searches",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MikasaColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = {
                                        viewModel.clearHistory()
                                        onClearHistory()
                                    }) {
                                        Text("Clear", color = MikasaColors.GoldPrimary)
                                    }
                                }
                            }
                            itemsIndexed(effectiveHistory, key = { i, q -> "hist_${i}_${q}" }) { _, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.submitQuery(item)
                                            keyboardController?.hide()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MikasaColors.TextMuted,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MikasaColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    IconButton(
                                        onClick = {
                                            viewModel.removeQuery(item)
                                            onRemoveHistory(item)
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove",
                                            tint = MikasaColors.TextMuted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.onQueryChange(item, immediate = false) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NorthWest,
                                            contentDescription = "Insert",
                                            tint = MikasaColors.GoldPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        } else {
                            item(key = "search_empty_prompt") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 80.dp, start = 28.dp, end = 28.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = MikasaColors.GoldDim,
                                            modifier = Modifier.size(48.dp),
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Search any song, artist, album or playlist on YouTube Music",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MikasaColors.TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MikasaColors.GoldPrimary)
                    }
                }

                errorMsg != null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Search failed: $errorMsg",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MikasaColors.ErrorRed,
                        )
                    }
                }

                else -> {
                    val res = searchResult
                    val tracks = res?.tracks.orEmpty()
                    val artists = res?.artists.orEmpty()
                    val albums = res?.albums.orEmpty()

                    if (tracks.isEmpty() && artists.isEmpty() && albums.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No results found for \"$query\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MikasaColors.TextSecondary,
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (artists.isNotEmpty()) {
                                item(key = "search_artists") {
                                    Column {
                                        MikasaSectionHeader(title = "Artists")
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        ) {
                                            itemsIndexed(artists, key = { i, a -> "search_artist_${i}_${a.browseId ?: a.name}" }) { _, artist ->
                                                MikasaArtistCard(
                                                    artist = artist,
                                                    avatarSize = 84.dp,
                                                    onClick = {
                                                        onSaveHistory(query.trim())
                                                        onOpenArtist(artist)
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (albums.isNotEmpty()) {
                                item(key = "search_albums") {
                                    Column {
                                        MikasaSectionHeader(title = "Albums & Playlists")
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            itemsIndexed(albums, key = { i, a -> "search_album_${i}_${a.id}" }) { _, album ->
                                                MikasaAlbumCard(
                                                    album = album,
                                                    cardWidth = 136.dp,
                                                    onClick = {
                                                        onSaveHistory(query.trim())
                                                        activeAlbumSheet = album
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (tracks.isNotEmpty()) {
                                item(key = "search_songs_header") {
                                    MikasaSectionHeader(title = "Songs")
                                }
                                itemsIndexed(tracks, key = { index, t -> "search_track_${index}_${t.videoId}" }) { index, track ->
                                    Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                                        MikasaSongRow(
                                            track = track,
                                            isActive = playerState.currentTrack?.videoId == track.videoId,
                                            isPlaying = playerState.isPlaying,
                                            isStarred = track.videoId in starredVideoIds,
                                            onClick = {
                                                onSaveHistory(query.trim())
                                                onPlayTracks(tracks, index)
                                            },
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

    val selectedAlbum = activeAlbumSheet
    if (selectedAlbum != null) {
        MikasaCollectionTracksSheet(
            album = selectedAlbum,
            playerState = playerState,
            starredVideoIds = starredVideoIds,
            onDismiss = { activeAlbumSheet = null },
            onPlayTracks = onPlayTracks,
            onToggleStar = onToggleStar,
            onSongMoreClick = onSongMoreClick,
        )
    }
}
