package com.mikasa.engine.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikasa.engine.InnerTubeEngine
import com.mikasa.engine.MusicPlayerController
import com.mikasa.engine.TrackItem
import com.mikasa.engine.data.remote.ChartDirectoryRepository
import com.mikasa.engine.models.DailyChart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Real @HiltViewModel ChartDirectoryViewModel fetching live chart data through
 * ChartDirectoryRepository (InnerTubeEngine) into StateFlow<List<DailyChart>>.
 */
@HiltViewModel
class ChartDirectoryViewModel @Inject constructor() : ViewModel() {
    private val _charts = MutableStateFlow<List<DailyChart>>(emptyList())
    val charts: StateFlow<List<DailyChart>> = _charts.asStateFlow()
    private var liveLoaded = false

    init {
        val seed = MusicPlayerController.cachedHomeTracks.value
        if (seed.isNotEmpty()) {
            _charts.value = ChartDirectoryRepository.buildDailyCharts(seed)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val fallbackSeed = seed.ifEmpty {
                runCatching { InnerTubeEngine.home() }.getOrNull()
                    ?.sections.orEmpty()
                    .flatMap { it.tracks }
                    .distinctBy { it.videoId }
            }
            val live = ChartDirectoryRepository.fetchDailyCharts(fallbackSeed)
            if (live.isNotEmpty()) {
                _charts.value = live
                liveLoaded = true
            }
        }
    }

    fun updateFromTracks(tracks: List<TrackItem>) {
        if (tracks.isEmpty()) return
        if (_charts.value.isEmpty()) {
            _charts.value = ChartDirectoryRepository.buildDailyCharts(tracks)
        }
        if (!liveLoaded) {
            liveLoaded = true
            viewModelScope.launch(Dispatchers.IO) {
                val live = ChartDirectoryRepository.fetchDailyCharts(tracks)
                if (live.isNotEmpty()) _charts.value = live
            }
        }
    }
}
