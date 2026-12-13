package com.metrolist.innertube.data.remote

/**
 * StarSound ArtistArtwork model ported from data/remote/ArtistArtwork.kt.
 */
data class ArtistArtwork(
    val artistId: String,
    val artistName: String,
    val portraitUrl: String?,
    val bannerUrl: String? = null,
    val dominantColorArgb: Int? = null,
    val source: String = "innertubex",
)
