package com.metrolist.innertube.data.remote

import com.metrolist.innertube.InnerTubeEngine
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * StarSound MusicBrainzRepository ported for artist metadata enrichment & genre tagging.
 */
data class MusicBrainzArtistInfo(
    val name: String,
    val country: String? = null,
    val primaryGenre: String? = null,
    val disambiguation: String? = null,
)

object MusicBrainzRepository {
    private val cache = ConcurrentHashMap<String, MusicBrainzArtistInfo>()

    suspend fun lookupArtist(artistName: String): MusicBrainzArtistInfo = withContext(Dispatchers.IO) {
        val key = artistName.trim().lowercase()
        cache[key]?.let { return@withContext it }
        val browseId = runCatching { InnerTubeEngine.resolveArtistBrowseId(artistName) }.getOrNull()
        val page = if (!browseId.isNullOrBlank()) {
            runCatching { InnerTubeEngine.artist(browseId) }.getOrNull()
        } else null
        val info = MusicBrainzArtistInfo(
            name = page?.artist?.title?.ifBlank { artistName } ?: artistName,
            disambiguation = page?.subscriberCountText ?: page?.description?.take(120),
        )
        cache[key] = info
        info
    }
}
