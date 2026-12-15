package com.metrolist.innertube.constants

import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

enum class MiniPlayerBackgroundStyle {
    DEFAULT,
    GRADIENT,
    PURE_BLACK,
    TRANSPARENT,
}

val MiniPlayerBackgroundStyleKey = stringPreferencesKey("mini_player_background_style")
val DarkModeKey = stringPreferencesKey("dark_mode")
val SwipeSensitivityKey = floatPreferencesKey("swipe_sensitivity")
val SwipeThumbnailKey = booleanPreferencesKey("swipe_thumbnail")
val MiniPlayerHeight = 64.dp
