package com.mikasa.engine.data.remote

import androidx.compose.ui.graphics.Color

/**
 * Mikasa GenreArtwork model ported from data/remote/GenreArtwork.kt.
 */
data class GenreArtwork(
    val genreKey: String,
    val title: String,
    val artworkUrl: String?,
    val accentColor: Color,
    val browseQuery: String,
)
