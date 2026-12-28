package com.mikasa.kugou

import com.mikasa.lrclib.LrcLib

object KuGou {
    suspend fun getLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
    ): Result<String> = LrcLib.getLyrics(title, artist, duration, album)

    suspend fun getAllPossibleLyricsOptions(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        callback: (String) -> Unit,
    ) = LrcLib.getAllLyrics(title, artist, duration, album, callback)
}
