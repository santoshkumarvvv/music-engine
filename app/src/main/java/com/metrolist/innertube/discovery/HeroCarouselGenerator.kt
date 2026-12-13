package com.metrolist.innertube.discovery

import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.models.HeroCarouselItem

/**
 * StarSound HeroCarouselGenerator ported to derive ArtistRadio hero spotlight items
 * from Mikasa's live InnerTubeEngine artists & tracks.
 */
object HeroCarouselGenerator {
    fun generate(
        artists: List<ArtistProfile>,
        tracks: List<TrackItem>,
        limit: Int = 8,
    ): List<HeroCarouselItem.ArtistRadio> {
        val profiles = if (artists.isNotEmpty()) {
            artists.take(limit)
        } else {
            tracks
                .distinctBy { it.artist.lowercase() }
                .take(limit.coerceAtMost(6))
                .map { track ->
                    ArtistProfile(
                        name = track.artist.substringBefore("•").trim().ifBlank { track.artist },
                        avatarUrl = track.thumbnail,
                        browseId = track.artistBrowseId,
                    )
                }
        }
        return profiles.mapIndexed { idx, profile ->
            HeroCarouselItem.ArtistRadio(
                artistId = profile.browseId ?: "artist_${idx}_${profile.name.lowercase()}",
                artistName = profile.name,
                coverUrl = profile.avatarUrl,
                sourceProfile = profile,
            )
        }
    }
}
