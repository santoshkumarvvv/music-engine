/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iride.innertube.YouTube
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.Artist
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.filterYoutubeShorts
import com.iride.innertube.utils.completed
import com.mikasa.music.constants.HideYoutubeShortsKey
import com.mikasa.music.db.MusicDatabase
import com.mikasa.music.shared.logic.SharedLogicBridge
import com.mikasa.music.ui.utils.resize
import com.mikasa.music.utils.NetworkConnectivityObserver
import com.mikasa.music.utils.dataStore
import com.mikasa.music.utils.get
import com.mikasa.music.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AccountContentType {
    PLAYLISTS, ALBUMS, ARTISTS, PODCASTS
}

@HiltViewModel
@OptIn(FlowPreview::class)
class AccountViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
    private val networkConnectivity: NetworkConnectivityObserver,
) : ViewModel() {
    private var refreshJob: Job? = null
    val playlists = MutableStateFlow<List<PlaylistItem>?>(null)
    val albums = MutableStateFlow<List<AlbumItem>?>(null)
    val artists = MutableStateFlow<List<ArtistItem>?>(null)
    val sePlaylist = MutableStateFlow<PlaylistItem?>(null)
    val rdpnPlaylist = MutableStateFlow<PlaylistItem?>(null)
    val isSignedIn = MutableStateFlow(!YouTube.cookie.isNullOrBlank())
    val isLoading = MutableStateFlow(true)
    val podcastPlaylists = database.subscribedPodcasts()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val podcastChannels = MutableStateFlow<List<ArtistItem>>(emptyList())
    val selectedContentType = MutableStateFlow(AccountContentType.PLAYLISTS)

    private suspend fun <T> withRetry(maxRetries: Int = 2, block: suspend () -> T): T? {
        var retryDelay = 700L
        var lastError: Exception? = null
        for (attempt in 0 until maxRetries) {
            try {
                return block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                if (attempt < maxRetries - 1) {
                    delay(retryDelay)
                    retryDelay *= 2
                }
            }
        }
        lastError?.let { reportException(it) }
        return null
    }

    private suspend fun localPlaylists(): List<PlaylistItem> =
        runCatching {
            database.playlistsByCreateDateAsc().first().asReversed().map { pl ->
                PlaylistItem(
                    id = pl.id,
                    title = pl.playlist.name,
                    author = null,
                    songCountText = if (pl.songCount > 0) "${pl.songCount}" else null,
                    thumbnail = pl.thumbnails.firstOrNull() ?: pl.playlist.thumbnailUrl,
                    playEndpoint = null,
                    shuffleEndpoint = null,
                    radioEndpoint = null,
                )
            }
        }.getOrDefault(emptyList())

    private suspend fun localAlbums(): List<AlbumItem> =
        runCatching {
            database.albumsByPlayTimeAsc().first().asReversed().map { al ->
                AlbumItem(
                    browseId = al.id,
                    playlistId = al.album.playlistId ?: al.id,
                    title = al.title,
                    artists = al.artists.map { Artist(name = it.name, id = it.id) },
                    year = al.album.year,
                    thumbnail = al.thumbnailUrl.orEmpty(),
                    explicit = false,
                )
            }
        }.getOrDefault(emptyList())

    private suspend fun localArtists(): List<ArtistItem> =
        runCatching {
            database.artistsByPlayTimeAsc().first().asReversed().map { ar ->
                ArtistItem(
                    id = ar.id,
                    title = ar.artist.name,
                    thumbnail = ar.artist.thumbnailUrl?.resize(544, 544),
                    shuffleEndpoint = null,
                    radioEndpoint = null,
                )
            }
        }.getOrDefault(emptyList())

    private suspend fun loadPlaylists(hideYoutubeShorts: Boolean) {
        val local = localPlaylists()
        if (!YouTube.cookie.isNullOrBlank()) {
            val remotePage = withRetry {
                YouTube.library("FEmusic_liked_playlists").completed().getOrThrow()
            }
            if (remotePage != null) {
                val all = remotePage.items.filterIsInstance<PlaylistItem>()
                sePlaylist.value = all.find { it.id == "SE" }
                val remote = all.filterNot { it.id == "SE" }.filterYoutubeShorts(hideYoutubeShorts)
                playlists.value = (remote + local).distinctBy { it.id }
                return
            }
        }
        val publicFallback = if (local.isEmpty()) {
            SharedLogicBridge.fetchFallbackHomePage()
                ?.sections.orEmpty()
                .flatMap { it.items }
                .filterIsInstance<PlaylistItem>()
                .distinctBy { it.id }
        } else {
            emptyList()
        }
        playlists.value = (local + publicFallback).distinctBy { it.id }
    }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            isLoading.value = true
            isSignedIn.value = !YouTube.cookie.isNullOrBlank()
            val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, false)

            // Hydrate immediately from local Room DB so lists are never stuck null.
            playlists.value = playlists.value ?: localPlaylists()
            albums.value = albums.value ?: localAlbums()
            artists.value = artists.value ?: localArtists()

            val jobs = listOf(
                launch(Dispatchers.IO) { loadPlaylists(hideYoutubeShorts) },
                launch(Dispatchers.IO) {
                    val local = localAlbums()
                    val remote = if (!YouTube.cookie.isNullOrBlank()) {
                        withRetry { YouTube.library("FEmusic_liked_albums").completed().getOrThrow() }
                            ?.items?.filterIsInstance<AlbumItem>().orEmpty()
                    } else emptyList()
                    val fallback = if (local.isEmpty() && remote.isEmpty()) {
                        SharedLogicBridge.fetchFallbackExplorePage()?.newReleaseAlbums.orEmpty()
                    } else emptyList()
                    albums.value = (remote + local + fallback).distinctBy { it.id }
                },
                launch(Dispatchers.IO) {
                    val local = localArtists()
                    val remote = if (!YouTube.cookie.isNullOrBlank()) {
                        withRetry { YouTube.library("FEmusic_library_corpus_artists").completed().getOrThrow() }
                            ?.items?.filterIsInstance<ArtistItem>()
                            ?.map { it.copy(thumbnail = it.thumbnail?.resize(544, 544)) }
                            .orEmpty()
                    } else emptyList()
                    val fallback = if (local.isEmpty() && remote.isEmpty()) {
                        SharedLogicBridge.fetchFallbackHomePage()
                            ?.sections.orEmpty()
                            .flatMap { it.items }
                            .filterIsInstance<ArtistItem>()
                    } else emptyList()
                    artists.value = (remote + local + fallback).distinctBy { it.id }
                },
                launch(Dispatchers.IO) {
                    if (!YouTube.cookie.isNullOrBlank()) {
                        withRetry { YouTube.newEpisodesPlaylistInfo().getOrThrow() }
                            ?.let { rdpnPlaylist.value = it }
                    }
                },
                launch(Dispatchers.IO) {
                    if (!YouTube.cookie.isNullOrBlank()) {
                        withRetry { YouTube.libraryPodcastChannels().getOrThrow() }
                            ?.let { podcastChannels.value = it.items.filterIsInstance<ArtistItem>() }
                    }
                },
            )
            jobs.forEach { it.join() }
            isLoading.value = false
        }
    }

    init {
        refresh()
        viewModelScope.launch {
            networkConnectivity.networkChanged.debounce(1_000L).collect {
                if (networkConnectivity.networkStatus.value) refresh()
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            context.dataStore.data
                .map { it[HideYoutubeShortsKey] ?: false }
                .distinctUntilChanged()
                .collect { hide ->
                    if (playlists.value != null) {
                        loadPlaylists(hide)
                    }
                }
        }
    }

    fun setSelectedContentType(contentType: AccountContentType) {
        selectedContentType.value = contentType
    }
}
