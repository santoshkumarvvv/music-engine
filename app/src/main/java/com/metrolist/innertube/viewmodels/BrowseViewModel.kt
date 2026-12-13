package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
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
 * Real @HiltViewModel BrowseViewModel loading YouTube browse endpoints via InnerTubeEngine.browseTracks()
 * or live search fallback.
 */
@HiltViewModel
class BrowseViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    private val _title = MutableStateFlow("Browse")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _tracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val tracks: StateFlow<List<TrackItem>> = _tracks.asStateFlow()

    private val _albums = MutableStateFlow<List<AlbumCardData>>(emptyList())
    val albums: StateFlow<List<AlbumCardData>> = _albums.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var loadJob: Job? = null

    fun load(browseId: String, label: String = "Browse") {
        _title.value = label
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val res = withContext(Dispatchers.IO) {
                    val direct = if (browseId.isNotBlank() && !browseId.startsWith("query:")) {
                        runCatching { InnerTubeEngine.browseTracks(browseId) }.getOrDefault(emptyList())
                    } else emptyList()
                    if (direct.isNotEmpty()) {
                        direct to emptyList<AlbumCardData>()
                    } else {
                        val q = browseId.removePrefix("query:").ifBlank { label }
                        val searched = InnerTubeEngine.search(q)
                        searched.tracks to searched.albums
                    }
                }
                _tracks.value = res.first
                _albums.value = res.second
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = e.message ?: "Unable to browse"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
