package com.metrolist.innertube.repository

import android.content.Context
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.data.remote.DailyChartEntry
import com.metrolist.innertube.models.ChartMarket
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertubex.pages.SearchFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * StarSound DailyChartRepository wired to InnerTubeEngine & SavedChartPlaylistRepository.
 */
@Singleton
class DailyChartRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val savedChartPlaylistRepository: SavedChartPlaylistRepository,
) {
    private val cache = ConcurrentHashMap<String, DailyChartEntry>()
    private val _charts = MutableStateFlow<Map<String, DailyChartEntry>>(emptyMap())
    val charts: StateFlow<Map<String, DailyChartEntry>> = _charts.asStateFlow()

    suspend fun fetchChart(market: ChartMarket, forceRefresh: Boolean = false): DailyChart =
        withContext(Dispatchers.IO) {
            if (!forceRefresh) {
                cache[market.code]?.chart?.let { return@withContext it }
            }
            val query = "Top 100 ${market.title} songs"
            val tracks = runCatching {
                InnerTubeEngine.search(query, filter = SearchFilter.SONGS).tracks
            }.onFailure {
                Timber.w(it, "DailyChartRepository(${context.packageName}): failed for ${market.code}")
            }.getOrDefault(emptyList())

            val chart = DailyChart(market = market, tracks = tracks)
            val entry = DailyChartEntry(chart = chart, sourceMissing = tracks.isEmpty())
            cache[market.code] = entry
            _charts.value = cache.toMap()
            if (tracks.isNotEmpty()) savedChartPlaylistRepository.save(chart)
            chart
        }
}
