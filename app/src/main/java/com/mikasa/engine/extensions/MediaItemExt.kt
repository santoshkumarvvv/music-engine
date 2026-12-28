package com.mikasa.engine.extensions

import android.net.Uri
import androidx.media3.common.MediaItem
import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.entities.Song
import com.mikasa.engine.db.entities.SongEntity
import com.mikasa.engine.models.MediaMetadata
import com.mikasa.engine.models.SongItem
import com.mikasa.engine.models.toMediaMetadata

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
