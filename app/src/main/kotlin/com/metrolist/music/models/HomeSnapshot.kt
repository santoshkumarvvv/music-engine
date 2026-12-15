/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.models

import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.Artist
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.YTItem
import kotlinx.serialization.Serializable

@Serializable
data class HomeSnapshotItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val thumbnailUrl: String? = null,
    val type: String,
    val browseId: String? = null,
    val playlistId: String? = null,
)

@Serializable
data class SpeedDialSnapshot(
    val updatedAt: Long,
    val items: List<HomeSnapshotItem>,
)

@Serializable
data class MoodSnapshot(
    val updatedAt: Long,
    val chipTitle: String,
    val chipParams: String? = null,
    val items: List<HomeSnapshotItem>,
)

fun HomeSnapshotItem.toYTItem(): YTItem? = when (type) {
    "song" -> SongItem(
        id = id,
        title = title,
        artists = subtitle?.split(", ")?.map { Artist(name = it, id = null) } ?: emptyList(),
        thumbnail = thumbnailUrl ?: "",
        explicit = false,
    )
    "album" -> AlbumItem(
        browseId = browseId ?: id,
        playlistId = playlistId ?: "",
        title = title,
        artists = subtitle?.split(", ")?.map { Artist(name = it, id = null) },
        thumbnail = thumbnailUrl ?: "",
    )
    "artist" -> ArtistItem(
        id = id,
        title = title,
        thumbnail = thumbnailUrl,
        shuffleEndpoint = null,
        radioEndpoint = null,
    )
    "playlist" -> PlaylistItem(
        id = id,
        title = title,
        author = subtitle?.let { Artist(name = it, id = null) },
        songCountText = null,
        thumbnail = thumbnailUrl,
        playEndpoint = null,
        shuffleEndpoint = null,
        radioEndpoint = null,
    )
    else -> null
}

fun HomeSnapshotItem.toPlaylistItem(): PlaylistItem? {
    if (type != "playlist") return null
    return PlaylistItem(
        id = id,
        title = title,
        author = subtitle?.let { Artist(name = it, id = null) },
        songCountText = null,
        thumbnail = thumbnailUrl,
        playEndpoint = null,
        shuffleEndpoint = null,
        radioEndpoint = null,
    )
}
