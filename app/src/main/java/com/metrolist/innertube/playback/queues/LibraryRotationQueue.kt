package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem

data class LibraryRotationQueue(
    override val tracks: List<TrackItem>,
    val shuffled: Boolean = true,
    override val startIndex: Int = 0,
    override val title: String = "In rotation",
) : Queue {
    fun materialize(): List<TrackItem> = if (shuffled) tracks.shuffled() else tracks
}
