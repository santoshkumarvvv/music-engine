package com.metrolist.innertube.repository

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.ChartMarketCatalog
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.models.ChartMarket
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.models.ReverieEdition
import com.metrolist.innertubex.pages.SearchFilter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * All 9 StarSound repository layer classes ported into Mikasa's repository package
 * and wired onto InnerTubeEngine & Room MusicDatabase.
 */
object ChartPlaylistIdentity {
    fun idForMarket(marketCode: String): String = "CHART_${marketCode.uppercase(Locale.US)}"
}

@Singleton
class DailyChartRepository @Inject constructor() {
    suspend fun fetchChart(market: ChartMarket): DailyChart = withContext(Dispatchers.IO) {
        val query = "Top 100 ${market.title} songs"
        val tracks = runCatching {
            InnerTubeEngine.search(query, filter = SearchFilter.SONGS).tracks
        }.getOrDefault(emptyList())
        DailyChart(market = market, tracks = tracks)
    }
}

@Singleton
class ChartDirectoryRepository @Inject constructor(
    private val dailyChartRepository: DailyChartRepository,
) {
    fun markets(): List<ChartMarket> = ChartMarketCatalog.markets

    suspend fun loadMarket(code: String): DailyChart {
        val market = ChartMarketCatalog.byCode(code) ?: ChartMarketCatalog.markets.first()
        return dailyChartRepository.fetchChart(market)
    }
}

@Singleton
class GlobalTop50Repository @Inject constructor(
    private val dailyChartRepository: DailyChartRepository,
) {
    suspend fun fetchTop50(): List<TrackItem> =
        dailyChartRepository.fetchChart(ChartMarketCatalog.markets.first()).tracks.take(50)
}

@Singleton
class MonthlyReverieRepository @Inject constructor(
    private val database: MusicDatabase,
) {
    fun currentEdition(starredCount: Int, trackCount: Int): ReverieEdition {
        val cal = Calendar.getInstance()
        return ReverieEdition(
            editionCode = SimpleDateFormat("MM.yyyy", Locale.US).format(cal.time),
            monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time),
            starredCount = starredCount,
            trackCount = trackCount,
        )
    }

    fun playEventsSince(sinceEpochMs: Long) = database.playEventCountSince(sinceEpochMs)
}

@Singleton
class NewReleasesRepository @Inject constructor() {
    suspend fun fetchNewReleases(): List<AlbumCardData> = withContext(Dispatchers.IO) {
        runCatching {
            InnerTubeEngine.search("new release albums 2026", filter = SearchFilter.ALBUMS).albums
        }.getOrDefault(emptyList())
    }
}

@Singleton
class PlaylistDraftRepository @Inject constructor() {
    private val _draftTracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val draftTracks: StateFlow<List<TrackItem>> = _draftTracks.asStateFlow()

    fun addTrack(track: TrackItem) {
        if (_draftTracks.value.none { it.videoId == track.videoId }) {
            _draftTracks.value = _draftTracks.value + track
        }
    }

    fun clear() {
        _draftTracks.value = emptyList()
    }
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
