package com.metrolist.innertube.wrapped

import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.db.MusicDatabase

val LocalWrappedManager = staticCompositionLocalOf<WrappedManager?> { null }

fun provideWrappedManager(database: MusicDatabase): WrappedManager = WrappedManager(database)
