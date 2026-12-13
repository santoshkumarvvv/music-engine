package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem

object EmptyQueue : Queue {
    override val title: String? = null
    override val tracks: List<TrackItem> = emptyList()
    override val startIndex: Int = 0
}
