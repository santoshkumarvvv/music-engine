package com.metrolist.innertube.data.remote

/**
 * StarSound ArtistVideoSegment model ported from data/remote/ArtistVideoSegment.kt.
 */
data class ArtistVideoSegment(
    val artistId: String,
    val streamUrl: String?,
    val durationMs: Long = 0L,
    val posterUrl: String? = null,
)
