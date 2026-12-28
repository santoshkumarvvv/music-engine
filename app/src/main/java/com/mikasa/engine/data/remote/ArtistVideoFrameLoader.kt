package com.mikasa.engine.data.remote

import com.mikasa.engine.upgradeThumbnailUrl

/**
 * Mikasa ArtistVideoFrameLoader ported to resolve crisp fallback poster frames for artist headers.
 */
object ArtistVideoFrameLoader {
    fun resolvePosterFrame(segment: ArtistVideoSegment?, fallbackThumbnail: String?): String? =
        upgradeThumbnailUrl(segment?.posterUrl ?: fallbackThumbnail)
}
