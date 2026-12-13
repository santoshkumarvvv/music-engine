package com.metrolist.innertube.repository

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.ChartMarketCatalog
import javax.inject.Inject
import javax.inject.Singleton

/**
 * StarSound GlobalTop50Repository wired to DailyChartRepository.
 */
@Singleton
class GlobalTop50Repository @Inject constructor(
    private val dailyChartRepository: DailyChartRepository,
) {
    suspend fun fetchTop50(forceRefresh: Boolean = false): List<TrackItem> =
        dailyChartRepository
            .fetchChart(ChartMarketCatalog.markets.first(), forceRefresh = forceRefresh)
            .tracks
            .take(50)
}
