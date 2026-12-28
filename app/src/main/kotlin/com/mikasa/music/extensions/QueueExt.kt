/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.extensions

import com.mikasa.music.models.MediaMetadata
import com.mikasa.music.models.PersistQueue
import com.mikasa.music.models.QueueData
import com.mikasa.music.models.QueueType
import com.mikasa.music.playback.queues.ListQueue
import com.mikasa.music.playback.queues.LocalAlbumRadio
import com.mikasa.music.playback.queues.Queue
import com.mikasa.music.playback.queues.YouTubeAlbumRadio
import com.mikasa.music.playback.queues.YouTubeQueue

fun Queue.toPersistQueue(
    title: String?,
    items: List<MediaMetadata>,
    mediaItemIndex: Int,
    position: Long
): PersistQueue {
    val persisted = when (this) {
        is ListQueue -> PersistQueue(
            title = title,
            items = items,
            mediaItemIndex = mediaItemIndex,
            position = position,
            queueType = QueueType.LIST
        )
        is YouTubeQueue -> {
            val endpoint = "youtube_queue"
            PersistQueue(
                title = title,
                items = items,
                mediaItemIndex = mediaItemIndex,
                position = position,
                queueType = QueueType.YOUTUBE,
                queueData = QueueData.YouTubeData(endpoint = endpoint)
            )
        }
        is YouTubeAlbumRadio -> {
            PersistQueue(
                title = title,
                items = items,
                mediaItemIndex = mediaItemIndex,
                position = position,
                queueType = QueueType.YOUTUBE_ALBUM_RADIO,
                queueData = QueueData.YouTubeAlbumRadioData(
                    playlistId = "youtube_album_radio"
                )
            )
        }
        is LocalAlbumRadio -> {
            PersistQueue(
                title = title,
                items = items,
                mediaItemIndex = mediaItemIndex,
                position = position,
                queueType = QueueType.LOCAL_ALBUM_RADIO,
                queueData = QueueData.LocalAlbumRadioData(
                    albumId = "local_album_radio",
                    startIndex = 0
                )
            )
        }
        else -> PersistQueue(
            title = title,
            items = items,
            mediaItemIndex = mediaItemIndex,
            position = position,
            queueType = QueueType.LIST
        )
    }
    return sourceRoute?.let {
        persisted.copy(queueData = QueueData.SourceData(it, persisted.queueData))
    } ?: persisted
}

fun PersistQueue.toQueue(): Queue {
    return when (queueType) {
        is QueueType.LIST -> ListQueue(
            title = title,
            items = items.map { it.toMediaItem() },
            startIndex = mediaItemIndex,
            position = position,
            sourceRoute = (queueData as? QueueData.SourceData)?.sourceRoute,
        )
        is QueueType.YOUTUBE -> {
            ListQueue(
                title = title,
                items = items.map { it.toMediaItem() },
                startIndex = mediaItemIndex,
                position = position,
                sourceRoute = (queueData as? QueueData.SourceData)?.sourceRoute,
            )
        }
        is QueueType.YOUTUBE_ALBUM_RADIO -> {
            ListQueue(
                title = title,
                items = items.map { it.toMediaItem() },
                startIndex = mediaItemIndex,
                position = position,
                sourceRoute = (queueData as? QueueData.SourceData)?.sourceRoute,
            )
        }
        is QueueType.LOCAL_ALBUM_RADIO -> {
            ListQueue(
                title = title,
                items = items.map { it.toMediaItem() },
                startIndex = mediaItemIndex,
                position = position,
                sourceRoute = (queueData as? QueueData.SourceData)?.sourceRoute,
            )
        }
    }
}
