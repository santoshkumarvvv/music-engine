package com.metrolist.innertube.data.remote

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.models.ChartMarket
import com.metrolist.innertube.models.DailyChart

/**
 * StarSound DailyChart snapshot & freshness helpers ported from data/remote/DailyChart.kt.
 */
data class DailyChartEntry(
    val chart: DailyChart? = null,
    val sourceMissing: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

fun DailyChart.isCurrentFor(target: ChartMarket): Boolean =
    market.code.equals(target.code, ignoreCase = true) && tracks.isNotEmpty()

fun DailyChart.topTracks(limit: Int = 20): List<TrackItem> = tracks.take(limit)
