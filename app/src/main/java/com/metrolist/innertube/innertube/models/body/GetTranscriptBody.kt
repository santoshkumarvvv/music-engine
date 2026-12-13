package com.metrolist.innertube.innertube.models.body

import com.metrolist.innertube.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class GetTranscriptBody(
    val context: Context,
    val params: String,
)
