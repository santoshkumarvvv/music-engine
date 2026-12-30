package com.mikasa.music.ui.utils

import com.mikasa.music.utils.resizeYouTubeArtworkUrl

fun String.resize(
    width: Int? = null,
    height: Int? = null,
): String = resizeYouTubeArtworkUrl(width, height)
