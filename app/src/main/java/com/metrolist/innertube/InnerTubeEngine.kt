package com.metrolist.innertube

import android.util.Log
import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.cipher.PlayerConfigRepository
import com.metrolist.innertubex.cipher.RemotePlayerConfigStore
import com.metrolist.innertubex.cipher.YouTubeCipherService
import com.metrolist.innertubex.extraction.AudioQuality
import com.metrolist.innertubex.extraction.ContentHints
import com.metrolist.innertubex.extraction.InnerTubeExtractor
import com.metrolist.innertubex.extraction.YtConfigParserImpl
import com.metrolist.innertubex.models.YouTubeClient
import com.metrolist.innertubex.models.response.PlayerResponse
import com.metrolist.innertubex.pages.AlbumItem
import com.metrolist.innertubex.pages.ArtistItem
import com.metrolist.innertubex.pages.BrowseLink
import com.metrolist.innertubex.pages.BrowsePage
import com.metrolist.innertubex.pages.EpisodeItem
import com.metrolist.innertubex.pages.PageContinuation
import com.metrolist.innertubex.pages.PlaylistItem
import com.metrolist.innertubex.pages.SearchFilter
import com.metrolist.innertubex.pages.SearchPage
import com.metrolist.innertubex.pages.Section
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.albumPage
import com.metrolist.innertubex.pages.artistPage
import com.metrolist.innertubex.pages.browsePage
import com.metrolist.innertubex.pages.home
import com.metrolist.innertubex.pages.playlistPage
import com.metrolist.innertubex.pages.searchPage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

data class HomeSectionData(
    val header: String,
    val items: List<YTItem>,
    val tracks: List<TrackItem>,
    val artists: List<ArtistProfile>,
    val albums: List<AlbumCardData>,
)

data class AlbumCardData(
    val id: String,
    val title: String,
    val subtitle: String?,
    val artworkUrl: String?,
    val isPlaylist: Boolean,
    val year: Int? = null,
)

data class HomePage(
    val title: String?,
    val chips: List<BrowseLink>,
    val sections: List<HomeSectionData>,
    val continuation: PageContinuation?,
)

data class SearchResult(
    val items: List<YTItem>,
    val tracks: List<TrackItem>,
    val artists: List<ArtistProfile>,
    val albums: List<AlbumCardData>,
    val continuation: PageContinuation?,
)

data class ResolvedStream(
    val url: String,
    val headers: Map<String, String>,
    val clientName: String,
    val itag: Int,
    val mimeType: String?,
    val bitrate: Int?,
)

data class ArtistPageData(
    val artist: ArtistItem,
    val description: String?,
    val subscriberCountText: String?,
    val topTracks: List<TrackItem>,
    val albums: List<AlbumItem>,
    val singles: List<AlbumItem>,
    val relatedArtists: List<ArtistProfile>,
    val sections: List<Section>,
)

/**
 * Wrapper around MetrolistGroup's InnerTubeX v0.14.0 library (with built-in QuackJS cipher solver).
 */
object InnerTubeEngine {
    private const val TAG = "InnerTubeEngine"

    const val CHROME_131_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val sharedJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val httpClient: HttpClient by lazy {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(sharedJson)
            }
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000L
                requestTimeoutMillis = 30_000L
                socketTimeoutMillis = 15_000L
            }
        }
    }

    val client: InnerTube by lazy {
        InnerTube(httpClient = httpClient)
    }

    private val configStore: RemotePlayerConfigStore by lazy {
        RemotePlayerConfigStore(
            httpClient = client.httpClient,
            repository = PlayerConfigRepository.disabled(),
        )
    }

    private val cipherService: YouTubeCipherService by lazy {
        YouTubeCipherService(
            httpClient = client.httpClient,
            remotePlayerConfigStore = configStore,
        )
    }

    private val extractor: InnerTubeExtractor by lazy {
        InnerTubeExtractor(
            configParser = YtConfigParserImpl(
                httpClient = client.httpClient,
                innerTube = client,
                remotePlayerConfigStore = configStore,
                cipherService = cipherService,
            ),
            cipherService = cipherService,
            innerTube = client,
        )
    }

    suspend fun home(params: String? = null): HomePage {
        val page: BrowsePage = client.home(params)
        val mappedSections = page.sections.mapIndexedNotNull { idx, section ->
            mapSection(section, fallbackHeader = if (idx == 0) "Picked for you" else "Recommended #${idx + 1}")
        }
        return HomePage(
            title = page.title,
            chips = page.chips,
            sections = mappedSections,
            continuation = page.continuation,
        )
    }

    suspend fun search(query: String, filter: SearchFilter? = null): SearchResult {
        val page: SearchPage = client.searchPage(query = query, filter = filter)
        val allItems = page.items
        val tracks = mutableListOf<TrackItem>()
        val artists = mutableListOf<ArtistProfile>()
        val albums = mutableListOf<AlbumCardData>()
        var artistIdx = 0

        allItems.forEach { item ->
            when (item) {
                is SongItem -> tracks.add(item.toTrackItem())
                is EpisodeItem -> tracks.add(item.toTrackItem())
                is ArtistItem -> {
                    artists.add(item.toArtistProfile(shapeType = artistIdx % 3))
                    artistIdx++
                }
                is AlbumItem -> albums.add(item.toAlbumCard())
                is PlaylistItem -> albums.add(item.toAlbumCard())
                else -> Unit
            }
        }

        return SearchResult(
            items = allItems,
            tracks = tracks.distinctBy { it.videoId },
            artists = artists.distinctBy { it.browseId ?: it.name.lowercase() },
            albums = albums.distinctBy { it.id },
            continuation = page.continuation,
        )
    }

    suspend fun player(videoId: String, trackTitle: String = videoId): ResolvedStream {
        val hints = ContentHints(wantVideo = false).withStreamCapabilities(
            allowHls = true,
            allowSabr = false,
            allowBoundedRange = true,
            allowProgressive = true,
        )

        // Primary path: InnerTubeExtractor (auto client selection + QuackJS signature/n-param decipher)
        try {
            val extracted = extractor.extract(
                videoId = videoId,
                hints = hints,
                audioQuality = AudioQuality.HIGH,
            )
            if (extracted != null && extracted.audioUrl.startsWith("http", ignoreCase = true)) {
                Log.d(
                    TAG,
                    "player('$trackTitle'): resolved via InnerTubeExtractor (${extracted.clientName}, itag=${extracted.itag}, bitrate=${extracted.bitrate})",
                )
                return ResolvedStream(
                    url = extracted.audioUrl,
                    headers = extracted.headers,
                    clientName = extracted.clientName,
                    itag = extracted.itag,
                    mimeType = extracted.mimeType,
                    bitrate = extracted.bitrate,
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "InnerTubeExtractor primary path failed for '$trackTitle': ${e.message}", e)
        }

        // Secondary direct PlayerResponse fallback across InnerTubeX clients
        val fallbackClients = listOf(
            YouTubeClient.ANDROID_VR_1_61_48,
            YouTubeClient.ANDROID_VR_NO_AUTH,
            YouTubeClient.TVHTML5_SIMPLY_EMBEDDED_PLAYER,
        )

        var lastError: Exception? = null
        for (ytClient in fallbackClients) {
            try {
                val response = client.player(client = ytClient, videoId = videoId)
                val playerResp: PlayerResponse = response.body()
                val adaptiveAudio = playerResp.streamingData?.adaptiveFormats.orEmpty()
                    .filter { it.mimeType.startsWith("audio/", ignoreCase = true) || it.isAudio }
                    .sortedByDescending { it.bitrate }

                val direct = adaptiveAudio.firstOrNull {
                    !it.url.isNullOrBlank() && it.signatureCipher.isNullOrBlank() && it.cipher.isNullOrBlank()
                } ?: playerResp.streamingData?.formats.orEmpty()
                    .filter { !it.url.isNullOrBlank() }
                    .maxByOrNull { it.bitrate }

                if (!direct?.url.isNullOrBlank()) {
                    Log.d(
                        TAG,
                        "player('$trackTitle'): resolved via direct PlayerResponse (${ytClient.clientName}/${ytClient.clientVersion}, itag=${direct!!.itag})",
                    )
                    return ResolvedStream(
                        url = direct.url!!,
                        headers = mapOf(
                            "Referer" to "https://music.youtube.com",
                            "Origin" to "https://music.youtube.com",
                            "User-Agent" to CHROME_131_USER_AGENT,
                        ),
                        clientName = ytClient.clientName,
                        itag = direct.itag,
                        mimeType = direct.mimeType,
                        bitrate = direct.bitrate,
                    )
                }

                val hls = playerResp.streamingData?.hlsManifestUrl?.takeIf { it.startsWith("http") }
                if (hls != null) {
                    return ResolvedStream(
                        url = hls,
                        headers = mapOf(
                            "Referer" to "https://music.youtube.com",
                            "Origin" to "https://music.youtube.com",
                            "User-Agent" to CHROME_131_USER_AGENT,
                        ),
                        clientName = ytClient.clientName,
                        itag = 0,
                        mimeType = "application/x-mpegURL",
                        bitrate = null,
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                lastError = e
                Log.w(TAG, "Direct PlayerResponse fallback failed (${ytClient.clientName}) for '$trackTitle': ${e.message}")
            }
        }

        throw IllegalStateException(
            "Unable to resolve playable audio stream for '$trackTitle' via InnerTubeX player",
            lastError,
        )
    }

    suspend fun artist(browseId: String): ArtistPageData? {
        val page = client.artistPage(browseId) ?: return null
        val topTracks = mutableListOf<TrackItem>()
        val albums = mutableListOf<AlbumItem>()
        val singles = mutableListOf<AlbumItem>()
        val relatedArtists = mutableListOf<ArtistProfile>()
        var artistIdx = 0

        page.sections.forEach { section ->
            val lowerTitle = section.title.orEmpty().lowercase()
            val isSinglesSection = lowerTitle.contains("single") || lowerTitle.contains("ep")
            section.items.forEach { item ->
                when (item) {
                    is SongItem -> topTracks.add(item.toTrackItem())
                    is EpisodeItem -> topTracks.add(item.toTrackItem())
                    is AlbumItem -> {
                        if (isSinglesSection) singles.add(item) else albums.add(item)
                    }
                    is ArtistItem -> {
                        relatedArtists.add(item.toArtistProfile(shapeType = artistIdx % 3))
                        artistIdx++
                    }
                    else -> Unit
                }
            }
        }

        return ArtistPageData(
            artist = page.artist,
            description = page.description,
            subscriberCountText = page.subscriberCountText,
            topTracks = topTracks.distinctBy { it.videoId },
            albums = albums.distinctBy { it.id },
            singles = singles.distinctBy { it.id },
            relatedArtists = relatedArtists.distinctBy { it.browseId ?: it.name.lowercase() },
            sections = page.sections,
        )
    }

    suspend fun resolveArtistBrowseId(artistName: String): String? {
        val result = client.searchPage(query = artistName, filter = SearchFilter.ARTISTS)
        return result.items
            .filterIsInstance<ArtistItem>()
            .firstOrNull { it.id.startsWith("UC") }
            ?.id
            ?: result.items.filterIsInstance<ArtistItem>().firstOrNull()?.id
    }

    suspend fun albumTracks(browseId: String): List<TrackItem> {
        val page = client.albumPage(browseId) ?: return emptyList()
        return page.songs.map { it.toTrackItem() }.distinctBy { it.videoId }
    }

    suspend fun playlistTracks(playlistId: String): List<TrackItem> {
        val page = client.playlistPage(playlistId) ?: return emptyList()
        return page.items.items.mapNotNull { item ->
            when (item) {
                is SongItem -> item.toTrackItem()
                is EpisodeItem -> item.toTrackItem()
                else -> null
            }
        }.distinctBy { it.videoId }
    }

    suspend fun browseTracks(browseId: String): List<TrackItem> {
        val page = client.browsePage(browseId)
        return page.sections.flatMap { section ->
            section.items.mapNotNull { item ->
                when (item) {
                    is SongItem -> item.toTrackItem()
                    is EpisodeItem -> item.toTrackItem()
                    else -> null
                }
            }
        }.distinctBy { it.videoId }
    }

    private fun mapSection(section: Section, fallbackHeader: String): HomeSectionData? {
        if (section.items.isEmpty()) return null
        val header = section.title?.trim()?.takeIf { it.isNotEmpty() } ?: fallbackHeader
        val tracks = mutableListOf<TrackItem>()
        val artists = mutableListOf<ArtistProfile>()
        val albums = mutableListOf<AlbumCardData>()
        var artistIdx = 0

        section.items.forEach { item ->
            when (item) {
                is SongItem -> tracks.add(item.toTrackItem())
                is EpisodeItem -> tracks.add(item.toTrackItem())
                is ArtistItem -> {
                    artists.add(item.toArtistProfile(shapeType = artistIdx % 3))
                    artistIdx++
                }
                is AlbumItem -> albums.add(item.toAlbumCard())
                is PlaylistItem -> albums.add(item.toAlbumCard())
                else -> Unit
            }
        }

        return HomeSectionData(
            header = header,
            items = section.items,
            tracks = tracks.distinctBy { it.videoId },
            artists = artists.distinctBy { it.browseId ?: it.name.lowercase() },
            albums = albums.distinctBy { it.id },
        )
    }

    private fun AlbumItem.toAlbumCard(): AlbumCardData {
        val artistText = artists.map { it.name.trim() }.filter { it.isNotEmpty() }.joinToString(", ")
        val sub = listOfNotNull(
            artistText.takeIf { it.isNotBlank() },
            year?.toString(),
        ).joinToString(" • ").ifBlank { "Album" }
        return AlbumCardData(
            id = id,
            title = title.trim().ifBlank { "Album" },
            subtitle = sub,
            artworkUrl = upgradeThumbnailUrl(thumbnail),
            isPlaylist = false,
            year = year,
        )
    }

    private fun PlaylistItem.toAlbumCard(): AlbumCardData =
        AlbumCardData(
            id = id,
            title = title.trim().ifBlank { "Playlist" },
            subtitle = subtitle?.takeIf { it.isNotBlank() } ?: author?.name ?: "Playlist",
            artworkUrl = upgradeThumbnailUrl(thumbnail),
            isPlaylist = true,
            year = null,
        )
}
