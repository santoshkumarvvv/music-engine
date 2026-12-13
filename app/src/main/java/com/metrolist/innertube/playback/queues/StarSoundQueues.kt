package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.extensions.toMediaItem
import com.metrolist.innertube.models.MediaMetadata

/**
 * Non-conflicting bridge adapter mapping Mikasa TrackItem lists onto StarSound's real ListQueue.
 */
object StarSoundQueues {
    fun fromTracks(
        tracks: List<TrackItem>,
        title: String? = null,
        startIndex: Int = 0,
    ): ListQueue = ListQueue(
        title = title,
        items = tracks.map { track ->
            MediaMetadata(
                id = track.videoId,
                title = track.title,
                artists = listOf(
                    MediaMetadata.Artist(
                        id = track.artistBrowseId,
                        name = track.artist,
                    )
                ),
                duration = -1,
                thumbnailUrl = track.thumbnail,
                album = track.albumName?.let { MediaMetadata.Album(id = "", title = it) },
            ).toMediaItem()
        },
        startIndex = startIndex.coerceIn(0, (tracks.size - 1).coerceAtLeast(0)),
    )
}
