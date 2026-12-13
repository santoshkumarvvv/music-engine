package com.metrolist.innertube.lyrics

object YouTubeSubtitleLyricsProvider : LyricsProvider {
    override val name: String = "YouTube Subtitles"
    override suspend fun getLyrics(id: String, title: String, artist: String, duration: Int): Result<String> =
        Result.failure(IllegalStateException("Subtitle lyrics delegated to LrcLib"))
}
