package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem

class ChartTrackPager(
    private val allTracks: List<TrackItem>,
    private val pageSize: Int = 20,
) {
    private var offset = 0

    fun hasNext(): Boolean = offset < allTracks.size

    fun nextPage(): List<TrackItem> {
        if (!hasNext()) return emptyList()
        val slice = allTracks.subList(offset, (offset + pageSize).coerceAtMost(allTracks.size))
        offset += slice.size
        return slice
    }
}
