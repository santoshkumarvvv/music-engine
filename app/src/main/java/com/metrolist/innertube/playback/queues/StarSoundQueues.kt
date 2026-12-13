package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.extensions.toMediaItem
import com.metrolist.innertube.extensions.toMediaMetadata

/**
 * Adapter bridging Mikasa TrackItem lists onto StarSound's ListQueue & Queue implementations.
 */
object StarSoundQueues {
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
