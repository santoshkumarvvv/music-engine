package com.metrolist.innertube.data.remote

/**
 * StarSound AppleMusicHlsVariant descriptor ported from data/remote/AppleMusicHlsVariant.kt.
 */
data class AppleMusicHlsVariant(
    val uri: String,
    val bandwidth: Int = 0,
    val width: Int = 0,
    val height: Int = 0,
    val codecs: String? = null,
)
