package com.metrolist.innertube.data.remote

import androidx.compose.ui.graphics.Color

/**
 * StarSound GenreArtwork model ported from data/remote/GenreArtwork.kt.
 */
data class GenreArtwork(
    val genreKey: String,
    val title: String,
    val artworkUrl: String?,
    val accentColor: Color,
    val browseQuery: String,
)
