package com.metrolist.paxsenix

import android.content.Context
import com.metrolist.lrclib.LrcLib

object Paxsenix {
    fun init(@Suppress("UNUSED_PARAMETER") context: Context) = Unit

    suspend fun getLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
    ): Result<String> = LrcLib.getLyrics(title, artist, duration, album)

    suspend fun getAllLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        callback: (String) -> Unit,
    ) = LrcLib.getAllLyrics(title, artist, duration, album, callback)
}
