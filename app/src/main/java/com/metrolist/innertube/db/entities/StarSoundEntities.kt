package com.metrolist.innertube.db.entities

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem

/**
 * StarSound database entity representations ported as lightweight Kotlin models backed by
 * Mikasa's SharedPreferences & MusicPlayerController state (no Room compiler plugin required).
 */
sealed class LocalItem {
    abstract val id: String
    abstract val title: String
    abstract val thumbnailUrl: String?
}

data class SongEntity(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val duration: String,
    val isVideo: Boolean = false,
    val isEpisode: Boolean = false,
)

data class Song(
    val song: SongEntity,
    val sourceTrack: TrackItem? = null,
) : LocalItem() {
    override val id: String get() = song.id
    override val title: String get() = song.title
    override val thumbnailUrl: String? get() = song.thumbnailUrl
}

data class AlbumEntity(
    val id: String,
    val title: String,
    val subtitle: String?,
    val thumbnailUrl: String?,
    val year: Int? = null,
)

data class Album(
    val album: AlbumEntity,
    val sourceCard: AlbumCardData? = null,
) : LocalItem() {
    override val id: String get() = album.id
    override val title: String get() = album.title
    override val thumbnailUrl: String? get() = album.thumbnailUrl
}

data class ArtistEntity(
    val id: String,
    val name: String,
    val thumbnailUrl: String?,
    val channelId: String? = null,
)

data class Artist(
    val artist: ArtistEntity,
    val sourceProfile: ArtistProfile? = null,
) : LocalItem() {
    override val id: String get() = artist.id
    override val title: String get() = artist.name
    override val thumbnailUrl: String? get() = artist.thumbnailUrl
}

data class PlaylistEntity(
    val id: String,
    val name: String,
    val browseId: String? = null,
    val thumbnailUrl: String? = null,
) {
    companion object {
        const val LIKED_PLAYLIST_ID = "LP_STARRED"
    }
}

data class Playlist(
    val playlist: PlaylistEntity,
    val songCount: Int = 0,
    val songThumbnails: List<String> = emptyList(),
) : LocalItem() {
    override val id: String get() = playlist.id
    override val title: String get() = playlist.name
    override val thumbnailUrl: String? get() = playlist.thumbnailUrl ?: songThumbnails.firstOrNull()
}
