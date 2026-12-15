package com.metrolist.innertube.extensions

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.Album
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.models.MediaMetadata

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
