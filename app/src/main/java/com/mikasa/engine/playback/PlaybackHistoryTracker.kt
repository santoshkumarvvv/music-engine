package com.mikasa.engine.playback

import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.MusicDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Mikasa PlaybackHistoryTracker persisting play events into Room MusicDatabase.
 */
object PlaybackHistoryTracker {
    suspend fun recordPlay(database: MusicDatabase, track: TrackItem) = withContext(Dispatchers.IO) {
        try {
            database.recordPlayEvent(track)
        } catch (_: Exception) {
        }
    }
}
