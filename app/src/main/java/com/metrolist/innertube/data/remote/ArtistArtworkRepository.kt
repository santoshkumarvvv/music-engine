package com.metrolist.innertube.data.remote

import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.upgradeThumbnailUrl
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * StarSound ArtistArtworkRepository ported to resolve & cache high-res artist portraits
 * via Mikasa's untouched InnerTubeEngine.
 */
object ArtistArtworkRepository {
    private val memoryCache = ConcurrentHashMap<String, ArtistArtwork>()

    fun cached(artistId: String): ArtistArtwork? = memoryCache[artistId]

    suspend fun resolve(artistId: String, artistName: String, fallbackUrl: String? = null): ArtistArtwork =
        withContext(Dispatchers.IO) {
            memoryCache[artistId]?.let { return@withContext it }
            val resolvedId = artistId.takeIf { it.startsWith("UC") }
                ?: runCatching { InnerTubeEngine.resolveArtistBrowseId(artistName) }.getOrNull()
                ?: artistId
            val page = if (resolvedId.startsWith("UC")) {
                runCatching { InnerTubeEngine.artist(resolvedId) }.getOrNull()
            } else null
            val portrait = upgradeThumbnailUrl(page?.artist?.thumbnail ?: fallbackUrl)
            val artwork = ArtistArtwork(
                artistId = resolvedId,
                artistName = page?.artist?.title?.ifBlank { artistName } ?: artistName,
                portraitUrl = portrait,
                bannerUrl = portrait,
            )
            memoryCache[artistId] = artwork
            memoryCache[resolvedId] = artwork
            artwork
        }
}
