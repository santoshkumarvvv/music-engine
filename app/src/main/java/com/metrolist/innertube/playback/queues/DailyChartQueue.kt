package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.models.DailyChart

data class DailyChartQueue(
    val chart: DailyChart,
    override val startIndex: Int = 0,
) : Queue {
    override val title: String get() = chart.market.title
    override val tracks: List<TrackItem> get() = chart.tracks
}
