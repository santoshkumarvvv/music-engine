package com.mikasa.engine.playback

import com.mikasa.engine.MusicPlayerController
import com.mikasa.engine.TrackItem
import com.mikasa.engine.playback.queues.Queue

/**
 * Mikasa PlaybackQueueManager delegating all Mikasa Queue implementations to untouched MusicPlayerController.
 */
object PlaybackQueueManager {
    fun play(queue: Queue) {
        PlayerConnection.playQueue(queue)
    }

    fun playShuffled(tracks: List<TrackItem>) {
        if (tracks.isEmpty()) return
        MusicPlayerController.playQueue(tracks.shuffled(), 0)
    }

    fun playNext(track: TrackItem) {
        MusicPlayerController.enqueuePlayNext(track)
    }
}
