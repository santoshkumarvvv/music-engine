package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.HomeFeedRepository
import com.metrolist.innertube.db.MusicDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Real @HiltViewModel AlbumViewModel loading live album tracklists via InnerTubeEngine.albumTracks().
 */
@HiltViewModel
class AlbumViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    private val _album = MutableStateFlow<AlbumCardData?>(null)
    val album: StateFlow<AlbumCardData?> = _album.asStateFlow()

    private val _tracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val tracks: StateFlow<List<TrackItem>> = _tracks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var loadJob: Job? = null

    fun load(albumCard: AlbumCardData) {
        _album.value = albumCard
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _tracks.value = HomeFeedRepository.loadCollectionTracks(albumCard)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = e.message ?: "Unable to load album"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
