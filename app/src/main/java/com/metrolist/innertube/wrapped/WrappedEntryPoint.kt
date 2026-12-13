package com.metrolist.innertube.wrapped

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.db.MusicDatabase

val LocalWrappedManager = staticCompositionLocalOf<WrappedManager> {
    error("No WrappedManager provided")
}

fun provideWrappedManager(context: Context): WrappedManager =
    WrappedManager(MusicDatabase.getInstance(context))
