package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.ArtistPageData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertubex.pages.SearchFilter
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

/**
 * Real @HiltViewModel ArtistViewModel fetching live artist discography, top tracks,
 * albums, singles & related artists through InnerTubeEngine.artist().
 */
@HiltViewModel
class ArtistViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    private val _artistProfile = MutableStateFlow<ArtistProfile?>(null)
    val artistProfile: StateFlow<ArtistProfile?> = _artistProfile.asStateFlow()

    private val _artistPage = MutableStateFlow<ArtistPageData?>(null)
    val artistPage: StateFlow<ArtistPageData?> = _artistPage.asStateFlow()

    private val _fallbackTracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val fallbackTracks: StateFlow<List<TrackItem>> = _fallbackTracks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isStarred = MutableStateFlow(false)
    val isStarred: StateFlow<Boolean> = _isStarred.asStateFlow()

    private var loadJob: Job? = null

    fun load(profile: ArtistProfile) {
        _artistProfile.value = profile
        _isStarred.value = MusicPlayerController.isArtistStarred(profile.name)
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val pair = withContext(Dispatchers.IO) {
                    val browseId = profile.browseId?.takeIf { it.isNotBlank() }
                        ?: runCatching { InnerTubeEngine.resolveArtistBrowseId(profile.name) }.getOrNull()
                    val page = if (!browseId.isNullOrBlank()) {
                        runCatching { InnerTubeEngine.artist(browseId) }.getOrNull()
                    } else null
                    val tracks = if (page == null || page.topTracks.isEmpty()) {
                        runCatching {
                            InnerTubeEngine.search(profile.name, filter = SearchFilter.SONGS).tracks
                        }.getOrDefault(emptyList())
                    } else emptyList()
                    page to tracks
                }
                _artistPage.value = pair.first
                _fallbackTracks.value = pair.second
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = e.message ?: "Unable to load artist"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleStarArtist(): Boolean {
        val name = _artistProfile.value?.name ?: return false
        val starred = MusicPlayerController.toggleStarArtist(name)
        _isStarred.value = starred
        return starred
    }
}
