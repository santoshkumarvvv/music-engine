package com.metrolist.innertube.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.StarSoundRemoteBridge
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.SimilarRecommendation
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

/**
 * Real @HiltViewModel HomeViewModel wired directly to StarSoundRemoteBridge (InnerTubeEngine)
 * on init and on refresh/chip-selection, populating MikasaHomeState and all StarSound section
 * StateFlows while persisting snapshots into Room MusicDatabase.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    private val _homeState = MutableStateFlow(MikasaHomeState())
    val homeState: StateFlow<MikasaHomeState> = _homeState.asStateFlow()

    private val _heroCarouselItems = MutableStateFlow<List<HeroCarouselItem.ArtistRadio>>(emptyList())
    val heroCarouselItems: StateFlow<List<HeroCarouselItem.ArtistRadio>> = _heroCarouselItems.asStateFlow()

    private val _quickPicks = MutableStateFlow<List<TrackItem>>(emptyList())
    val quickPicks: StateFlow<List<TrackItem>> = _quickPicks.asStateFlow()

    private val _dailyDiscover = MutableStateFlow<List<DailyDiscoverItem>>(emptyList())
    val dailyDiscover: StateFlow<List<DailyDiscoverItem>> = _dailyDiscover.asStateFlow()

    private val _communityPlaylists = MutableStateFlow<List<CommunityPlaylistItem>>(emptyList())
    val communityPlaylists: StateFlow<List<CommunityPlaylistItem>> = _communityPlaylists.asStateFlow()

    private val _forYouShelves = MutableStateFlow<List<ForYouShelfItem>>(emptyList())
    val forYouShelves: StateFlow<List<ForYouShelfItem>> = _forYouShelves.asStateFlow()

    private val _feedSections = MutableStateFlow<List<HomeSectionData>>(emptyList())
    val feedSections: StateFlow<List<HomeSectionData>> = _feedSections.asStateFlow()

    private val _similarRecommendations = MutableStateFlow<List<SimilarRecommendation>>(emptyList())
    val similarRecommendations: StateFlow<List<SimilarRecommendation>> = _similarRecommendations.asStateFlow()

    private val _moodMixes = MutableStateFlow<List<AlbumCardData>>(emptyList())
    val moodMixes: StateFlow<List<AlbumCardData>> = _moodMixes.asStateFlow()

    private val _accountPlaylists = MutableStateFlow<List<AlbumCardData>>(emptyList())
    val accountPlaylists: StateFlow<List<AlbumCardData>> = _accountPlaylists.asStateFlow()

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
                val starredTracks = MusicPlayerController.starredTracks.value
                val starredIds = starredTracks.mapTo(mutableSetOf()) { it.videoId }
                val result = StarSoundRemoteBridge.fetchHomeFeed(
                    chip = chip,
                    starredTracks = starredTracks,
                    previousChips = current.chips,
                )
                val populated = result.homeState
                publishState(populated)

                MusicPlayerController.updateHomeCache(
                    tracks = populated.allTracks,
                    artists = populated.allArtists,
                    sections = result.trackSections,
                )

                launch(Dispatchers.IO) {
                    try {
                        database.syncFeedSnapshot(
                            tracks = populated.allTracks,
                            artists = populated.allArtists,
                            albums = populated.allAlbums,
                            starredIds = starredIds,
                        )
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        Log.w("HomeViewModel", "Room feed snapshot sync failed: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("HomeViewModel", "loadHomeFeed failed: ${e.message}", e)
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = e.message ?: "Unable to connect to YouTube Music",
                )
            }
        }
    }

    fun bindHomeState(state: MikasaHomeState, starredVideoIds: Set<String>) {
        if (state.allTracks.isNotEmpty() && _homeState.value.allTracks.isEmpty()) {
            publishState(state)
        }
        val starredList = MusicPlayerController.starredTracks.value
        if (starredList.isNotEmpty()) {
            _accountPlaylists.value = listOf(
                AlbumCardData(
                    id = "LP_STARRED",
                    title = "Starred",
                    subtitle = "${starredVideoIds.size} tracks",
                    artworkUrl = starredList.firstOrNull()?.thumbnail,
                    isPlaylist = true,
                )
            )
        }
    }

    private fun publishState(state: MikasaHomeState) {
        _homeState.value = state
        _heroCarouselItems.value = state.heroCarouselItems
        _quickPicks.value = state.allTracks.distinctBy { it.videoId }.take(20)
        _dailyDiscover.value = state.dailyDiscover
        _communityPlaylists.value = state.communityPlaylists
        _forYouShelves.value = state.forYouShelves
        _feedSections.value = state.homePage?.sections.orEmpty().filter { sec ->
            sec.tracks.isNotEmpty() || sec.albums.isNotEmpty() || sec.artists.isNotEmpty()
        }
        _similarRecommendations.value = state.similarRecommendations
        _moodMixes.value = state.moodMixes
        _accountPlaylists.value = state.accountPlaylists
    }
}
