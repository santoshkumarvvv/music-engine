package com.metrolist.innertube

import android.content.Context
import android.content.SharedPreferences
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
import com.metrolist.innertubex.sabr.ExperimentalSabrApi
import com.metrolist.innertubex.sabr.SabrBootstrap
import com.metrolist.innertubex.sabr.toSabrBootstrap
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.time.ExperimentalTime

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
    val sabrBootstrap: SabrBootstrap? = null,
    val contentLengthBytes: Long? = null,
    val expiresAtEpochMs: Long? = null,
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
 * Default enabled PlayerConfigRepository backed by Faraday's remote player_configs.json
 * with optional SharedPreferences persistence so QuackJS cipher solving stays fast and current.
 */
private class DefaultPlayerConfigRepository : PlayerConfigRepository {
    companion object {
        private const val PREFS_NAME = "mikasa_faraday_config"
        private const val KEY_JSON = "cached_json"
        private const val KEY_AT_MS = "cached_at_ms"
        private const val KEY_SOURCE_URL = "cached_source_url"
        private const val KEY_ETAG = "cached_etag"
        const val DEFAULT_FARADAY_URL =
            "https://raw.githubusercontent.com/MetrolistGroup/faraday/master/registry/player_configs.json"
    }

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var memJson: String = ""

    @Volatile
    private var memAtMs: Long = 0L

    @Volatile
    private var memSourceUrl: String = ""

    @Volatile
    private var memEtag: String = ""

    fun attachContext(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        if (memJson.isEmpty()) memJson = sp.getString(KEY_JSON, "").orEmpty()
        if (memAtMs == 0L) memAtMs = sp.getLong(KEY_AT_MS, 0L)
        if (memSourceUrl.isEmpty()) memSourceUrl = sp.getString(KEY_SOURCE_URL, "").orEmpty()
        if (memEtag.isEmpty()) memEtag = sp.getString(KEY_ETAG, "").orEmpty()
    }

    override val enabled: Boolean = true
    override val sourceUrl: String = DEFAULT_FARADAY_URL
    override val defaultSourceUrl: String = DEFAULT_FARADAY_URL

    override var cachedJson: String
        get() = memJson
        set(value) {
            memJson = value
            prefs?.edit()?.putString(KEY_JSON, value)?.apply()
        }

    override var cachedAtMs: Long
        get() = memAtMs
        set(value) {
            memAtMs = value
            prefs?.edit()?.putLong(KEY_AT_MS, value)?.apply()
        }

    override var cachedSourceUrl: String
        get() = memSourceUrl
        set(value) {
            memSourceUrl = value
            prefs?.edit()?.putString(KEY_SOURCE_URL, value)?.apply()
        }

    override var cachedEtag: String
        get() = memEtag
        set(value) {
            memEtag = value
            prefs?.edit()?.putString(KEY_ETAG, value)?.apply()
        }
}

/**
 * Wrapper around MetrolistGroup's InnerTubeX v0.14.0 library (with built-in QuackJS cipher solver & SABR).
 */
object InnerTubeEngine {
    private const val TAG = "InnerTubeEngine"

    const val CHROME_131_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val defaultPlaybackHeaders = mapOf(
        "Referer" to "https://music.youtube.com",
        "Origin" to "https://music.youtube.com",
        "User-Agent" to CHROME_131_USER_AGENT,
    )

    private val sharedJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private const val STREAM_CACHE_CAPACITY = 24
    private const val STREAM_EXPIRY_SAFETY_MARGIN_MS = 60_000L
    private const val ATTESTATION_RETRY_WINDOW_MS = 60_000L
    private const val INITIAL_EMA_RESOLVE_MS = 3_000L

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prewarmStarted = AtomicBoolean(false)
    private val cacheLock = Any()
    private val resolvedStreamCache = object : LinkedHashMap<String, ResolvedStream>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ResolvedStream>?): Boolean =
            size > STREAM_CACHE_CAPACITY
    }
    private val inFlightResolves = LinkedHashMap<String, CompletableDeferred<ResolvedStream>>()
    private val attestationFirstFailureMsByVideo = LinkedHashMap<String, Long>()

    @Volatile
    private var emaResolveLatencyMs: Long = INITIAL_EMA_RESOLVE_MS

    private val playerConfigRepository = DefaultPlayerConfigRepository()

    fun attachContext(context: Context) {
        playerConfigRepository.attachContext(context)
        if (prewarmStarted.compareAndSet(false, true)) {
            engineScope.launch {
                runCatching { extractor.prewarm() }
                    .onFailure { Log.w(TAG, "extractor.prewarm() skipped: ${it.message}") }
            }
        }
    }

    fun averageResolveLatencyMs(): Long = emaResolveLatencyMs

    fun isStreamExpired(stream: ResolvedStream, nowEpochMs: Long = System.currentTimeMillis()): Boolean {
        val expiresAt = stream.expiresAtEpochMs ?: return false
        return nowEpochMs + STREAM_EXPIRY_SAFETY_MARGIN_MS >= expiresAt
    }

    fun invalidateCachedStream(videoId: String) {
        synchronized(cacheLock) {
            resolvedStreamCache.remove(videoId)
        }
        StreamSessionRegistry.invalidate(videoId)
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
        InnerTube(httpClient = httpClient).apply {
            useLoginForBrowse = true
        }
    }

    private val configStore: RemotePlayerConfigStore by lazy {
        RemotePlayerConfigStore(
            httpClient = client.httpClient,
            repository = playerConfigRepository,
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
        val allItems = page.items.toMutableList()
        val tracks = mutableListOf<TrackItem>()
        val artists = mutableListOf<ArtistProfile>()
        val albums = mutableListOf<AlbumCardData>()
        var artistIdx = 0

        fun collectItems(items: List<YTItem>) {
            items.forEach { item ->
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
        }

        collectItems(allItems)

        // If unfiltered search returned only top artists/albums (0 songs), automatically query SONGS filter too
        if (filter == null && tracks.isEmpty()) {
            val songsPage = runCatching {
                client.searchPage(query = query, filter = SearchFilter.SONGS)
            }.getOrNull()
            if (songsPage != null && songsPage.items.isNotEmpty()) {
                allItems.addAll(songsPage.items)
                collectItems(songsPage.items)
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

    @OptIn(ExperimentalSabrApi::class, ExperimentalTime::class)
    suspend fun player(videoId: String, trackTitle: String = videoId): ResolvedStream {
        val nowMs = System.currentTimeMillis()
        synchronized(cacheLock) {
            val cached = resolvedStreamCache[videoId]
            if (cached != null) {
                if (!isStreamExpired(cached, nowMs)) {
                    return cached
                }
                resolvedStreamCache.remove(videoId)
            }
        }

        val joinedDeferred: CompletableDeferred<ResolvedStream>
        val ownedDeferred: CompletableDeferred<ResolvedStream>?
        synchronized(cacheLock) {
            val existing = inFlightResolves[videoId]
            if (existing != null) {
                joinedDeferred = existing
                ownedDeferred = null
            } else {
                val created = CompletableDeferred<ResolvedStream>()
                inFlightResolves[videoId] = created
                joinedDeferred = created
                ownedDeferred = created
            }
        }

        if (ownedDeferred == null) {
            return joinedDeferred.await()
        }

        val startMs = System.currentTimeMillis()
        val job = engineScope.async {
            try {
                val resolved = resolvePlayerUncached(videoId, trackTitle)
                val elapsedMs = (System.currentTimeMillis() - startMs).coerceIn(100L, 20_000L)
                emaResolveLatencyMs = ((emaResolveLatencyMs * 7L) + (elapsedMs * 3L)) / 10L
                synchronized(cacheLock) {
                    resolvedStreamCache[videoId] = resolved
                    attestationFirstFailureMsByVideo.remove(videoId)
                }
                ownedDeferred.complete(resolved)
                resolved
            } catch (t: Throwable) {
                ownedDeferred.completeExceptionally(t)
                throw t
            } finally {
                synchronized(cacheLock) {
                    if (inFlightResolves[videoId] === ownedDeferred) {
                        inFlightResolves.remove(videoId)
                    }
                }
            }
        }
        return job.await()
    }

    private fun isAttestationError(error: Throwable?): Boolean {
        var cur: Throwable? = error
        while (cur != null) {
            val msg = cur.message.orEmpty()
            if (msg.contains("ATTESTATION", ignoreCase = true) ||
                msg.contains("poToken", ignoreCase = true) ||
                msg.contains("LOGIN_REQUIRED", ignoreCase = true)
            ) {
                return true
            }
            cur = cur.cause
        }
        return false
    }

    private fun withinAttestationRetryWindow(videoId: String): Boolean {
        val nowMs = System.currentTimeMillis()
        synchronized(cacheLock) {
            val firstMs = attestationFirstFailureMsByVideo[videoId]
            return if (firstMs == null) {
                attestationFirstFailureMsByVideo[videoId] = nowMs
                true
            } else {
                (nowMs - firstMs) <= ATTESTATION_RETRY_WINDOW_MS
            }
        }
    }

    @OptIn(ExperimentalSabrApi::class, ExperimentalTime::class)
    private suspend fun resolvePlayerUncached(videoId: String, trackTitle: String): ResolvedStream {
        val hints = ContentHints(wantVideo = false).withStreamCapabilities(
            allowHls = true,
            allowSabr = true,
            allowBoundedRange = true,
            allowProgressive = true,
        )

        var primaryError: Exception? = null

        // Primary path: InnerTubeExtractor (auto client selection + QuackJS cipher solver + SABR support)
        // Exclude TVHTML5_SAMSUNG to avoid its 4s MAX_PRE_ROLL_WAIT_MS ad-blocking backoff delay.
        try {
            val extracted = extractor.extract(
                videoId = videoId,
                hints = hints,
                excludedClients = setOf("TVHTML5_SAMSUNG"),
                audioQuality = AudioQuality.HIGH,
            )
            if (extracted != null) {
                val expiresAtMs = extracted.expiresAt?.toEpochMilliseconds()
                val sabr = extracted.sabrBootstrap
                if (sabr != null) {
                    Log.d(
                        TAG,
                        "player('$trackTitle'): resolved SABR via InnerTubeExtractor (${extracted.clientName}, itag=${extracted.itag}, bitrate=${extracted.bitrate})",
                    )
                    return ResolvedStream(
                        url = "sabr://$videoId",
                        headers = extracted.headers,
                        clientName = extracted.clientName,
                        itag = extracted.itag,
                        mimeType = extracted.mimeType,
                        bitrate = extracted.bitrate,
                        sabrBootstrap = sabr,
                        contentLengthBytes = extracted.contentLengthBytes ?: sabr.contentLengthBytes,
                        expiresAtEpochMs = expiresAtMs,
                    )
                }
                if (extracted.audioUrl.startsWith("http", ignoreCase = true)) {
                    Log.d(
                        TAG,
                        "player('$trackTitle'): resolved HTTP via InnerTubeExtractor (${extracted.clientName}, itag=${extracted.itag}, bitrate=${extracted.bitrate})",
                    )
                    return ResolvedStream(
                        url = extracted.audioUrl,
                        headers = extracted.headers.ifEmpty { defaultPlaybackHeaders },
                        clientName = extracted.clientName,
                        itag = extracted.itag,
                        mimeType = extracted.mimeType,
                        bitrate = extracted.bitrate,
                        sabrBootstrap = null,
                        contentLengthBytes = extracted.contentLengthBytes,
                        expiresAtEpochMs = expiresAtMs,
                    )
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            primaryError = e
            Log.e("ERROR", "InnerTubeExtractor primary path failed for '$trackTitle' ($videoId): ${e.message}", e)
            if (isAttestationError(e) && !withinAttestationRetryWindow(videoId)) {
                throw IllegalStateException(
                    "Attestation retry window (60s) exhausted for '$trackTitle' ($videoId): ${e.message}",
                    e,
                )
            }
        }

        // Secondary fallback chain: try WEB_REMIX first when authenticated cookies exist, otherwise cookie-less VR/embedded clients
        val fallbackClients = buildList {
            if (!client.cookie.isNullOrBlank()) {
                add(YouTubeClient.WEB_REMIX)
            }
            add(YouTubeClient.ANDROID_VR_1_61_48)
            add(YouTubeClient.ANDROID_VR_NO_AUTH)
            add(YouTubeClient.TVHTML5_SIMPLY_EMBEDDED_PLAYER)
        }
        var lastError: Exception? = primaryError
        var hlsFallback: ResolvedStream? = null

        for (ytClient in fallbackClients) {
            try {
                val response = client.player(client = ytClient, videoId = videoId)
                val playerResp: PlayerResponse = response.body()
                val expiresAtMs = playerResp.streamingData?.expiresInSeconds
                    ?.takeIf { it > 0 }
                    ?.let { System.currentTimeMillis() + it * 1000L }
                val adaptiveAudio = playerResp.streamingData?.adaptiveFormats.orEmpty()
                    .filter { it.mimeType.startsWith("audio/", ignoreCase = true) || it.isAudio }
                    .sortedByDescending { it.bitrate }

                // 1) Direct audio URL without signatureCipher
                val direct = adaptiveAudio.firstOrNull {
                    !it.url.isNullOrBlank() && it.signatureCipher.isNullOrBlank() && it.cipher.isNullOrBlank()
                } ?: playerResp.streamingData?.formats.orEmpty()
                    .filter { !it.url.isNullOrBlank() }
                    .maxByOrNull { it.bitrate }

                if (!direct?.url.isNullOrBlank()) {
                    Log.d(
                        TAG,
                        "player('$trackTitle'): resolved direct fallback (${ytClient.clientName}/${ytClient.clientVersion}, itag=${direct!!.itag})",
                    )
                    return ResolvedStream(
                        url = direct.url!!,
                        headers = defaultPlaybackHeaders,
                        clientName = ytClient.clientName,
                        itag = direct.itag,
                        mimeType = direct.mimeType,
                        bitrate = direct.bitrate,
                        contentLengthBytes = direct.contentLength,
                        expiresAtEpochMs = expiresAtMs,
                    )
                }

                // 2) SABR bootstrap fallback if serverAbrStreamingUrl is available
                val bestAudioFormat = adaptiveAudio.firstOrNull()
                if (bestAudioFormat != null && !playerResp.streamingData?.serverAbrStreamingUrl.isNullOrBlank()) {
                    val sabr = runCatching {
                        if (ytClient.useSabr) {
                            playerResp.toSabrBootstrap(client = ytClient, audioFormat = bestAudioFormat)
                        } else {
                            playerResp.toSabrBootstrap(
                                clientId = ytClient.clientId.toInt(),
                                clientVersion = ytClient.clientVersion,
                                audioFormat = bestAudioFormat,
                                requestUserAgent = ytClient.userAgent,
                            )
                        }
                    }.getOrNull()
                    if (sabr != null) {
                        Log.d(
                            TAG,
                            "player('$trackTitle'): resolved SABR fallback (${ytClient.clientName}, itag=${bestAudioFormat.itag})",
                        )
                        return ResolvedStream(
                            url = "sabr://$videoId",
                            headers = emptyMap(),
                            clientName = ytClient.clientName,
                            itag = bestAudioFormat.itag,
                            mimeType = bestAudioFormat.mimeType,
                            bitrate = bestAudioFormat.bitrate,
                            sabrBootstrap = sabr,
                            contentLengthBytes = sabr.contentLengthBytes,
                            expiresAtEpochMs = expiresAtMs,
                        )
                    }
                }

                // 3) Save HLS manifest only as final fallback after all clients are checked
                if (hlsFallback == null) {
                    val hls = playerResp.streamingData?.hlsManifestUrl?.takeIf { it.startsWith("http") }
                    if (hls != null) {
                        hlsFallback = ResolvedStream(
                            url = hls,
                            headers = defaultPlaybackHeaders,
                            clientName = ytClient.clientName,
                            itag = 0,
                            mimeType = "application/x-mpegURL",
                            bitrate = null,
                            expiresAtEpochMs = expiresAtMs,
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                lastError = e
                Log.w(TAG, "Fallback client (${ytClient.clientName}) failed for '$trackTitle': ${e.message}")
                if (isAttestationError(e) && !withinAttestationRetryWindow(videoId)) {
                    break
                }
            }
        }

        // Final fallback: HLS manifest if any client returned one
        if (hlsFallback != null) {
            Log.d(TAG, "player('$trackTitle'): resolved via final HLS fallback (${hlsFallback.clientName})")
            return hlsFallback
        }

        throw IllegalStateException(
            "Unable to resolve playable audio stream for '$trackTitle' ($videoId): ${lastError?.message ?: "no playable formats"}",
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
