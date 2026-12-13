package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.ChartDirectoryRepository
import com.metrolist.innertube.models.DailyChart
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Real @HiltViewModel ChartDirectoryViewModel exposing StateFlow<List<DailyChart>>.
 */
@HiltViewModel
class ChartDirectoryViewModel @Inject constructor() : ViewModel() {

    private val _charts = MutableStateFlow<List<DailyChart>>(emptyList())
    val charts: StateFlow<List<DailyChart>> = _charts.asStateFlow()

    fun updateFromTracks(tracks: List<TrackItem>) {
        _charts.value = ChartDirectoryRepository.buildDailyCharts(tracks)
    }
}
