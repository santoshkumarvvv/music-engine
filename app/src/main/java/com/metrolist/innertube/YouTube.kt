package com.metrolist.innertube

import com.metrolist.innertube.models.Album
import com.metrolist.innertube.models.AlbumItem
import com.metrolist.innertube.models.Artist
import com.metrolist.innertube.models.ArtistItem
import com.metrolist.innertube.models.PlaylistItem
import com.metrolist.innertube.models.SearchPageResult
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.WatchEndpoint
import com.metrolist.innertube.models.YTItem
import com.metrolist.innertube.pages.ArtistPage
import com.metrolist.innertube.pages.HomePage as StarSoundHomePage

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
        val items = mutableListOf<YTItem>()
        when (filter) {
            SearchFilter.FILTER_ARTIST -> {
                res.artists.forEach { a ->
                    items.add(ArtistItem(id = a.browseId ?: a.name, title = a.name, thumbnail = a.avatarUrl))
                }
            }
            SearchFilter.FILTER_ALBUM -> {
                res.albums.forEach { al ->
                    items.add(
                        AlbumItem(
                            browseId = al.id,
                            playlistId = al.id,
                            title = al.title,
                            artists = al.subtitle?.let { listOf(Artist(it, null)) },
                            year = al.year,
                            thumbnail = al.artworkUrl.orEmpty(),
                        )
                    )
                }
            }
            SearchFilter.FILTER_COMMUNITY_PLAYLIST -> {
                res.albums.forEach { al ->
                    items.add(PlaylistItem(id = al.id, title = al.title, thumbnail = al.artworkUrl))
                }
            }
            else -> {
                res.tracks.forEach { t ->
                    items.add(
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
                    )
                }
            }
        }
        SearchPageResult(items = items)
    }

    suspend fun home(continuation: String? = null, params: String? = null): Result<StarSoundHomePage> = runCatching {
        if (continuation != null) return@runCatching StarSoundHomePage()
        val page = InnerTubeEngine.home(params)
        StarSoundHomePage(
            chips = page.chips.map { StarSoundHomePage.Chip(it.title, it.params?.let { p -> StarSoundHomePage.BrowseEndpoint("FEmusic_home", p) }) },
            sections = page.sections.map { sec ->
                val secItems = buildList<YTItem> {
                    sec.tracks.forEach { t ->
                        add(
                            SongItem(
                                id = t.videoId,
                                title = t.title,
                                artists = listOf(Artist(t.artist, t.artistBrowseId)),
                                thumbnail = t.thumbnail.orEmpty(),
                            )
                        )
                    }
                    sec.albums.forEach { al ->
                        if (al.isPlaylist) {
                            add(PlaylistItem(id = al.id, title = al.title, thumbnail = al.artworkUrl))
                        } else {
                            add(
                                AlbumItem(
                                    browseId = al.id,
                                    playlistId = al.id,
                                    title = al.title,
                                    artists = al.subtitle?.let { listOf(Artist(it, null)) },
                                    year = al.year,
                                    thumbnail = al.artworkUrl.orEmpty(),
                                )
                            )
                        }
                    }
                    sec.artists.forEach { a ->
                        add(ArtistItem(id = a.browseId ?: a.name, title = a.name, thumbnail = a.avatarUrl))
                    }
                }
                StarSoundHomePage.Section(title = sec.header, items = secItems)
            },
            continuation = null,
        )
    }

    suspend fun newReleaseAlbums(): Result<List<AlbumItem>> = runCatching {
        InnerTubeEngine.search("new release albums", com.metrolist.innertubex.pages.SearchFilter.ALBUMS)
            .albums.map { al ->
                AlbumItem(
                    browseId = al.id,
                    playlistId = al.id,
                    title = al.title,
                    artists = al.subtitle?.let { listOf(Artist(it, null)) },
                    year = al.year,
                    thumbnail = al.artworkUrl.orEmpty(),
                )
            }
    }

    suspend fun artist(browseId: String): Result<ArtistPage> = runCatching {
        val data = InnerTubeEngine.artist(browseId)
        val item = ArtistItem(
            id = data?.artist?.id ?: browseId,
            title = data?.artist?.title ?: browseId,
            thumbnail = data?.artist?.thumbnail,
        )
        ArtistPage(artist = item)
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
