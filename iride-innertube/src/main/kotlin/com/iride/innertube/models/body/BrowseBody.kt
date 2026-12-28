package com.iride.innertube.models.body

import com.iride.innertube.models.Context
import com.iride.innertube.models.Continuation
import kotlinx.serialization.Serializable

@Serializable
data class BrowseBody(
    val context: Context,
    val browseId: String?,
    val params: String?,
    val continuation: String?
)
