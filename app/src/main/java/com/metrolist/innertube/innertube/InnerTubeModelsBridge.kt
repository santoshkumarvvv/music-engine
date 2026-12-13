package com.metrolist.innertube.innertube

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem

/**
 * Minimal StarSound :innertube model bridge aliases mapped onto Mikasa's live InnerTubeX models
 * so StarSound screen/component imports resolve without conflicting with InnerTubeEngine.kt.
 */
data class WatchEndpoint(
    val videoId: String,
    val playlistId: String? = null,
)

data class BrowseEndpoint(
    val browseId: String,
    val params: String? = null,
)

fun TrackItem.asWatchEndpoint(): WatchEndpoint = WatchEndpoint(videoId = videoId)
fun ArtistProfile.asBrowseEndpoint(): BrowseEndpoint? = browseId?.let { BrowseEndpoint(it) }
fun AlbumCardData.asBrowseEndpoint(): BrowseEndpoint = BrowseEndpoint(browseId = id)
