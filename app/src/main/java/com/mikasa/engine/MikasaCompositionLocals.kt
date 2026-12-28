package com.mikasa.engine

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.mikasa.engine.db.MusicDatabase
import com.mikasa.engine.listentogether.ListenTogetherManager
import com.mikasa.engine.playback.PlayerConnection

val LocalPlayerAwareWindowInsets = staticCompositionLocalOf { WindowInsets(0, 0, 0, 0) }
val LocalPlayerConnection: ProvidableCompositionLocal<PlayerConnection?> = com.mikasa.engine.playback.LocalPlayerConnection
val LocalDatabase: ProvidableCompositionLocal<MusicDatabase> = com.mikasa.engine.db.LocalDatabase
val LocalListenTogetherManager = staticCompositionLocalOf<ListenTogetherManager?> { ListenTogetherManager }
