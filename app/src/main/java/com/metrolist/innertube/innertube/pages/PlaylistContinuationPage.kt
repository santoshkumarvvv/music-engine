package com.metrolist.innertube.innertube.pages

import com.metrolist.innertube.innertube.models.SongItem

data class PlaylistContinuationPage(
    val songs: List<SongItem>,
    val continuation: String?,
)
