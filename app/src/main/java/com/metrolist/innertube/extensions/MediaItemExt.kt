package com.metrolist.innertube.extensions

import android.net.Uri
import androidx.media3.common.MediaItem
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.models.MediaMetadata
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.toMediaMetadata

val MediaItem.metadata: MediaMetadata?
    get() = localConfiguration?.tag as? MediaMetadata

fun MediaMetadata.toMediaItem(): MediaItem =
    MediaItem.Builder()
        .setMediaId(id)
        .setUri(Uri.parse("https://music.youtube.com/watch?v=$id"))
        .setTag(this)
        .setMediaMetadata(
            androidx.media3.common.MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artists.joinToString { it.name }.ifBlank { artist })
                .setAlbumTitle(album?.title ?: albumName)
                .build()
        )
        .build()

fun SongItem.toMediaItem(): MediaItem = toMediaMetadata().toMediaItem()

fun Song.toMediaItem(): MediaItem = toMediaMetadata().toMediaItem()

fun SongEntity.toMediaItem(): MediaItem = Song(this).toMediaItem()

fun MediaItem.toTrackItem(): TrackItem {
    val meta = metadata
    return TrackItem(
        videoId = meta?.id ?: mediaId,
        title = meta?.title ?: mediaMetadata.title?.toString().orEmpty().ifBlank { "Track" },
        artist = meta?.artists?.joinToString(" • ") { it.name }?.ifBlank { meta.artist }
            ?: mediaMetadata.artist?.toString().orEmpty().ifBlank { "YouTube Music" },
        thumbnail = meta?.thumbnailUrl,
        duration = meta?.durationText ?: "--:--",
        albumName = meta?.album?.title ?: meta?.albumName,
        artistBrowseId = meta?.artistBrowseId,
    )
}
