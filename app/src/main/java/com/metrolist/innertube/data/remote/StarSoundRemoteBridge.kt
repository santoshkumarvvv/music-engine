package com.metrolist.innertube.data.remote

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.models.ChartMarket
import com.metrolist.innertube.models.DailyChart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * StarSound remote data bridge delegating network requests to Mikasa's untouched InnerTubeEngine.
 */
object HomeFeedRepository {
    suspend fun loadCollectionTracks(album: AlbumCardData): List<TrackItem> =
        withContext(Dispatchers.IO) {
            val id = album.id
            val fetched = when {
                id.startsWith("mix_") || id.startsWith("community_pl_") || id.startsWith("lib_album_") -> emptyList()
                id.startsWith("MPRE") -> runCatching { InnerTubeEngine.albumTracks(id) }.getOrDefault(emptyList())
                id.startsWith("VL") || id.startsWith("PL") || id.startsWith("RD") || album.isPlaylist -> {
                    runCatching { InnerTubeEngine.playlistTracks(id) }.getOrDefault(emptyList())
                }
                else -> runCatching { InnerTubeEngine.browseTracks(id) }.getOrDefault(emptyList())
            }
            if (fetched.isNotEmpty()) {
                fetched
            } else {
                InnerTubeEngine.search("${album.title} ${album.subtitle.orEmpty()}").tracks.take(15)
            }
        }
}

object ChartDirectoryRepository {
    fun buildDailyCharts(tracks: List<TrackItem>): List<DailyChart> {
        if (tracks.isEmpty()) return emptyList()
        return listOf(
            DailyChart(
                market = ChartMarket("global", "Top 100 · Global", "${tracks.size} tracks"),
                tracks = tracks.take(12),
            ),
            DailyChart(
                market = ChartMarket("new_releases", "New Releases", "Fresh drops"),
                tracks = tracks.drop(4).ifEmpty { tracks }.take(12),
            ),
            DailyChart(
                market = ChartMarket("trending", "Trending Now", "In rotation"),
                tracks = tracks.reversed().take(12),
            ),
            DailyChart(
                market = ChartMarket("mikasa_daily", "Mikasa Daily", "Curated chart"),
                tracks = tracks.shuffled(kotlin.random.Random(33)).take(12),
            ),
        )
    }
}
