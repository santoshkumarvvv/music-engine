package com.metrolist.innertube.repository

import com.metrolist.innertube.models.DailyChart
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Supporting StarSound repositories complementary to the 6 merged core-squad repository files.
 */
object ChartPlaylistIdentity {
    fun idForMarket(marketCode: String): String = "CHART_${marketCode.uppercase(Locale.US)}"
}

@Singleton
class SavedChartPlaylistRepository @Inject constructor() {
    private val saved = linkedMapOf<String, DailyChart>()

    fun save(chart: DailyChart) {
        saved[ChartPlaylistIdentity.idForMarket(chart.market.code)] = chart
    }

    fun getAll(): List<DailyChart> = saved.values.toList()
}

@Singleton
class SharedContentRepository @Inject constructor() {
    fun buildShareUrl(videoId: String): String = "https://music.youtube.com/watch?v=$videoId"
    fun buildPlaylistShareUrl(playlistId: String): String =
        "https://music.youtube.com/playlist?list=${playlistId.removePrefix("VL")}"
}
