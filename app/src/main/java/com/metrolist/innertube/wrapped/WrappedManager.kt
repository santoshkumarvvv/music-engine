package com.metrolist.innertube.wrapped

import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class WrappedSummary(
    val year: Int = WrappedConstants.YEAR,
    val totalPlays: Int = 0,
    val totalMinutes: Long = 0L,
    val topTracks: List<TrackItem> = emptyList(),
    val topArtist: String = "Mikasa",
    val message: MessagePair = WrappedRepository.minutesMessages.first(),
)

/**
 * StarSound WrappedManager backed by Room MusicDatabase & MusicPlayerController.
 */
@Singleton
class WrappedManager @Inject constructor(
    private val database: MusicDatabase,
) {
    fun observeSummary(): Flow<WrappedSummary> = combine(
        database.playEventCountSince(0L),
        MusicPlayerController.starredTracks,
    ) { plays, starred ->
        val estMinutes = (plays * 3L).coerceAtLeast(starred.size * 3L)
        val topArtist = starred
            .groupingBy { it.artist.substringBefore("•").trim() }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "Mikasa"
        WrappedSummary(
            year = WrappedConstants.YEAR,
            totalPlays = plays,
            totalMinutes = estMinutes,
            topTracks = starred.take(5),
            topArtist = topArtist,
            message = WrappedRepository.messageForMinutes(estMinutes),
        )
    }
}
