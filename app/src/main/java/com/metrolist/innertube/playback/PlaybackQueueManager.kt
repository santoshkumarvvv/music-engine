package com.metrolist.innertube.playback

import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.playback.queues.Queue

/**
 * StarSound PlaybackQueueManager delegating all queue execution to untouched MusicPlayerController.
 */
object PlaybackQueueManager {
    fun play(queue: Queue) {
        if (queue.tracks.isEmpty()) return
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
