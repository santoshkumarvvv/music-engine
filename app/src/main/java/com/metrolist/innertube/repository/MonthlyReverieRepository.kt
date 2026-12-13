package com.metrolist.innertube.repository

import android.content.Context
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.models.MonthlyReverie
import com.metrolist.innertube.models.ReverieEdition
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

/**
 * StarSound MonthlyReverieRepository backed by Room MusicDatabase play events & starred tracks.
 */
@Singleton
class MonthlyReverieRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
) {
    val listeningMonths: StateFlow<List<YearMonth>> = MutableStateFlow(listOf(YearMonth.now()))
    val archiveMonths: StateFlow<List<YearMonth>> = MutableStateFlow(listOf(YearMonth.now()))
    val availableMonths: StateFlow<List<YearMonth>> = archiveMonths
    val firstFullMonth: StateFlow<YearMonth?> = MutableStateFlow(YearMonth.now())
    fun currentEdition(starredCount: Int, trackCount: Int): ReverieEdition {
        val cal = Calendar.getInstance()
        return ReverieEdition(
            editionCode = SimpleDateFormat("MM.yyyy", Locale.US).format(cal.time),
            monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time),
            starredCount = starredCount,
            trackCount = trackCount,
        )
    }

    fun observeCurrentReverie(): Flow<MonthlyReverie> {
        val monthStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return database.playEventCountSince(monthStart).map { plays ->
            val starred = MusicPlayerController.starredTracks.value
            val edition = currentEdition(starred.size, starred.size.coerceAtLeast(plays))
            MonthlyReverie(
                edition = edition,
                topTracks = starred.take(10),
                totalPlayEvents = plays,
            )
        }
    }

    fun packageTag(): String = context.packageName
}
