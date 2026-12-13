package com.metrolist.innertube.innertube.models.body

import com.metrolist.innertube.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class CreateCommentBody(
    val context: Context,
    val commentText: String,
    val createCommentParams: String,
)
