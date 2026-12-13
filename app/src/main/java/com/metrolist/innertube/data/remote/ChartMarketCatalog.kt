package com.metrolist.innertube.data.remote

import com.metrolist.innertube.models.ChartMarket

/**
 * StarSound ChartMarketCatalog ported from data/remote/ChartMarketCatalog.kt.
 */
object ChartMarketCatalog {
    val markets: List<ChartMarket> = listOf(
        ChartMarket("global", "Top 100 · Global", "Worldwide chart"),
        ChartMarket("in", "Top 100 · India", "Trending in India"),
        ChartMarket("us", "Top 100 · United States", "US chart"),
        ChartMarket("gb", "Top 100 · United Kingdom", "UK chart"),
        ChartMarket("jp", "Top 100 · Japan", "Japan chart"),
        ChartMarket("br", "Top 100 · Brazil", "Brazil chart"),
        ChartMarket("de", "Top 100 · Germany", "Germany chart"),
        ChartMarket("fr", "Top 100 · France", "France chart"),
    )

    fun byCode(code: String): ChartMarket? =
        markets.firstOrNull { it.code.equals(code, ignoreCase = true) }
}
