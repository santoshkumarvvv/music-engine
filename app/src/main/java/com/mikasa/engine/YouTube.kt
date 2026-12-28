package com.mikasa.engine

import com.mikasa.engine.models.Album
import com.mikasa.engine.models.AlbumItem
import com.mikasa.engine.models.Artist
import com.mikasa.engine.models.ArtistItem
import com.mikasa.engine.models.BrowseEndpoint
import com.mikasa.engine.models.PlaylistItem
import com.mikasa.engine.models.SearchPageResult
import com.mikasa.engine.models.SongItem
import com.mikasa.engine.models.WatchEndpoint
import com.mikasa.engine.models.YTItem
import com.mikasa.engine.pages.ArtistPage
import com.mikasa.engine.pages.HomePage as MikasaHomePage

data class NextLyricsResult(
    val title: String? = null,
    val items: List<SongItem> = emptyList(),
    val currentIndex: Int? = null,
    val endpoint: WatchEndpoint = WatchEndpoint(),
    val continuation: String? = null,
    val lyricsEndpoint: BrowseEndpoint? = null,
    val relatedEndpoint: BrowseEndpoint? = null,
)

data class RelatedPage(
    val songs: List<SongItem> = emptyList(),
)

data class PlaylistPageResult(
    val playlist: PlaylistItem,
    val songs: List<SongItem> = emptyList(),
    val songsContinuation: String? = null,
)

data class PlaylistContinuationResult(
    val songs: List<SongItem> = emptyList(),
    val continuation: String? = null,
)

data class AlbumPageResult(
    val album: AlbumItem,
    val songs: List<SongItem> = emptyList(),
)

/**
 * Mikasa YouTube facade bridged directly onto Mikasa's untouched InnerTubeEngine.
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

    suspend fun home(continuation: String? = null, params: String? = null): Result<MikasaHomePage> = runCatching {
        if (continuation != null) return@runCatching MikasaHomePage()
        val page = InnerTubeEngine.home(params)
        MikasaHomePage(
            chips = page.chips.map { MikasaHomePage.Chip(it.title, it.params?.let { p -> MikasaHomePage.BrowseEndpoint("FEmusic_home", p) }) },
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
                MikasaHomePage.Section(title = sec.header, items = secItems)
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

    suspend fun album(browseId: String, @Suppress("UNUSED_PARAMETER") withSongs: Boolean = true): Result<AlbumPageResult> =
        runCatching {
            val tracks = InnerTubeEngine.albumTracks(browseId)
            AlbumPageResult(
                album = AlbumItem(
                    browseId = browseId,
                    playlistId = browseId,
                    title = tracks.firstOrNull()?.albumName ?: "Album",
                    thumbnail = tracks.firstOrNull()?.thumbnail.orEmpty(),
                ),
                songs = tracks.map { it.toMikasaSongItem() },
            )
        }

    suspend fun accountInfo(): Result<com.mikasa.engine.models.AccountInfo> =
        Result.failure(IllegalStateException("Guest session"))

    suspend fun next(
        endpoint: WatchEndpoint,
        @Suppress("UNUSED_PARAMETER") continuation: String? = null,
    ): Result<NextLyricsResult> = runCatching {
        val tracks = endpoint.playlistId?.let { plId ->
            runCatching { InnerTubeEngine.playlistTracks(plId) }.getOrDefault(emptyList())
        }.orEmpty()
        val songs = tracks.map { it.toMikasaSongItem() }
        val idx = endpoint.videoId?.let { vid -> songs.indexOfFirst { it.id == vid }.takeIf { it >= 0 } }
        NextLyricsResult(
            title = null,
            items = songs,
            currentIndex = idx,
            endpoint = endpoint,
            continuation = null,
            lyricsEndpoint = null,
            relatedEndpoint = null,
        )
    }

    suspend fun related(@Suppress("UNUSED_PARAMETER") endpoint: BrowseEndpoint): Result<RelatedPage> =
        Result.success(RelatedPage())

    suspend fun albumSongs(playlistId: String): Result<List<SongItem>> = runCatching {
        InnerTubeEngine.playlistTracks(playlistId).map { it.toMikasaSongItem() }
    }

    suspend fun playlist(playlistId: String): Result<PlaylistPageResult> = runCatching {
        val tracks = InnerTubeEngine.playlistTracks(playlistId)
        PlaylistPageResult(
            playlist = PlaylistItem(id = playlistId, title = "Playlist", thumbnail = tracks.firstOrNull()?.thumbnail),
            songs = tracks.map { it.toMikasaSongItem() },
            songsContinuation = null,
        )
    }

    suspend fun playlistContinuation(@Suppress("UNUSED_PARAMETER") continuation: String): Result<PlaylistContinuationResult> =
        Result.success(PlaylistContinuationResult())

    suspend fun lyrics(@Suppress("UNUSED_PARAMETER") endpoint: BrowseEndpoint): Result<String?> =
        Result.success(null)

    suspend fun transcript(@Suppress("UNUSED_PARAMETER") videoId: String): Result<String> =
        Result.failure(IllegalStateException("Transcript unavailable"))

    private fun TrackItem.toMikasaSongItem(): SongItem = SongItem(
        id = videoId,
        title = title,
        artists = listOf(Artist(artist, artistBrowseId)),
        album = albumName?.let { Album(it, "") },
        duration = parseDurationSec(duration),
        thumbnail = thumbnail.orEmpty(),
        explicit = false,
        musicVideoType = WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig.MUSIC_VIDEO_TYPE_ATV,
    )

    private fun parseDurationSec(raw: String): Int? {
        val parts = raw.split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> null
        }
    }
}
