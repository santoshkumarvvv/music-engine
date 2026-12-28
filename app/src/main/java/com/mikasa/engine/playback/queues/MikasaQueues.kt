package com.mikasa.engine.playback.queues

import com.mikasa.engine.TrackItem
import com.mikasa.engine.extensions.toMediaItem
import com.mikasa.engine.extensions.toMediaMetadata

/**
 * Adapter bridging Mikasa TrackItem lists onto Mikasa's ListQueue & Queue implementations.
 */
object MikasaQueues {
    fun fromTracks(
        tracks: List<TrackItem>,
        title: String? = null,
        startIndex: Int = 0,
    ): ListQueue = ListQueue(
        title = title,
        items = tracks.map { it.toMediaMetadata().toMediaItem() },
        startIndex = startIndex.coerceIn(0, (tracks.size - 1).coerceAtLeast(0)),
    )
}
