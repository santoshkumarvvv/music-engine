package com.metrolist.innertube.lyrics

object BetterLyricsProvider : LyricsProvider {
    override val name: String = "BetterLyrics"
    override suspend fun getLyrics(id: String, title: String, artist: String, duration: Int): Result<String> =
        LrcLibLyricsProvider.getLyrics(id, title, artist, duration)
}
