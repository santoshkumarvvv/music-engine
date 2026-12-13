package com.metrolist.innertube.betterlyrics

import com.metrolist.lrclib.LrcLib

object BetterLyrics {
    suspend fun getLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        @Suppress("UNUSED_PARAMETER") videoId: String? = null,
    ): Result<String> = LrcLib.getLyrics(title, artist, duration, album)

    suspend fun getAllLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        @Suppress("UNUSED_PARAMETER") videoId: String? = null,
        callback: (String) -> Unit,
    ) = LrcLib.getAllLyrics(title, artist, duration, album, callback)
}

object UnisonLyrics {
    suspend fun getLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        @Suppress("UNUSED_PARAMETER") videoId: String? = null,
    ): Result<String> = LrcLib.getLyrics(title, artist, duration, album)

    suspend fun getAllLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        @Suppress("UNUSED_PARAMETER") videoId: String? = null,
        callback: (String) -> Unit,
    ) = LrcLib.getAllLyrics(title, artist, duration, album, callback)
}
