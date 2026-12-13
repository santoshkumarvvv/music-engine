package com.metrolist.innertube.innertube.models.body

import com.metrolist.innertube.innertube.models.Context
import com.metrolist.innertube.innertube.models.Continuation
import kotlinx.serialization.Serializable

@Serializable
data class BrowseBody(
    val context: Context,
    val browseId: String?,
    val params: String?,
    val continuation: String?
)
