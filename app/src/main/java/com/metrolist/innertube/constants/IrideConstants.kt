package com.metrolist.innertube.constants

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

val IrideSoftBorderWidth: Dp = 0.6.dp

val IrideAnimationsKey = booleanPreferencesKey("iride_animations_enabled")
val HideExplicitKey = booleanPreferencesKey("hide_explicit")
val HideVideoSongsKey = booleanPreferencesKey("hide_video_songs")
val HideYoutubeShortsKey = booleanPreferencesKey("hide_youtube_shorts")
val AccountNameKey = stringPreferencesKey("account_name")
val InnerTubeCookieKey = stringPreferencesKey("innertube_cookie")
val ContentCountryKey = stringPreferencesKey("content_country")
const val SYSTEM_DEFAULT = "SYSTEM_DEFAULT"

enum class GridItemSize {
    SMALL,
    BIG,
}

enum class PlayerBackgroundStyle {
    DEFAULT,
    GRADIENT,
    BLUR,
    BETTER_ANIMATED_GRADIENT,
}
