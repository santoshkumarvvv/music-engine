package com.metrolist.innertube

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.Parameters
import io.ktor.http.URLBuilder
import io.ktor.http.parseQueryString
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import java.util.regex.Pattern
import org.mozilla.javascript.Context as RhinoContext
import org.mozilla.javascript.Function as RhinoFunction
import org.mozilla.javascript.Scriptable
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class PlayerResponse(
    val streamingData: StreamingData? = null,
)

@Serializable
data class StreamingData(
    val formats: List<Format> = emptyList(),
    val adaptiveFormats: List<Format> = emptyList(),
)

@Serializable
data class Format(
    val itag: Int = 0,
    val url: String? = null,
    val signatureCipher: String? = null,
    val mimeType: String? = null,
    val bitrate: Long = 0L,
    val audioQuality: String? = null,
)

@Serializable
data class PlayerBody(
    val context: Context,
    val videoId: String,
    val playlistId: String? = null,
    val playbackContext: PlaybackContext? = null,
    val serviceIntegrityDimensions: ServiceIntegrityDimensions? = null,
) {
    @Serializable
    data class PlaybackContext(
        val contentPlaybackContext: ContentPlaybackContext,
    ) {
        @Serializable
        data class ContentPlaybackContext(
            val signatureTimestamp: Int,
        )
    }

    @Serializable
    data class ServiceIntegrityDimensions(
        val poToken: String,
    )
}

@Serializable
data class Context(
    val client: Client,
    val thirdParty: ThirdParty? = null,
    val request: Request? = null,
    val user: User? = null,
) {
    @Serializable
    data class Client(
        val clientName: String? = null,
        val clientVersion: String? = null,
        val platform: String? = null,
        val androidSdkVersion: Int? = null,
        val hl: String? = null,
        val gl: String? = null,
        val visitorData: String? = null,
    )

    @Serializable
    data class ThirdParty(
        val embedUrl: String,
    )

    @Serializable
    data class Request(
        val useSsl: Boolean,
        val internalExperimentFlags: List<String> = emptyList(),
    )

    @Serializable
    data class User(
        val lockedSafetyMode: Boolean = false,
    )
}

data class YouTubeLocale(
    val hl: String = "en",
    val gl: String = "IN",
)

data class YouTubeClient(
    val clientName: String = "WEB_REMIX",
    val clientVersion: String = "1.20260121.03.00",
    val userAgent: String = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
    val platform: String? = "DESKTOP",
    val androidSdkVersion: Int? = null,
    val clientNameHeaderId: String = "67",
    val isEmbedded: Boolean = false,
    val useSignatureTimestamp: Boolean = false,
    val useWebPoTokens: Boolean = false,
) {
    fun toContext(
        locale: YouTubeLocale,
        visitorData: String?,
        dataSyncId: String?,
    ): Context {
        val cleanHl = locale.hl.trim().takeIf { it.isNotEmpty() }
        val cleanGl = locale.gl.trim().takeIf { it.isNotEmpty() }
        val cleanPlatform = platform?.trim()?.takeIf { it.isNotEmpty() }
        val cleanVisitor = visitorData?.trim()?.takeIf { it.isNotEmpty() }

        return Context(
            client = Context.Client(
                clientName = clientName,
                clientVersion = clientVersion,
                platform = cleanPlatform,
                androidSdkVersion = androidSdkVersion,
                hl = cleanHl,
                gl = cleanGl,
                visitorData = cleanVisitor,
            ),
            request = Context.Request(useSsl = true),
        )
    }

    companion object {
        const val WEB_REMIX_VERSION = "1.20260121.03.00"
        const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        const val ANDROID_VR_USER_AGENT =
            "com.google.android.apps.youtube.vr.oculus/1.61.48 (Linux; U; Android 11; en_US; Quest 3; Build/SQ3A.220605.009.A1; Cronet/113.0.5672.24)"

        val WEB_REMIX = YouTubeClient(
            clientName = "WEB_REMIX",
            clientVersion = WEB_REMIX_VERSION,
            userAgent = DESKTOP_USER_AGENT,
            platform = "DESKTOP",
            androidSdkVersion = null,
            clientNameHeaderId = "67",
            useSignatureTimestamp = false,
        )

        val WEB = WEB_REMIX

        val ANDROID_VR = YouTubeClient(
            clientName = "ANDROID_VR",
            clientVersion = "1.61.48",
            userAgent = ANDROID_VR_USER_AGENT,
            platform = null,
            androidSdkVersion = 30,
            clientNameHeaderId = "28",
            useSignatureTimestamp = false,
        )

        val ANDROID_VR_STREAM = YouTubeClient(
            clientName = "ANDROID_VR",
            clientVersion = "1.61.48",
            userAgent = ANDROID_VR_USER_AGENT,
            platform = null,
            androidSdkVersion = 30,
            clientNameHeaderId = "28",
            useSignatureTimestamp = false,
        )

        val TVHTML5_EMBEDDED = YouTubeClient(
            clientName = "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
            clientVersion = "2.20240101.00",
            userAgent = DESKTOP_USER_AGENT,
            platform = null,
            androidSdkVersion = null,
            clientNameHeaderId = "85",
            isEmbedded = true,
            useSignatureTimestamp = true,
        )

        val TVHTML5_SIMPLY_EMBEDDED = TVHTML5_EMBEDDED
    }
}

@Serializable
data class BrowseBody(
    val context: Context,
    val browseId: String? = null,
    val continuation: String? = null,
)

@Serializable
data class BrowseResponse(
    val responseContext: ResponseContext? = null,
    val contents: BrowseContents? = null,
    val onResponseReceivedActions: List<ResponseAction> = emptyList(),
    val continuationContents: ContinuationContents? = null,
)

@Serializable
data class ResponseContext(
    val visitorData: String? = null,
)

@Serializable
data class BrowseContents(
    val singleColumnBrowseResultsRenderer: SingleColumnBrowseResultsRenderer? = null,
    val sectionListRenderer: SectionListRenderer? = null,
)

@Serializable
data class SingleColumnBrowseResultsRenderer(
    val tabs: List<TabWrapper> = emptyList(),
)

@Serializable
data class TabWrapper(
    val tabRenderer: TabRenderer? = null,
)

@Serializable
data class TabRenderer(
    val content: TabContent? = null,
)

@Serializable
data class TabContent(
    val sectionListRenderer: SectionListRenderer? = null,
)

@Serializable
data class SectionListRenderer(
    val contents: List<SectionContent> = emptyList(),
    val continuations: List<ContinuationData> = emptyList(),
)

@Serializable
data class ContinuationContents(
    val sectionListRenderer: SectionListRenderer? = null,
    val musicPlaylistShelfRenderer: MusicPlaylistShelfRenderer? = null,
)

@Serializable
data class ResponseAction(
    val appendContinuationItemsAction: AppendContinuationItemsAction? = null,
)

@Serializable
data class AppendContinuationItemsAction(
    val continuationItems: List<SectionContent> = emptyList(),
)

@Serializable
data class ContinuationData(
    val nextContinuationData: NextContinuationData? = null,
)

@Serializable
data class NextContinuationData(
    val continuation: String? = null,
)

@Serializable
data class SectionContent(
    val musicCarouselShelfRenderer: MusicCarouselShelfRenderer? = null,
    val musicShelfRenderer: MusicShelfRenderer? = null,
    val musicPlaylistShelfRenderer: MusicPlaylistShelfRenderer? = null,
    val gridRenderer: GridRenderer? = null,
)

@Serializable
data class MusicCarouselShelfRenderer(
    val header: CarouselHeader? = null,
    val contents: List<ShelfItemWrapper> = emptyList(),
)

@Serializable
data class CarouselHeader(
    val musicCarouselShelfBasicHeaderRenderer: CarouselBasicHeaderRenderer? = null,
)

@Serializable
data class CarouselBasicHeaderRenderer(
    val title: RunsText? = null,
)

@Serializable
data class MusicShelfRenderer(
    val title: RunsText? = null,
    val contents: List<ShelfItemWrapper> = emptyList(),
    val continuations: List<ContinuationData> = emptyList(),
)

@Serializable
data class MusicPlaylistShelfRenderer(
    val contents: List<ShelfItemWrapper> = emptyList(),
    val continuations: List<ContinuationData> = emptyList(),
)

@Serializable
data class GridRenderer(
    val items: List<ShelfItemWrapper> = emptyList(),
)

@Serializable
data class ShelfItemWrapper(
    val musicResponsiveListItemRenderer: MusicResponsiveListItemRenderer? = null,
    val musicTwoRowItemRenderer: MusicTwoRowItemRenderer? = null,
)

@Serializable
data class MusicResponsiveListItemRenderer(
    val flexColumns: List<FlexColumn> = emptyList(),
    val fixedColumns: List<FixedColumn> = emptyList(),
    val thumbnail: ThumbnailContainer? = null,
    val playlistItemData: PlaylistItemData? = null,
)

@Serializable
data class MusicTwoRowItemRenderer(
    val title: RunsText? = null,
    val subtitle: RunsText? = null,
    val thumbnailRenderer: ThumbnailRenderer? = null,
    val navigationEndpoint: NavigationEndpoint? = null,
)

@Serializable
data class FlexColumn(
    val musicResponsiveListItemFlexColumnRenderer: FlexColumnRenderer? = null,
)

@Serializable
data class FlexColumnRenderer(
    val text: RunsText? = null,
)

@Serializable
data class FixedColumn(
    val musicResponsiveListItemFixedColumnRenderer: FixedColumnRenderer? = null,
)

@Serializable
data class FixedColumnRenderer(
    val text: RunsText? = null,
)

@Serializable
data class ThumbnailContainer(
    val musicThumbnailRenderer: ThumbnailRenderer? = null,
)

@Serializable
data class ThumbnailRenderer(
    val thumbnail: ThumbnailImageList? = null,
    val musicThumbnailRenderer: ThumbnailRenderer? = null,
)

@Serializable
data class ThumbnailImageList(
    val thumbnails: List<ThumbnailImage> = emptyList(),
)

@Serializable
data class ThumbnailImage(
    val url: String? = null,
)

@Serializable
data class PlaylistItemData(
    val videoId: String? = null,
)

@Serializable
data class NavigationEndpoint(
    val watchEndpoint: WatchEndpoint? = null,
    val browseEndpoint: BrowseEndpoint? = null,
)

@Serializable
data class WatchEndpoint(
    val videoId: String? = null,
)

@Serializable
data class BrowseEndpoint(
    val browseId: String? = null,
    val canonicalBaseUrl: String? = null,
)

@Serializable
data class RunsText(
    val runs: List<TextRun> = emptyList(),
)

@Serializable
data class TextRun(
    val text: String? = null,
    val navigationEndpoint: NavigationEndpoint? = null,
)

@Serializable
data class SearchBody(
    val context: Context,
    val query: String,
    val params: String? = null,
    val continuation: String? = null,
)

@Serializable
data class SearchResponse(
    val responseContext: ResponseContext? = null,
    val contents: SearchContents? = null,
    val continuationContents: SearchContinuationContents? = null,
)

@Serializable
data class SearchContents(
    val tabbedSearchResultsRenderer: TabbedSearchResultsRenderer? = null,
    val sectionListRenderer: SectionListRenderer? = null,
)

@Serializable
data class TabbedSearchResultsRenderer(
    val tabs: List<SearchTabWrapper> = emptyList(),
)

@Serializable
data class SearchTabWrapper(
    val tabRenderer: TabRenderer? = null,
)

@Serializable
data class SearchContinuationContents(
    val musicShelfRenderer: MusicShelfRenderer? = null,
    val sectionListRenderer: SectionListRenderer? = null,
)

data class SearchResultItem(
    val videoId: String?,
    val title: String,
    val artist: String?,
    val thumbnail: String?,
)

data class SearchResult(
    val items: List<SearchResultItem>,
    val continuationToken: String?,
)

data class Item(
    val title: String,
    val thumbnail: String?,
    val artist: String?,
    val duration: String?,
    val videoId: String?,
    val browseId: String? = null,
    val canonicalBaseUrl: String? = null,
    val isTwoRowItem: Boolean = false,
)

data class Carousel(
    val title: String?,
    val items: List<Item>,
)

data class Section(
    val title: String?,
    val carousels: List<Carousel>,
    val items: List<Item>,
)

data class YouTubeDataPage(
    val sections: List<Section>,
    val continuationToken: String?,
)

enum class BrowseStrategy {
    HOME,
    ARTIST,
    PLAYLIST,
    GENRE_GROUP,
    CONTINUATION;

    companion object {
        fun from(browseId: String?, continuationToken: String?): BrowseStrategy = when {
            !continuationToken.isNullOrBlank() -> CONTINUATION
            browseId.isNullOrBlank() || browseId == "FEmusic_home" -> HOME
            browseId.startsWith("UC") -> ARTIST
            browseId.startsWith("VL") || browseId.startsWith("PL") -> PLAYLIST
            else -> GENRE_GROUP
        }
    }
}

suspend fun <T> withRetry(
    times: Int = 2,
    delayMillis: Long = 500L,
    block: suspend () -> T,
): T {
    var attemptsLeft = times
    while (true) {
        try {
            return block()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            if (attemptsLeft <= 0) throw e
            attemptsLeft--
            delay(delayMillis)
        }
    }
}

class InnerTube(
    private val httpClient: HttpClient,
    private val locale: YouTubeLocale = YouTubeLocale(),
    private var visitorData: String? = null,
    private var dataSyncId: String? = null,
    private val authorization: String? = null,
    private val baseUrl: String = "https://music.youtube.com/youtubei/v1/",
) {
    companion object {
        private const val TAG = "InnerTubeEngine"

        @OptIn(ExperimentalSerializationApi::class)
        private val jsonParser = Json {
            ignoreUnknownKeys = true
            isLenient = true
            explicitNulls = false
            encodeDefaults = false
        }

        private val sharedHttpClient: HttpClient by lazy {
            HttpClient(OkHttp) {
                install(ContentNegotiation) {
                    json(jsonParser)
                }
            }
        }

        val instance: InnerTube by lazy {
            InnerTube(
                httpClient = sharedHttpClient,
                locale = YouTubeLocale(hl = "en", gl = "IN"),
            )
        }
    }

    suspend fun generateVisitorData(client: YouTubeClient = YouTubeClient.WEB_REMIX): String {
        visitorData?.takeIf { it.isNotBlank() }?.let { return it }

        val extracted: String? = try {
            val html = withRetry(times = 2, delayMillis = 500L) {
                httpClient.get("https://music.youtube.com/") {
                    header("User-Agent", client.userAgent)
                    header("Accept-Language", "en-US,en;q=0.9")
                }.bodyAsText()
            }
            Regex(""""VISITOR_DATA"\s*:\s*"([^"]+)"""").find(html)?.groupValues?.getOrNull(1)
                ?: Regex("""ytcfg\.set\(\s*\{[^}]*"VISITOR_DATA"\s*:\s*"([^"]+)"""").find(html)
                    ?.groupValues?.getOrNull(1)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "generateVisitorData: failed fetching music.youtube.com homepage", e)
            throw IllegalStateException("Failed to fetch VISITOR_DATA from music.youtube.com homepage: ${e.message}", e)
        }?.takeIf { it.isNotBlank() }

        if (extracted != null) {
            visitorData = extracted
            return extracted
        }

        val missingError = IllegalStateException("VISITOR_DATA not found in music.youtube.com homepage HTML")
        Log.e(TAG, "generateVisitorData: VISITOR_DATA missing in homepage HTML", missingError)
        throw missingError
    }

    suspend fun player(
        client: YouTubeClient = YouTubeClient.ANDROID_VR,
        videoId: String,
        playlistId: String? = null,
        signatureTimestamp: Int? = null,
        poToken: String? = null,
    ): PlayerResponse {
        val effectiveClient = if (client.clientName == "WEB_REMIX" || client.clientName == "WEB") {
            YouTubeClient.ANDROID_VR
        } else {
            client
        }
        val activeVisitorData = visitorData ?: generateVisitorData(YouTubeClient.WEB_REMIX)
        val baseContext = effectiveClient.toContext(locale, activeVisitorData, dataSyncId)
        val context = if (effectiveClient.isEmbedded) {
            baseContext.copy(
                thirdParty = Context.ThirdParty(
                    embedUrl = "https://www.youtube.com/watch?v=$videoId",
                ),
            )
        } else {
            baseContext
        }
        val playbackContext = if (effectiveClient.useSignatureTimestamp && signatureTimestamp != null) {
            PlayerBody.PlaybackContext(
                contentPlaybackContext = PlayerBody.PlaybackContext.ContentPlaybackContext(
                    signatureTimestamp = signatureTimestamp,
                ),
            )
        } else {
            null
        }
        val serviceIntegrityDimensions = if (effectiveClient.useWebPoTokens && poToken != null) {
            PlayerBody.ServiceIntegrityDimensions(poToken = poToken)
        } else {
            null
        }
        val requestBody = PlayerBody(
            context = context,
            videoId = videoId,
            playlistId = playlistId,
            playbackContext = playbackContext,
            serviceIntegrityDimensions = serviceIntegrityDimensions,
        )

        return withRetry(times = 1, delayMillis = 400L) {
            val httpResponse = httpClient.post {
                url("${baseUrl.trimEnd('/')}/player")
                applyYouTubeClient(client = effectiveClient, includeAuth = true)
                setBody(requestBody)
            }
            val raw = httpResponse.bodyAsText()
            if (httpResponse.status.value !in 200..299) {
                Log.e(TAG, "player($videoId) HTTP ${httpResponse.status.value} with ${effectiveClient.clientName}/${effectiveClient.clientVersion}: ${raw.take(500)}")
                throw IllegalStateException("player HTTP ${httpResponse.status.value}: ${raw.take(200)}")
            }
            jsonParser.decodeFromString(PlayerResponse.serializer(), raw)
        }
    }

    suspend fun browse(
        client: YouTubeClient = YouTubeClient.WEB_REMIX,
        browseId: String?,
        continuationToken: String? = null,
    ): YouTubeDataPage {
        val activeVisitorData = visitorData ?: generateVisitorData(client)
        val strategy = BrowseStrategy.from(browseId, continuationToken)
        val effectiveBrowseId = if (strategy == BrowseStrategy.CONTINUATION) null else browseId
        val body = BrowseBody(
            context = client.toContext(
                locale = locale,
                visitorData = activeVisitorData,
                dataSyncId = dataSyncId,
            ),
            browseId = effectiveBrowseId,
            continuation = continuationToken,
        )

        val (rawBody, response) = withRetry(times = 2, delayMillis = 500L) {
            val httpResponse = httpClient.post {
                url("${baseUrl.trimEnd('/')}/browse")
                applyYouTubeClient(client = client, includeAuth = true)
                setBody(body)
            }
            val raw = httpResponse.bodyAsText()
            if (httpResponse.status.value !in 200..299) {
                Log.e(TAG, "browse($browseId) HTTP ${httpResponse.status.value}: ${raw.take(500)}")
                throw IllegalStateException("browse HTTP ${httpResponse.status.value}: ${raw.take(200)}")
            }
            val decoded = jsonParser.decodeFromString(BrowseResponse.serializer(), raw)
            raw to decoded
        }

        response.responseContext?.visitorData?.takeIf { it.isNotBlank() }?.let {
            visitorData = it
        }

        val parsedPage = parseBrowseResponse(response, strategy)
        if (parsedPage.sections.isEmpty()) {
            Log.d(
                TAG,
                "browse($browseId) returned empty sections. Raw response (first 500 chars): ${rawBody.take(500)}",
            )
        }
        return parsedPage
    }

    suspend fun search(
        query: String,
        params: String? = null,
        continuationToken: String? = null,
        client: YouTubeClient = YouTubeClient.WEB_REMIX,
    ): SearchResult {
        val activeVisitorData = visitorData ?: generateVisitorData(client)
        val body = SearchBody(
            context = client.toContext(
                locale = locale,
                visitorData = activeVisitorData,
                dataSyncId = dataSyncId,
            ),
            query = query,
            params = params,
            continuation = continuationToken,
        )

        val response: SearchResponse = withRetry(times = 2, delayMillis = 500L) {
            val httpResponse = httpClient.post {
                url("${baseUrl.trimEnd('/')}/search")
                applyYouTubeClient(client = client, includeAuth = true)
                setBody(body)
            }
            val raw = httpResponse.bodyAsText()
            if (httpResponse.status.value !in 200..299) {
                Log.e(TAG, "search($query) HTTP ${httpResponse.status.value}: ${raw.take(500)}")
                throw IllegalStateException("search HTTP ${httpResponse.status.value}: ${raw.take(200)}")
            }
            jsonParser.decodeFromString(SearchResponse.serializer(), raw)
        }

        response.responseContext?.visitorData?.takeIf { it.isNotBlank() }?.let {
            visitorData = it
        }

        return parseSearchResponse(response)
    }

    private fun HttpRequestBuilder.applyYouTubeClient(
        client: YouTubeClient,
        includeAuth: Boolean,
    ) {
        contentType(ContentType.Application.Json)
        header("User-Agent", client.userAgent)
        header("X-Youtube-Client-Name", client.clientNameHeaderId)
        header("X-Youtube-Client-Version", client.clientVersion)
        header("Origin", "https://music.youtube.com")
        header("X-Origin", "https://music.youtube.com")
        header("Referer", "https://music.youtube.com/")
        if (!visitorData.isNullOrBlank()) {
            header("X-Goog-Visitor-Id", visitorData)
        }
        if (includeAuth && !authorization.isNullOrBlank()) {
            header("Authorization", authorization)
        }
    }
}

private fun parseSearchResponse(response: SearchResponse): SearchResult {
    val shelves = buildList {
        response.contents?.tabbedSearchResultsRenderer?.tabs
            ?.firstOrNull()?.tabRenderer?.content?.sectionListRenderer?.contents
            ?.forEach { it.musicShelfRenderer?.let(::add) }
        response.contents?.sectionListRenderer?.contents
            ?.forEach { it.musicShelfRenderer?.let(::add) }
        response.continuationContents?.sectionListRenderer?.contents
            ?.forEach { it.musicShelfRenderer?.let(::add) }
        response.continuationContents?.musicShelfRenderer?.let(::add)
    }

    val items = shelves.flatMap { shelf ->
        shelf.contents.mapNotNull { wrapper ->
            wrapper.toItem()?.let { item ->
                SearchResultItem(
                    videoId = item.videoId,
                    title = item.title,
                    artist = item.artist,
                    thumbnail = item.thumbnail,
                )
            }
        }
    }

    val nextToken = shelves.firstNotNullOfOrNull { shelf ->
        shelf.continuations.firstOrNull()?.nextContinuationData?.continuation
    } ?: response.contents?.tabbedSearchResultsRenderer?.tabs
        ?.firstOrNull()?.tabRenderer?.content?.sectionListRenderer
        ?.continuations?.firstOrNull()?.nextContinuationData?.continuation
        ?: response.contents?.sectionListRenderer?.continuations
            ?.firstOrNull()?.nextContinuationData?.continuation
        ?: response.continuationContents?.sectionListRenderer?.continuations
            ?.firstOrNull()?.nextContinuationData?.continuation

    return SearchResult(
        items = items,
        continuationToken = nextToken,
    )
}

private fun parseBrowseResponse(
    response: BrowseResponse,
    strategy: BrowseStrategy,
): YouTubeDataPage {
    val sections = mutableListOf<Section>()

    val rootSectionList = response.contents?.singleColumnBrowseResultsRenderer?.tabs
        ?.firstOrNull()?.tabRenderer?.content?.sectionListRenderer
        ?: response.contents?.sectionListRenderer
        ?: response.continuationContents?.sectionListRenderer

    rootSectionList?.contents?.forEach { content ->
        val section = content.toSection(strategy)
        if (section != null) {
            sections += section
        }
    }

    val appendedContents = response.onResponseReceivedActions
        .flatMap { it.appendContinuationItemsAction?.continuationItems.orEmpty() }
    appendedContents.forEach { content ->
        content.toSection(strategy)?.let { sections += it }
    }

    response.continuationContents?.musicPlaylistShelfRenderer?.let { playlistShelf ->
        val items = playlistShelf.contents.mapNotNull { it.toItem() }
        if (items.isNotEmpty()) {
            sections += Section(
                title = null,
                carousels = emptyList(),
                items = items,
            )
        }
    }

    val nextToken = rootSectionList?.continuations?.firstOrNull()?.nextContinuationData?.continuation
        ?: response.continuationContents?.musicPlaylistShelfRenderer?.continuations
            ?.firstOrNull()?.nextContinuationData?.continuation

    return YouTubeDataPage(
        sections = sections,
        continuationToken = nextToken,
    )
}

private fun SectionContent.toSection(strategy: BrowseStrategy): Section? {
    musicCarouselShelfRenderer?.let { carouselRenderer ->
        val title = carouselRenderer.header?.musicCarouselShelfBasicHeaderRenderer?.title?.joinedText()
        val items = carouselRenderer.contents.mapNotNull { it.toItem() }
        val carousel = Carousel(title = title, items = items)
        return Section(
            title = title,
            carousels = listOf(carousel),
            items = if (strategy == BrowseStrategy.ARTIST || strategy == BrowseStrategy.GENRE_GROUP) items else emptyList(),
        )
    }

    musicShelfRenderer?.let { shelfRenderer ->
        val title = shelfRenderer.title?.joinedText()
        val items = shelfRenderer.contents.mapNotNull { it.toItem() }
        return Section(
            title = title,
            carousels = emptyList(),
            items = items,
        )
    }

    musicPlaylistShelfRenderer?.let { playlistRenderer ->
        val items = playlistRenderer.contents.mapNotNull { it.toItem() }
        return Section(
            title = null,
            carousels = emptyList(),
            items = items,
        )
    }

    gridRenderer?.let { grid ->
        val items = grid.items.mapNotNull { it.toItem() }
        return Section(
            title = null,
            carousels = emptyList(),
            items = items,
        )
    }

    return null
}

private fun ShelfItemWrapper.toItem(): Item? {
    musicResponsiveListItemRenderer?.let { item ->
        val texts = item.flexColumns.mapNotNull {
            it.musicResponsiveListItemFlexColumnRenderer?.text?.joinedText()
        }
        val title = texts.firstOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val artist = texts.getOrNull(1)?.takeIf { it.isNotBlank() }
        val duration = item.fixedColumns.firstOrNull()
            ?.musicResponsiveListItemFixedColumnRenderer?.text?.joinedText()
            ?: texts.drop(2).firstOrNull { it.matches(Regex("""\d+:\d{2}(?::\d{2})?""")) }
        val thumbnail = item.thumbnail?.musicThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
        val videoId = item.playlistItemData?.videoId
        val artistBrowseEndpoint = item.flexColumns
            .getOrNull(1)
            ?.musicResponsiveListItemFlexColumnRenderer
            ?.text
            ?.runs
            ?.firstNotNullOfOrNull { run ->
                run.navigationEndpoint?.browseEndpoint?.takeIf { !it.browseId.isNullOrBlank() }
            }
        return Item(
            title = title,
            thumbnail = thumbnail,
            artist = artist,
            duration = duration,
            videoId = videoId,
            browseId = artistBrowseEndpoint?.browseId,
            canonicalBaseUrl = artistBrowseEndpoint?.canonicalBaseUrl,
            isTwoRowItem = false,
        )
    }

    musicTwoRowItemRenderer?.let { item ->
        val title = item.title?.joinedText()?.takeIf { it.isNotBlank() } ?: return null
        val subtitle = item.subtitle?.joinedText()
        val thumbnail = item.thumbnailRenderer?.musicThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
            ?: item.thumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
        val browseEndpoint = item.navigationEndpoint?.browseEndpoint
        val browseId = browseEndpoint?.browseId?.takeIf { it.isNotBlank() }
        val canonicalBaseUrl = browseEndpoint?.canonicalBaseUrl?.takeIf { it.isNotBlank() }
        val videoId = item.navigationEndpoint?.watchEndpoint?.videoId
        return Item(
            title = title,
            thumbnail = thumbnail,
            artist = subtitle,
            duration = null,
            videoId = videoId,
            browseId = browseId,
            canonicalBaseUrl = canonicalBaseUrl,
            isTwoRowItem = true,
        )
    }

    return null
}

private fun RunsText.joinedText(): String =
    runs.joinToString(separator = "") { it.text.orEmpty() }

fun interface JsCodeFetcher {
    fun fetchText(url: String): String
}

fun interface JsFunctionRunner {
    fun run(jsCode: String, functionName: String, vararg args: String): String?
}

class RhinoJsFunctionRunner : JsFunctionRunner {
    override fun run(jsCode: String, functionName: String, vararg args: String): String? {
        val cx = RhinoContext.enter()
        return try {
            cx.optimizationLevel = -1
            val scope: Scriptable = cx.initStandardObjects()
            cx.evaluateString(scope, jsCode, "extracted_fn.js", 1, null)

            val fnObj = scope.get(functionName, scope) as? RhinoFunction
                ?: error("Function '$functionName' not found")

            val jsArgs = args.map { RhinoContext.javaToJS(it, scope) }.toTypedArray()
            val result = fnObj.call(cx, scope, scope, jsArgs)
            RhinoContext.toString(result)
        } finally {
            RhinoContext.exit()
        }
    }
}

object StandaloneYouTubeJsPlayerManager {
    private val cachedThrottlingParameters = HashMap<String, String>()
    private val throttlingParamPattern: Pattern =
        Pattern.compile("""[?&]n=([^&]+)""")
    private val embeddedBaseJsUrlPattern: Pattern =
        Pattern.compile(""""jsUrl"\s*:\s*"([^"]+base\.js[^"]*)"""")

    @Volatile
    private var cachedJavaScriptPlayerCode: String? = null

    @Volatile
    private var cachedSignatureDeobfuscationFunction: String? = null

    @Volatile
    private var cachedSignatureTimestamp: Int? = null

    @Volatile
    private var cachedThrottlingDeobfuscationFunction: String? = null

    @Volatile
    private var cachedThrottlingDeobfuscationFunctionName: String? = null

    private var sigDeobFuncExtractionEx: Exception? = null
    private var sigTimestampExtractionEx: Exception? = null
    private var throttlingDeobfFuncExtractionEx: Exception? = null

    private var jsFetcher: JsCodeFetcher = JsCodeFetcher { url ->
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", YouTubeClient.DESKTOP_USER_AGENT)
            setRequestProperty("Referer", "https://music.youtube.com")
            setRequestProperty("Origin", "https://music.youtube.com")
            setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("Player JS HTTP $code for $url")
            }
            body
        } finally {
            conn.disconnect()
        }
    }
    private var jsRunner: JsFunctionRunner? = null

    fun configure(
        jsFetcher: JsCodeFetcher? = null,
        jsRunner: JsFunctionRunner? = null,
    ) {
        jsFetcher?.let { this.jsFetcher = it }
        jsRunner?.let { this.jsRunner = it }
    }

    fun configureWithRhino(
        jsFetcher: JsCodeFetcher? = null,
    ) {
        configure(
            jsFetcher = jsFetcher,
            jsRunner = RhinoJsFunctionRunner(),
        )
    }

    fun resetCache() {
        cachedJavaScriptPlayerCode = null
        cachedSignatureDeobfuscationFunction = null
        cachedSignatureTimestamp = null
        cachedThrottlingDeobfuscationFunction = null
        cachedThrottlingDeobfuscationFunctionName = null
        sigDeobFuncExtractionEx = null
        sigTimestampExtractionEx = null
        throttlingDeobfFuncExtractionEx = null
        cachedThrottlingParameters.clear()
    }

    private val musicPlayerPathPattern =
        Regex("""(/s/player/[A-Za-z0-9_-]+/[^"'\\s]*base\.js)""")

    private fun findBaseJsInHtml(html: String): String? {
        val jsUrlMatcher = embeddedBaseJsUrlPattern.matcher(html)
        if (jsUrlMatcher.find()) {
            val found = (jsUrlMatcher.group(1) ?: "").replace("\\/", "/")
            if (found.isNotBlank()) return found
        }
        val scriptSrcMatch = Regex("""<script[^>]+src=["']([^"']*base\.js[^"']*)["']""", RegexOption.IGNORE_CASE)
            .find(html)
            ?.groupValues
            ?.getOrNull(1)
        if (!scriptSrcMatch.isNullOrBlank()) return scriptSrcMatch

        return musicPlayerPathPattern.find(html)?.groupValues?.getOrNull(1)
    }

    fun extractBaseJsUrl(videoId: String, iframeResourceUrl: String? = null): String {
        val rawUrl = iframeResourceUrl?.takeIf { it.isNotBlank() } ?: run {
            val candidatePages = listOf(
                "https://music.youtube.com/watch?v=$videoId",
                "https://music.youtube.com/",
                "https://www.youtube.com/embed/$videoId",
            )
            var matched: String? = null
            var lastErr: Exception? = null
            for (pageUrl in candidatePages) {
                try {
                    val html = jsFetcher.fetchText(pageUrl)
                    val found = findBaseJsInHtml(html)
                    if (!found.isNullOrBlank()) {
                        matched = found
                        break
                    }
                } catch (e: Exception) {
                    lastErr = e
                    Log.w("InnerTubeEngine", "Failed to extract base.js from $pageUrl: ${e.message}")
                }
            }
            matched ?: throw IllegalStateException(
                "music.youtube.com watch page did not provide JavaScript base player URL",
                lastErr,
            )
        }

        val normalizedUrl = when {
            rawUrl.startsWith("//") -> "https:$rawUrl"
            rawUrl.startsWith("/") -> "https://music.youtube.com$rawUrl"
            else -> rawUrl
        }
        URL(normalizedUrl)
        return normalizedUrl
    }

    fun extractJavaScriptCodeIfNeeded(videoId: String, iframeResourceUrl: String? = null) {
        if (cachedJavaScriptPlayerCode != null) return
        val baseJsUrl = extractBaseJsUrl(videoId, iframeResourceUrl)
        cachedJavaScriptPlayerCode = jsFetcher.fetchText(baseJsUrl)
    }

    fun extractSignatureFunction(playerJs: String): String {
        val entryMatch = Regex(
            """\b([A-Za-z0-9_$]+)\s*=\s*function\(\s*([A-Za-z0-9_$]+)\s*\)\s*\{\s*\2\s*=\s*\2\.split\(["']["']\)\s*;([\s\S]*?)return\s+\2\.join\(["']["']\)\s*\}"""
        ).find(playerJs)
            ?: throw IllegalStateException("Could not parse signature deobfuscation function")

        val helperObjName = Regex("""([A-Za-z0-9_$]+)\.[A-Za-z0-9_$]+\(""")
            .find(entryMatch.groupValues[3])
            ?.groupValues
            ?.getOrNull(1)

        val helperObjCode = helperObjName?.let { name ->
            Regex("""var\s+${Regex.escape(name)}\s*=\s*\{[\s\S]*?\n\};""")
                .find(playerJs)
                ?.value
                .orEmpty()
        }.orEmpty()

        val rawFnBody = entryMatch.value.replaceFirst(
            Regex("""^function\s+[A-Za-z0-9_$]+"""),
            "function deobfuscate"
        )
        val normalizedFn = if (rawFnBody.trimStart().startsWith("function ")) {
            rawFnBody
        } else {
            "function deobfuscate(${entryMatch.groupValues[2]}) { ${entryMatch.groupValues[2]} = ${entryMatch.groupValues[2]}.split(\"\");${entryMatch.groupValues[3]}return ${entryMatch.groupValues[2]}.join(\"\"); }"
        }

        return buildString {
            if (helperObjCode.isNotBlank()) {
                appendLine(helperObjCode)
            }
            appendLine(normalizedFn)
        }
    }

    fun deobfuscateSignature(videoId: String, signature: String): String? {
        sigDeobFuncExtractionEx?.let { throw it }
        extractJavaScriptCodeIfNeeded(videoId)

        if (cachedSignatureDeobfuscationFunction == null) {
            try {
                val jsCode = cachedJavaScriptPlayerCode
                    ?: throw IllegalStateException("JavaScript player code is null")
                cachedSignatureDeobfuscationFunction = extractSignatureFunction(jsCode)
            } catch (e: Exception) {
                sigDeobFuncExtractionEx = e
                throw e
            }
        }

        return try {
            val runner = jsRunner
                ?: throw IllegalStateException("JsFunctionRunner is not configured")
            runner.run(cachedSignatureDeobfuscationFunction!!, "deobfuscate", signature).orEmpty()
        } catch (_: Exception) {
            null
        }
    }

    fun getSignatureTimestamp(videoId: String): Int? {
        cachedSignatureTimestamp?.let { return it }
        sigTimestampExtractionEx?.let { throw it }

        extractJavaScriptCodeIfNeeded(videoId)
        try {
            val jsCode = cachedJavaScriptPlayerCode
                ?: throw IllegalStateException("JavaScript player code is null")
            val match = Regex("""(?:signatureTimestamp|sts)\s*:\s*(\d+)""").find(jsCode)
                ?: throw IllegalStateException("Could not find signature timestamp")
            cachedSignatureTimestamp = match.groupValues[1].toInt()
        } catch (e: Exception) {
            sigTimestampExtractionEx = e
            throw e
        }
        return cachedSignatureTimestamp
    }

    fun getUrlWithThrottlingParameterDeobfuscated(videoId: String, streamUrl: String): String? {
        if (!streamUrl.contains("&n=") && !streamUrl.contains("?n=")) {
            return streamUrl
        }
        val matcher = throttlingParamPattern.matcher(streamUrl)
        val nParam = if (matcher.find()) matcher.group(1) else null
        if (nParam.isNullOrEmpty()) {
            return streamUrl
        }

        cachedThrottlingParameters[nParam]?.let { cachedDeobf ->
            return streamUrl.replace(nParam, cachedDeobf)
        }

        extractJavaScriptCodeIfNeeded(videoId)
        throttlingDeobfFuncExtractionEx?.let { throw it }

        if (cachedThrottlingDeobfuscationFunction == null) {
            try {
                val jsCode = cachedJavaScriptPlayerCode
                    ?: throw IllegalStateException("JavaScript player code is null")
                val fnName = Regex(
                    """(?:\.get\("n"\)\s*&&\s*([A-Za-z0-9_$]+)\(|[A-Za-z0-9_$]+\s*=\s*function\([A-Za-z0-9_$]+\)\s*\{[^}]*\.split\("""" +
                        "\"\")",
                )
                    .find(jsCode)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?: throw IllegalStateException("Could not find throttling function name")
                val fnDef = Regex("""(?:function\s+${Regex.escape(fnName)}|(?:var|let|const)\s+${Regex.escape(fnName)}\s*=\s*function)\s*\([^)]*\)\s*\{[\s\S]*?\n\}""")
                    .find(jsCode)
                    ?.value
                    ?: throw IllegalStateException("Could not extract throttling function body")

                cachedThrottlingDeobfuscationFunctionName = fnName
                cachedThrottlingDeobfuscationFunction = fnDef
            } catch (e: Exception) {
                throttlingDeobfFuncExtractionEx = e
                throw e
            }
        }

        return try {
            val runner = jsRunner
                ?: throw IllegalStateException("JsFunctionRunner is not configured")
            val fnCode = cachedThrottlingDeobfuscationFunction!!
            val fnName = cachedThrottlingDeobfuscationFunctionName!!
            val deobfN = runner.run(fnCode, fnName, nParam)
            if (deobfN.isNullOrEmpty()) {
                throw IllegalStateException("Extracted n-parameter is empty")
            }
            cachedThrottlingParameters[nParam] = deobfN
            streamUrl.replace(nParam, deobfN)
        } catch (_: Exception) {
            null
        }
    }
}

fun interface SignatureDeobfuscator {
    fun deobfuscate(playerJs: String, signature: String): String
}

fun interface ThrottlingParameterDeobfuscator {
    fun deobfuscateUrl(playerJs: String, streamUrl: String): String
}

object StandaloneSignatureCipher {
    @Volatile
    private var isInitialized = false

    private var proxy: Proxy? = null
    private var proxyAuth: String? = null
    private var signatureDeobfuscator: SignatureDeobfuscator = SignatureDeobfuscator { _, sig -> sig }
    private var throttlingDeobfuscator: ThrottlingParameterDeobfuscator =
        ThrottlingParameterDeobfuscator { _, url -> url }

    fun init(
        proxy: Proxy? = null,
        proxyAuth: String? = null,
        signatureDeobfuscator: SignatureDeobfuscator? = null,
        throttlingDeobfuscator: ThrottlingParameterDeobfuscator? = null,
    ) {
        if (isInitialized) return
        this.proxy = proxy
        this.proxyAuth = proxyAuth
        signatureDeobfuscator?.let { this.signatureDeobfuscator = it }
        throttlingDeobfuscator?.let { this.throttlingDeobfuscator = it }
        isInitialized = true
    }

    fun resolveFormatUrl(format: Format, videoId: String): String? {
        init()
        return try {
            val baseUrl = format.url ?: run {
                val cipher = format.signatureCipher ?: return null
                val params: Parameters = parseQueryString(cipher)
                val encryptedSignature = params["s"]
                    ?: throw IllegalStateException("Could not parse cipher signature")
                val signatureParam = params["sp"]
                    ?: throw IllegalStateException("Could not parse cipher signature parameter")
                val rawUrl = params["url"]
                    ?: throw IllegalStateException("Could not parse cipher url")

                val decipheredSignature =
                    StandaloneYouTubeJsPlayerManager.deobfuscateSignature(videoId, encryptedSignature)
                        ?: signatureDeobfuscator.deobfuscate(videoId, encryptedSignature)

                URLBuilder(rawUrl).apply {
                    parameters[signatureParam] = decipheredSignature
                }.buildString()
            }

            StandaloneYouTubeJsPlayerManager.getUrlWithThrottlingParameterDeobfuscated(videoId, baseUrl)
                ?: throttlingDeobfuscator.deobfuscateUrl(videoId, baseUrl)
        } catch (_: Exception) {
            null
        }
    }
}

val STREAM_CLIENT_FALLBACK_CHAIN: List<YouTubeClient> = listOf(
    YouTubeClient.ANDROID_VR,
    YouTubeClient.ANDROID_VR_STREAM,
    YouTubeClient.TVHTML5_SIMPLY_EMBEDDED,
)

suspend fun resolvePlayableAudioStreamUrlForClient(
    innerTube: InnerTube,
    videoId: String,
    client: YouTubeClient,
    playlistId: String? = null,
    poToken: String? = null,
    trackTitle: String = videoId,
): String {
    val endpointName = "player/resolvePlayableAudioStreamUrl[${client.clientName}/${client.clientVersion}]"
    var lastError: Exception? = null

    val signatureTimestamp: Int? = if (client.useSignatureTimestamp) {
        try {
            StandaloneYouTubeJsPlayerManager.configureWithRhino()
            StandaloneSignatureCipher.init()
            StandaloneYouTubeJsPlayerManager.getSignatureTimestamp(videoId)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            lastError = e
            Log.e("InnerTubeEngine", "[$endpointName] getSignatureTimestamp failed for '$trackTitle'", e)
            null
        }
    } else {
        null
    }

    val response = try {
        innerTube.player(
            client = client,
            videoId = videoId,
            playlistId = playlistId,
            signatureTimestamp = signatureTimestamp,
            poToken = poToken,
        )
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        throw IllegalStateException(
            "Player request failed for '$trackTitle' at [$endpointName]: ${e.message}",
            e,
        )
    }

    val adaptiveAudio = response.streamingData?.adaptiveFormats.orEmpty()
        .filter { it.mimeType?.startsWith("audio/", ignoreCase = true) == true }
        .sortedByDescending { it.bitrate }

    // 1. Direct url first (adaptiveFormats audio/* highest bitrate)
    val bestDirectAdaptive = adaptiveAudio
        .firstOrNull { !it.url.isNullOrBlank() && it.signatureCipher.isNullOrBlank() }

    if (!bestDirectAdaptive?.url.isNullOrBlank()) {
        Log.d(
            "InnerTubeEngine",
            "[$endpointName] resolved '$trackTitle' via DIRECT adaptiveFormat url (bitrate=${bestDirectAdaptive!!.bitrate}, mime=${bestDirectAdaptive.mimeType})",
        )
        return bestDirectAdaptive.url!!
    }

    val allAudio = (
        adaptiveAudio +
            response.streamingData?.formats.orEmpty()
                .filter { it.mimeType?.startsWith("audio/", ignoreCase = true) == true }
        ).sortedByDescending { it.bitrate }

    val bestDirectAny = allAudio
        .firstOrNull { !it.url.isNullOrBlank() && it.signatureCipher.isNullOrBlank() }

    if (!bestDirectAny?.url.isNullOrBlank()) {
        Log.d(
            "InnerTubeEngine",
            "[$endpointName] resolved '$trackTitle' via DIRECT format url (bitrate=${bestDirectAny!!.bitrate})",
        )
        return bestDirectAny.url!!
    }

    // 2. Fallback on same client: signatureCipher + Rhino s-param & n-param decipher
    val cipherFormats = allAudio
        .filter { !it.signatureCipher.isNullOrBlank() }
        .take(3)

    if (cipherFormats.isNotEmpty()) {
        StandaloneYouTubeJsPlayerManager.configureWithRhino()
        StandaloneSignatureCipher.init()

        for ((attemptIdx, format) in cipherFormats.withIndex()) {
            try {
                val cipher = format.signatureCipher
                    ?: throw IllegalStateException("Missing signatureCipher on itag=${format.itag}")
                val params: Parameters = parseQueryString(cipher)
                val rawUrl = params["url"]
                    ?: throw IllegalStateException("Missing url parameter in signatureCipher")
                val encryptedSignature = params["s"]
                    ?: throw IllegalStateException("Missing s parameter in signatureCipher")
                val signatureParam = params["sp"] ?: "sig"

                val decipheredSignature =
                    StandaloneYouTubeJsPlayerManager.deobfuscateSignature(videoId, encryptedSignature)
                        ?: throw IllegalStateException("Rhino failed to decipher signature s")

                val signedUrl = URLBuilder(rawUrl).apply {
                    parameters[signatureParam] = decipheredSignature
                }.buildString()

                val finalUrl =
                    StandaloneYouTubeJsPlayerManager.getUrlWithThrottlingParameterDeobfuscated(videoId, signedUrl)
                        ?: signedUrl

                if (finalUrl.isNotBlank()) {
                    Log.d(
                        "InnerTubeEngine",
                        "[$endpointName] resolved '$trackTitle' via Rhino signatureCipher on format #${attemptIdx + 1}",
                    )
                    return finalUrl
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                lastError = e
                Log.e(
                    "InnerTubeEngine",
                    "[$endpointName] Rhino decipher failed on format #${attemptIdx + 1} (itag=${format.itag}) for '$trackTitle'",
                    e,
                )
            }
        }
    }

    throw IllegalStateException(
        "No playable audio stream for '$trackTitle' at endpoint [$endpointName] after trying up to 3 formats",
        lastError,
    )
}

suspend fun resolvePlayableAudioStreamUrl(
    innerTube: InnerTube,
    videoId: String,
    client: YouTubeClient = YouTubeClient.ANDROID_VR,
    playlistId: String? = null,
    poToken: String? = null,
    trackTitle: String = videoId,
): String {
    val endpointName = "player/resolvePlayableAudioStreamUrl"
    val fallbackChain = (listOf(client) + STREAM_CLIENT_FALLBACK_CHAIN)
        .distinctBy { System.identityHashCode(it) }

    var lastError: Exception? = null
    for ((clientIdx, candidateClient) in fallbackChain.withIndex()) {
        try {
            return resolvePlayableAudioStreamUrlForClient(
                innerTube = innerTube,
                videoId = videoId,
                client = candidateClient,
                playlistId = playlistId,
                poToken = poToken,
                trackTitle = trackTitle,
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            lastError = e
            Log.e(
                "InnerTubeEngine",
                "[$endpointName] client #${clientIdx + 1} (${candidateClient.clientName}/${candidateClient.clientVersion}) failed for '$trackTitle'",
                e,
            )
        }
    }

    throw IllegalStateException(
        "Stream resolution failed for '$trackTitle' at endpoint [$endpointName] after ${fallbackChain.size} clients",
        lastError,
    )
}

fun main() = runBlocking {
    val innerTube = InnerTube.instance
    val generatedVisitorData = innerTube.generateVisitorData(YouTubeClient.WEB_REMIX)
    println("Generated visitorData: $generatedVisitorData")

    val browsePage = innerTube.browse(
        client = YouTubeClient.WEB_REMIX,
        browseId = "FEmusic_home",
    )
    println("Browse sections count: ${browsePage.sections.size}, continuationToken: ${browsePage.continuationToken}")

    val searchResult = innerTube.search(
        query = "Arijit Singh",
        client = YouTubeClient.WEB_REMIX,
    )
    println("Search results count: ${searchResult.items.size}")

    val streamUrl = resolvePlayableAudioStreamUrl(
        innerTube = innerTube,
        videoId = "dQw4w9WgXcQ",
        client = YouTubeClient.ANDROID_VR,
    )
    println("Stream URL: ${streamUrl ?: "null"}")
}
