package com.metrolist.innertube.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.screens.DEFAULT_MIKASA_MOOD_CHIPS
import com.metrolist.innertube.ui.screens.MikasaHomeState
import com.metrolist.innertubex.pages.BrowseLink
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class MikasaHomeViewModel @Inject constructor() : ViewModel() {

    private val _homeState = MutableStateFlow(MikasaHomeState())
    val homeState: StateFlow<MikasaHomeState> = _homeState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        loadHomeFeed(chip = null, isPullRefresh = false)
    }

    fun refresh() {
        loadHomeFeed(chip = _homeState.value.selectedChip, isPullRefresh = true)
    }

    fun selectChip(chip: BrowseLink?) {
        loadHomeFeed(chip = chip, isPullRefresh = true)
    }

    fun loadHomeFeed(chip: BrowseLink?, isPullRefresh: Boolean) {
        fetchJob?.cancel()
        val current = _homeState.value
        _homeState.value = current.copy(
            isLoading = !isPullRefresh && current.allTracks.isEmpty(),
            isRefreshing = isPullRefresh,
            selectedChip = chip,
            error = null,
        )
        fetchJob = viewModelScope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    val params = chip?.id?.takeIf { !it.startsWith("mood_") }
                    if (params != null) {
                        InnerTubeEngine.home(params = params)
                    } else if (chip != null) {
                        val searchRes = InnerTubeEngine.search("${chip.title} music mix")
                        com.metrolist.innertube.HomePage(
                            title = chip.title,
                            chips = current.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS },
                            sections = listOf(
                                HomeSectionData(
                                    header = "${chip.title} Picks",
                                    items = searchRes.items,
                                    tracks = searchRes.tracks,
                                    artists = searchRes.artists,
                                    albums = searchRes.albums,
                                )
                            ),
                            continuation = searchRes.continuation,
                        )
                    } else {
                        InnerTubeEngine.home(params = null)
                    }
                }
                val allTracks = page.sections.flatMap { it.tracks }.distinctBy { it.videoId }
                val allArtists = page.sections.flatMap { it.artists }.distinctBy { it.browseId ?: it.name.lowercase() }
                val allAlbums = page.sections.flatMap { it.albums }.distinctBy { it.id }
                val trackSections = page.sections.map { it.tracks }.filter { it.isNotEmpty() }
                val chips = page.chips.ifEmpty { current.chips.ifEmpty { DEFAULT_MIKASA_MOOD_CHIPS } }
                val moodMixes = allAlbums.filter { it.isPlaylist }.ifEmpty { allAlbums }.take(12)

                val populated = MikasaHomeState(
                    isLoading = false,
                    isRefreshing = false,
                    error = null,
                    chips = chips,
                    selectedChip = chip,
                    homePage = page,
                    allTracks = allTracks,
                    allArtists = allArtists,
                    allAlbums = allAlbums,
                    moodMixes = moodMixes,
                )
                _homeState.value = populated
                MusicPlayerController.updateHomeCache(
                    tracks = allTracks,
                    artists = allArtists,
                    sections = trackSections,
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("MikasaHomeViewModel", "loadHomeFeed failed: ${e.message}", e)
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = e.message ?: "Unable to connect to YouTube Music",
                )
            }
        }
    }
}
