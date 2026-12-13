package com.metrolist.innertube

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.listentogether.ListenTogetherManager
import com.metrolist.innertube.playback.PlayerConnection

val LocalPlayerAwareWindowInsets = staticCompositionLocalOf { WindowInsets(0, 0, 0, 0) }
val LocalPlayerConnection: ProvidableCompositionLocal<PlayerConnection?> = com.metrolist.innertube.playback.LocalPlayerConnection
val LocalDatabase: ProvidableCompositionLocal<MusicDatabase> = com.metrolist.innertube.db.LocalDatabase
val LocalListenTogetherManager = staticCompositionLocalOf<ListenTogetherManager?> { ListenTogetherManager }
