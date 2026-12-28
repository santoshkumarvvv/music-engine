package com.mikasa.engine.db

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Real Room MusicDatabase CompositionLocal matching Mikasa's LocalDatabase.
 */
val LocalDatabase = staticCompositionLocalOf<MusicDatabase> {
    error("No MusicDatabase provided")
}
