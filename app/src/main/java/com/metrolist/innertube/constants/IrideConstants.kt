package com.metrolist.innertube.constants

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * StarSound Iride visual & behavioral constants ported to Mikasa.
 */
val IrideSoftBorderWidth: Dp = 0.6.dp

const val IrideAnimationsKey = "iride_animations_enabled"
const val HideExplicitKey = "hide_explicit"
const val HideVideoSongsKey = "hide_video_songs"
const val HideYoutubeShortsKey = "hide_youtube_shorts"
const val AccountNameKey = "account_name"
const val InnerTubeCookieKey = "innertube_cookie"
const val ContentCountryKey = "content_country"
const val SYSTEM_DEFAULT = "SYSTEM_DEFAULT"

enum class GridItemSize {
    SMALL,
    BIG,
}

enum class PlayerBackgroundStyle {
    DEFAULT,
    GRADIENT,
    BLUR,
}
