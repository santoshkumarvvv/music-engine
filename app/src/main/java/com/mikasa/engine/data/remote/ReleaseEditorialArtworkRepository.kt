package com.mikasa.engine.data.remote

import com.mikasa.engine.AlbumCardData
import com.mikasa.engine.upgradeThumbnailUrl
import java.util.concurrent.ConcurrentHashMap

/**
 * Mikasa ReleaseEditorialArtworkRepository ported for release/album cover upgrades & caching.
 */
object ReleaseEditorialArtworkRepository {
    private val cache = ConcurrentHashMap<String, String>()

    fun resolveArtwork(album: AlbumCardData): String? {
        cache[album.id]?.let { return it }
        val upgraded = upgradeThumbnailUrl(album.artworkUrl)
        if (!upgraded.isNullOrBlank()) cache[album.id] = upgraded
        return upgraded
    }
}
