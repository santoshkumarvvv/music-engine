package com.metrolist.innertube.lyrics

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * StarSound LyricsHelper — multi-provider lyrics resolver with LruCache.
 */
object LyricsHelper {
    private const val MAX_CACHE_SIZE = 32
    private val cache = LruCache<String, List<LyricsEntry>>(MAX_CACHE_SIZE)

    suspend fun getLyrics(
        context: Context,
        videoId: String,
        title: String,
        artist: String,
        durationSeconds: Int = -1,
    ): List<LyricsEntry> = withContext(Dispatchers.IO) {
        cache.get(videoId)?.let { return@withContext it }
        for (provider in LyricsProviderRegistry.defaultOrder) {
            if (!provider.isEnabled(context)) continue
            val text = provider.getLyrics(videoId, title, artist, durationSeconds).getOrNull()
            if (!text.isNullOrBlank()) {
                val parsed = LyricsUtils.parseLyrics(text)
                if (parsed.isNotEmpty()) {
                    cache.put(videoId, parsed)
                    Timber.d("LyricsHelper: resolved ${parsed.size} lines from ${provider.name}")
                    return@withContext parsed
                }
            }
        }
        emptyList()
    }

    fun clearCache() {
        cache.evictAll()
    }
}
