package com.mikasa.music.discovery

import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.YTItem

/** Extract distinct YouTube artists from library candidates for onboarding choices. */
fun List<YTItem>.artistSuggestions(): List<ArtistItem> {
    val artists = filterIsInstance<ArtistItem>()
    val credits = flatMap { item ->
        when (item) {
            is SongItem -> if (item.isEpisode) emptyList() else item.artists
            is AlbumItem -> item.artists.orEmpty()
            else -> emptyList()
        }
    }.mapNotNull { credit ->
        val id = credit.id ?: return@mapNotNull null
        ArtistItem(id, credit.name, thumbnail = null, shuffleEndpoint = null, radioEndpoint = null)
    }
    return (artists + credits).filter { it.id.startsWith("UC") && !it.isProfile }.distinctBy { it.id }
}