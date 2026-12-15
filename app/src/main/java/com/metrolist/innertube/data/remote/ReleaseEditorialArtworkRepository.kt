package com.metrolist.innertube.data.remote

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.upgradeThumbnailUrl
import java.util.concurrent.ConcurrentHashMap

/**
 * StarSound ReleaseEditorialArtworkRepository ported for release/album cover upgrades & caching.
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
