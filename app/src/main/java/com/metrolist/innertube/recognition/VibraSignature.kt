package com.metrolist.innertube.recognition

data class VibraSignature(
    val uri: String,
    val sampleMs: Long,
    val peakCount: Int,
)
