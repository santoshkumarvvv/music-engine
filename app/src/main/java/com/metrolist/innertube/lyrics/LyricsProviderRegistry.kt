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

    fun serializeProviderOrder(providers: List<LyricsProvider>): String =
        providers.joinToString(",") { it.name }

    fun deserializeProviderOrder(raw: String): List<LyricsProvider> {
        if (raw.isBlank()) return defaultOrder
        val byName = defaultOrder.associateBy { it.name }
        val ordered = raw.split(",").mapNotNull { byName[it.trim()] }
        val remaining = defaultOrder.filterNot { it in ordered }
        return ordered + remaining
    }
}
