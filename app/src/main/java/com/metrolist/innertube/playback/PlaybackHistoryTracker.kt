package com.metrolist.innertube.playback

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * StarSound PlaybackHistoryTracker persisting play events into Room MusicDatabase.
 */
object PlaybackHistoryTracker {
    suspend fun recordPlay(database: MusicDatabase, track: TrackItem) = withContext(Dispatchers.IO) {
        try {
            database.recordPlayEvent(track)
        } catch (_: Exception) {
        }
    }
}
