package com.metrolist.innertube.innertube

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistPageData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.SearchResult
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.innertube.models.BrowseEndpoint
import com.metrolist.innertube.innertube.models.WatchEndpoint
import com.metrolist.innertubex.pages.SearchFilter
import java.net.Proxy

/**
 * Bridge wiring Mikasa's untouched InnerTubeEngine.kt with the full byte-copied
 * StarSound InnerTube module (`YouTube`, `InnerTube`, cookie/account/retry/pool/proxy).
 */
object InnerTubeModelsBridge {
    val starSoundClient: YouTube = YouTube

    fun configureAccount(
        cookie: String?,
        visitorData: String? = null,
        dataSyncId: String? = null,
        proxy: Proxy? = null,
    ) {
        YouTube.cookie = cookie
        if (visitorData != null) YouTube.visitorData = visitorData
        if (dataSyncId != null) YouTube.dataSyncId = dataSyncId
        YouTube.proxy = proxy
    }

    suspend fun mikasaHome(params: String? = null): Result<HomePage> =
        runCatching { InnerTubeEngine.home(params) }

    suspend fun mikasaSearch(query: String, filter: SearchFilter? = null): Result<SearchResult> =
        runCatching { InnerTubeEngine.search(query, filter) }

    suspend fun mikasaArtist(browseId: String): Result<ArtistPageData?> =
        runCatching { InnerTubeEngine.artist(browseId) }

    suspend fun mikasaAlbumTracks(browseId: String): Result<List<TrackItem>> =
        runCatching { InnerTubeEngine.albumTracks(browseId) }

    suspend fun mikasaPlaylistTracks(playlistId: String): Result<List<TrackItem>> =
        runCatching { InnerTubeEngine.playlistTracks(playlistId) }

    suspend fun mikasaBrowseTracks(browseId: String): Result<List<TrackItem>> =
        runCatching { InnerTubeEngine.browseTracks(browseId) }
}

fun TrackItem.asWatchEndpoint(): WatchEndpoint = WatchEndpoint(videoId = videoId)
fun ArtistProfile.asBrowseEndpoint(): BrowseEndpoint? = browseId?.let { BrowseEndpoint(browseId = it) }
fun AlbumCardData.asBrowseEndpoint(): BrowseEndpoint = BrowseEndpoint(browseId = id)
