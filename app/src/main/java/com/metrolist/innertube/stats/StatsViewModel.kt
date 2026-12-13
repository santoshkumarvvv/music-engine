package com.metrolist.innertube.stats

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.repository.MonthlyReverieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class StatPeriod(val label: String, val daysBack: Int) {
    WEEK("1W", 7),
    MONTH("1M", 30),
    YEAR("1Y", 365),
    ALL("ALL", 0),
}

/**
 * StarSound StatsViewModel in stats/ wired to Room MusicDatabase & MonthlyReverieRepository.
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    val database: MusicDatabase,
    val monthlyReverieRepository: MonthlyReverieRepository,
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(StatPeriod.MONTH)
    val selectedPeriod: StateFlow<StatPeriod> = _selectedPeriod.asStateFlow()

    val totalPlayEvents: StateFlow<Int> = database.playEventCountSince(0L)
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val topSongs: StateFlow<List<TrackItem>> = database.allSongs()
        .map { rows ->
            rows.take(20).map { e ->
                TrackItem(
                    videoId = e.id,
                    title = e.title,
                    artist = e.artist.ifBlank { "YouTube Music" },
                    thumbnail = e.thumbnailUrl,
                    duration = e.duration,
                    albumName = e.albumName,
                    year = e.year?.toString(),
                    artistBrowseId = e.artistBrowseId,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val starredSongsCount: StateFlow<Int> = MusicPlayerController.starredTracks
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun selectPeriod(period: StatPeriod) {
        _selectedPeriod.value = period
    }

    fun periodStartEpochMs(period: StatPeriod): Long {
        if (period.daysBack <= 0) return 0L
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -period.daysBack)
        }.timeInMillis
    }

    fun appLabel(): String = context.packageName
}
