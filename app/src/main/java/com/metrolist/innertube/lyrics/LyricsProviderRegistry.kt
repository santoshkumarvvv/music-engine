package com.metrolist.innertube.lyrics

object LyricsProviderRegistry {
    val defaultOrder: List<LyricsProvider> = listOf(
        LrcLibLyricsProvider,
        BetterLyricsProvider,
        LyricsPlusProvider,
        PaxsenixLyricsProvider,
        KuGouLyricsProvider,
        YouTubeLyricsProvider,
        YouTubeSubtitleLyricsProvider,
    )
}
