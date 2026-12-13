package com.metrolist.innertube.repository

import android.content.Context
import com.metrolist.innertube.data.remote.ChartMarketCatalog
import com.metrolist.innertube.models.ChartMarket
import com.metrolist.innertube.models.DailyChart
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

/**
 * StarSound ChartDirectoryRepository wired to ChartMarketCatalog & DailyChartRepository.
 */
@Singleton
class ChartDirectoryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dailyChartRepository: DailyChartRepository,
) {
    private val _markets = MutableStateFlow(ChartMarketCatalog.markets)
    val markets: StateFlow<List<ChartMarket>> = _markets.asStateFlow()

    fun availableMarkets(): List<ChartMarket> = _markets.value

    suspend fun loadMarketChart(code: String): DailyChart {
        val market = ChartMarketCatalog.byCode(code) ?: ChartMarketCatalog.markets.first()
        Timber.d("ChartDirectoryRepository(${context.packageName}): loading market ${market.code}")
        return dailyChartRepository.fetchChart(market)
    }
}
