package com.metrolist.innertube.db

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Real Room MusicDatabase CompositionLocal matching StarSound's LocalDatabase.
 */
val LocalDatabase = staticCompositionLocalOf<MusicDatabase> {
    error("No MusicDatabase provided")
}
