package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.ChartDirectoryRepository
import com.metrolist.innertube.models.DailyChart
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Real @HiltViewModel ChartDirectoryViewModel fetching live chart data through
 * ChartDirectoryRepository (InnerTubeEngine) into StateFlow<List<DailyChart>>.
 */
@HiltViewModel
class ChartDirectoryViewModel @Inject constructor() : ViewModel() {

    private val _charts = MutableStateFlow<List<DailyChart>>(emptyList())
    val charts: StateFlow<List<DailyChart>> = _charts.asStateFlow()

    private var liveLoaded = false

    fun updateFromTracks(tracks: List<TrackItem>) {
        if (tracks.isEmpty()) return
        if (_charts.value.isEmpty()) {
            _charts.value = ChartDirectoryRepository.buildDailyCharts(tracks)
        }
        if (!liveLoaded) {
            liveLoaded = true
            viewModelScope.launch {
                val live = ChartDirectoryRepository.fetchDailyCharts(tracks)
                if (live.isNotEmpty()) _charts.value = live
            }
        }
    }
}
