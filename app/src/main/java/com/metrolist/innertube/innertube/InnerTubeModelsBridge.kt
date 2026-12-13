package com.metrolist.innertube.innertube

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistPageData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.SearchResult
import com.metrolist.innertube.TrackItem
import com.metrolist.innertubex.pages.SearchFilter

/**
 * StarSound :innertube submodule bridge (`YouTube` facade + endpoint & page models)
 * mapping StarSound calls directly onto Mikasa's untouched InnerTubeEngine.kt.
 */
data class WatchEndpoint(
    val videoId: String,
    val playlistId: String? = null,
)

data class BrowseEndpoint(
    val browseId: String,
    val params: String? = null,
)

object YouTube {
    suspend fun home(params: String? = null): Result<HomePage> =
        runCatching { InnerTubeEngine.home(params) }

    suspend fun search(query: String, filter: SearchFilter? = null): Result<SearchResult> =
        runCatching { InnerTubeEngine.search(query, filter) }

    suspend fun artist(browseId: String): Result<ArtistPageData?> =
        runCatching { InnerTubeEngine.artist(browseId) }

    suspend fun albumTracks(browseId: String): Result<List<TrackItem>> =
        runCatching { InnerTubeEngine.albumTracks(browseId) }

    suspend fun playlistTracks(playlistId: String): Result<List<TrackItem>> =
        runCatching { InnerTubeEngine.playlistTracks(playlistId) }

    suspend fun browseTracks(browseId: String): Result<List<TrackItem>> =
        runCatching { InnerTubeEngine.browseTracks(browseId) }
}

fun TrackItem.asWatchEndpoint(): WatchEndpoint = WatchEndpoint(videoId = videoId)
fun ArtistProfile.asBrowseEndpoint(): BrowseEndpoint? = browseId?.let { BrowseEndpoint(it) }
fun AlbumCardData.asBrowseEndpoint(): BrowseEndpoint = BrowseEndpoint(browseId = id)
