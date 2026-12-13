package com.metrolist.innertube.repository

import com.metrolist.innertube.data.remote.ChartTrack
import com.metrolist.innertube.data.remote.DailyChart as RemoteDailyChart
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.models.SongItem
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Supporting StarSound repositories complementary to the restored core-squad repository files.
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

    suspend fun synchronize(
        @Suppress("UNUSED_PARAMETER") chart: RemoteDailyChart,
        @Suppress("UNUSED_PARAMETER") resolvedSongs: Map<String, SongItem>,
    ) = Unit

    suspend fun resolved(
        @Suppress("UNUSED_PARAMETER") track: ChartTrack,
        @Suppress("UNUSED_PARAMETER") song: SongItem,
        @Suppress("UNUSED_PARAMETER") charts: List<RemoteDailyChart>,
    ) = Unit
}

@Singleton
class SharedContentRepository @Inject constructor() {
    fun buildShareUrl(videoId: String): String = "https://music.youtube.com/watch?v=$videoId"
    fun buildPlaylistShareUrl(playlistId: String): String =
        "https://music.youtube.com/playlist?list=${playlistId.removePrefix("VL")}"
}
