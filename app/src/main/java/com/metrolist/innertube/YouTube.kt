package com.metrolist.innertube

import com.metrolist.innertube.models.Album
import com.metrolist.innertube.models.Artist
import com.metrolist.innertube.models.SearchPageResult
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.WatchEndpoint

data class NextLyricsResult(
    val lyricsEndpoint: String? = null,
)

/**
 * StarSound YouTube facade bridged directly onto Mikasa's untouched InnerTubeEngine.
 */
object YouTube {
    enum class SearchFilter {
        FILTER_SONG,
        FILTER_VIDEO,
        FILTER_ALBUM,
        FILTER_ARTIST,
        FILTER_COMMUNITY_PLAYLIST,
    }

    suspend fun search(query: String, filter: SearchFilter): Result<SearchPageResult> = runCatching {
        val innertubeFilter = when (filter) {
            SearchFilter.FILTER_SONG -> com.metrolist.innertubex.pages.SearchFilter.SONGS
            SearchFilter.FILTER_ALBUM -> com.metrolist.innertubex.pages.SearchFilter.ALBUMS
            SearchFilter.FILTER_ARTIST -> com.metrolist.innertubex.pages.SearchFilter.ARTISTS
            SearchFilter.FILTER_COMMUNITY_PLAYLIST -> com.metrolist.innertubex.pages.SearchFilter.COMMUNITY_PLAYLISTS
            SearchFilter.FILTER_VIDEO -> com.metrolist.innertubex.pages.SearchFilter.VIDEOS
        }
        val res = InnerTubeEngine.search(query, innertubeFilter)
        val mapped = res.tracks.map { t ->
            SongItem(
                id = t.videoId,
                title = t.title,
                artists = listOf(Artist(t.artist, t.artistBrowseId)),
                album = t.albumName?.let { Album(it, "") },
                duration = parseDurationSec(t.duration),
                thumbnail = t.thumbnail.orEmpty(),
                explicit = false,
                musicVideoType = WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig.MUSIC_VIDEO_TYPE_ATV,
            )
        }
        SearchPageResult(items = mapped)
    }

    suspend fun next(@Suppress("UNUSED_PARAMETER") endpoint: WatchEndpoint): Result<NextLyricsResult> =
        Result.success(NextLyricsResult(lyricsEndpoint = null))

    suspend fun lyrics(@Suppress("UNUSED_PARAMETER") endpoint: String): Result<String?> =
        Result.success(null)

    suspend fun transcript(@Suppress("UNUSED_PARAMETER") videoId: String): Result<String> =
        Result.failure(IllegalStateException("Transcript unavailable"))

    private fun parseDurationSec(raw: String): Int? {
        val parts = raw.split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> null
        }
    }
}
