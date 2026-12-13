package com.metrolist.innertube.lyrics

object LyricsPlusProvider : LyricsProvider {
    override val name: String = "LyricsPlus"
    override suspend fun getLyrics(id: String, title: String, artist: String, duration: Int): Result<String> =
        LrcLibLyricsProvider.getLyrics(id, title, artist, duration)
}
