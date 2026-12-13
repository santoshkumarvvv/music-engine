package com.metrolist.innertube.lyrics

object PaxsenixLyricsProvider : LyricsProvider {
    override val name: String = "Paxsenix"
    override suspend fun getLyrics(id: String, title: String, artist: String, duration: Int): Result<String> =
        Result.failure(IllegalStateException("Paxsenix provider deferred to LrcLib"))
}
