package com.metrolist.innertube.innertube.pages

import com.metrolist.innertube.innertube.models.YTItem

data class LibraryContinuationPage(
    val items: List<YTItem>,
    val continuation: String?,
)
