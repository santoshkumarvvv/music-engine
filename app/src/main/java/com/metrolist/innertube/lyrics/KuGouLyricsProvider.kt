package com.metrolist.innertube.lyrics

object KuGouLyricsProvider : LyricsProvider {
    override val name: String = "KuGou"
    override suspend fun getLyrics(id: String, title: String, artist: String, duration: Int): Result<String> =
        Result.failure(IllegalStateException("KuGou provider deferred to LrcLib"))
}
