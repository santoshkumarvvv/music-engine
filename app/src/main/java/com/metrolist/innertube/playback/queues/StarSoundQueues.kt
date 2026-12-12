package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem

/**
 * StarSound playback queue abstractions ported onto Mikasa's TrackItem playback queue.
 */
sealed interface Queue {
    val title: String?
    val tracks: List<TrackItem>
    val startIndex: Int
}

data class YouTubeQueue(
    override val tracks: List<TrackItem>,
    override val startIndex: Int = 0,
    val sectionIndex: Int = 0,
    override val title: String? = null,
) : Queue

data class ListQueue(
    override val title: String?,
    override val tracks: List<TrackItem>,
    override val startIndex: Int = 0,
) : Queue
