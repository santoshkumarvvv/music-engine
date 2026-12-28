package com.mikasa.engine.extensions

import com.mikasa.engine.AlbumCardData
import com.mikasa.engine.ArtistProfile
import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.entities.Album
import com.mikasa.engine.db.entities.AlbumEntity
import com.mikasa.engine.db.entities.Artist
import com.mikasa.engine.db.entities.ArtistEntity
import com.mikasa.engine.db.entities.Song
import com.mikasa.engine.db.entities.SongEntity
import com.mikasa.engine.models.MediaMetadata

fun TrackItem.toMediaMetadata(): MediaMetadata = MediaMetadata(
    id = videoId,
    title = title,
    artist = artist,
    thumbnailUrl = thumbnail,
    durationText = duration,
    albumName = albumName,
    artistBrowseId = artistBrowseId,
)

fun TrackItem.toSong(): Song = Song(
    song = SongEntity(
        id = videoId,
        title = title,
        artist = artist,
        thumbnailUrl = thumbnail,
        duration = duration,
    ),
    sourceTrack = this,
)

fun ArtistProfile.toArtist(): Artist = Artist(
    artist = ArtistEntity(
        id = browseId ?: "artist_${name.lowercase()}",
        name = name,
        thumbnailUrl = avatarUrl,
        channelId = browseId,
    ),
    sourceProfile = this,
)

fun AlbumCardData.toAlbum(): Album = Album(
    album = AlbumEntity(
        id = id,
        title = title,
        subtitle = subtitle,
        thumbnailUrl = artworkUrl,
        year = year,
    ),
    sourceCard = this,
)

fun String.resize(width: Int, height: Int): String =
    replace(Regex("""=w\d+-h\d+"""), "=w$width-h$height")

inline fun <reified T : Enum<T>> String?.toEnum(defaultValue: T): T =
    if (this == null) defaultValue
    else runCatching { enumValueOf<T>(this) }.getOrDefault(defaultValue)
