package com.mikasa.music.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iride.innertube.YouTube
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.filterYoutubeShorts
import com.iride.innertube.utils.completed
import com.mikasa.music.constants.HideYoutubeShortsKey
import com.mikasa.music.constants.PlaylistSortType
import com.mikasa.music.db.MusicDatabase
import com.mikasa.music.db.entities.PodcastEntity
import com.mikasa.music.repository.DailyChartRepository
import com.mikasa.music.ui.utils.resize
import com.mikasa.music.ui.screens.account.AccountContentType
import com.mikasa.music.utils.dataStore
import com.mikasa.music.utils.get
import com.mikasa.music.utils.reportException
import com.mikasa.music.utils.NetworkConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class)
class AccountViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    database: MusicDatabase,
    charts: DailyChartRepository,
    private val networkConnectivity: NetworkConnectivityObserver,
) : ViewModel() {
    private var refreshJob: Job? = null
    val playlists = MutableStateFlow<List<PlaylistItem>?>(null)
    val savedCharts = charts.withChartUpdates(
        database.playlists(PlaylistSortType.CREATE_DATE, descending = true)
            .map { rows -> rows.filter { it.playlist.generated != null } },
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val albums = MutableStateFlow<List<AlbumItem>?>(null)
    val artists = MutableStateFlow<List<ArtistItem>?>(null)
    val sePlaylist = MutableStateFlow<PlaylistItem?>(null)
    val rdpnPlaylist = MutableStateFlow<PlaylistItem?>(null)
    val podcastPlaylists = database.subscribedPodcasts()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val podcastChannels = MutableStateFlow<List<ArtistItem>>(emptyList())

    val selectedContentType = MutableStateFlow(AccountContentType.PLAYLISTS)

    private suspend fun <T> withRetry(maxRetries: Int = 3, block: suspend () -> T): T? {
        var retryDelay = 1000L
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

    private suspend fun loadPlaylists() {
        val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, false)
        withRetry {
            YouTube.library("FEmusic_liked_playlists").completed().getOrThrow()
        }?.let { page ->
            val all = page.items.filterIsInstance<PlaylistItem>()
            sePlaylist.value = all.find { it.id == "SE" }
            playlists.value = all
                .filterNot { it.id == "SE" }
                .filterYoutubeShorts(hideYoutubeShorts)
        }
    }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            launch {
                loadPlaylists()
            }
            launch {
                withRetry {
                    YouTube.library("FEmusic_liked_albums").completed().getOrThrow()
                }?.let { albums.value = it.items.filterIsInstance<AlbumItem>() }
            }
            launch {
                withRetry {
                    YouTube.library("FEmusic_library_corpus_artists").completed().getOrThrow()
                }?.let {
                    artists.value = it.items.filterIsInstance<ArtistItem>().map { artist ->
                        artist.copy(thumbnail = artist.thumbnail?.resize(544, 544))
                    }
                }
            }
            launch {
                withRetry { YouTube.newEpisodesPlaylistInfo().getOrThrow() }
                    ?.let { rdpnPlaylist.value = it }
            }
            launch(Dispatchers.IO) {
                withRetry { YouTube.libraryPodcastChannels().getOrThrow() }
                    ?.let { podcastChannels.value = it.items.filterIsInstance<ArtistItem>() }
            }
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
                .collect {
                    if (playlists.value != null) {
                        loadPlaylists()
                    }
                }
        }
    }

    fun setSelectedContentType(contentType: AccountContentType) {
        selectedContentType.value = contentType
    }
}
