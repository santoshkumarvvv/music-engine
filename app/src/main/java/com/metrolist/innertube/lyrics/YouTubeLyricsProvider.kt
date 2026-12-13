package com.metrolist.innertube.lyrics

object YouTubeLyricsProvider : LyricsProvider {
    override val name: String = "YouTube Music"
    override suspend fun getLyrics(id: String, title: String, artist: String, duration: Int): Result<String> =
        Result.failure(IllegalStateException("YouTube Music lyrics delegated to LrcLib"))
}
