package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.models.ReverieEdition
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Real @HiltViewModel MonthlyReverieViewModel backed by real Room DatabaseDao play events.
 */
@HiltViewModel
class MonthlyReverieViewModel @Inject constructor(
    database: MusicDatabase,
) : ViewModel() {

    private val monthStartMs: Long = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val monthlyPlayEvents: StateFlow<Int> = database
        .playEventCountSince(monthStartMs)
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private val _currentEdition = MutableStateFlow(buildEdition(0, 0))
    val currentEdition: StateFlow<ReverieEdition> = _currentEdition.asStateFlow()

    fun updateMetrics(starredCount: Int, trackCount: Int) {
        _currentEdition.value = buildEdition(starredCount, trackCount)
    }

    private fun buildEdition(starredCount: Int, trackCount: Int): ReverieEdition {
        val calendar = Calendar.getInstance()
        val code = SimpleDateFormat("MM.yyyy", Locale.US).format(calendar.time)
        val label = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
        return ReverieEdition(
            editionCode = code,
            monthLabel = label,
            starredCount = starredCount,
            trackCount = trackCount,
        )
    }
}
