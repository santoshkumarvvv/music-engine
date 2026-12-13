package com.metrolist.innertube.data.remote

import com.metrolist.innertube.upgradeThumbnailUrl

/**
 * StarSound ArtistVideoFrameLoader ported to resolve crisp fallback poster frames for artist headers.
 */
object ArtistVideoFrameLoader {
    fun resolvePosterFrame(segment: ArtistVideoSegment?, fallbackThumbnail: String?): String? =
        upgradeThumbnailUrl(segment?.posterUrl ?: fallbackThumbnail)
}
