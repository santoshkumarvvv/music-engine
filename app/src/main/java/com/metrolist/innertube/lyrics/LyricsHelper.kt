package com.metrolist.innertube.lyrics

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * StarSound LyricsHelper — resolves synced/plain lyrics across LyricsProviderRegistry with
 * in-memory caching.
 */
object LyricsHelper {
    private val cache = LinkedHashMap<String, List<LyricsEntry>>()

    suspend fun getLyrics(
        context: Context,
        videoId: String,
        title: String,
        artist: String,
        durationSeconds: Int = -1,
    ): List<LyricsEntry> = withContext(Dispatchers.IO) {
        synchronized(cache) { cache[videoId] }?.let { return@withContext it }
        for (provider in LyricsProviderRegistry.defaultOrder) {
            if (!provider.isEnabled(context)) continue
            val text = provider.getLyrics(videoId, title, artist, durationSeconds).getOrNull()
            if (!text.isNullOrBlank()) {
                val parsed = LyricsUtils.parseLyrics(text)
                if (parsed.isNotEmpty()) {
                    synchronized(cache) { cache[videoId] = parsed }
                    return@withContext parsed
                }
            }
        }
        emptyList()
    }
}
