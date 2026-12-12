package com.metrolist.innertube.playback

import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.playback.queues.Queue
import com.metrolist.innertube.playback.queues.YouTubeQueue
import kotlinx.coroutines.flow.StateFlow

/**
 * StarSound PlayerConnection bridge wired directly onto Mikasa's existing MusicPlayerController
 * (dual ExoPlayer 3-second crossfade + SABR MediaPlaybackService).
 */
object PlayerConnection {
    val playerState: StateFlow<PlayerUiState>
        get() = MusicPlayerController.playerState

    fun playQueue(queue: Queue) {
        if (queue.tracks.isEmpty()) return
        val secIdx = (queue as? YouTubeQueue)?.sectionIndex ?: 0
        MusicPlayerController.playQueue(
            tracks = queue.tracks,
            startIndex = queue.startIndex.coerceIn(0, queue.tracks.lastIndex),
            sectionIndex = secIdx,
        )
    }

    fun playTracks(tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int = 0) {
        if (tracks.isEmpty()) return
        MusicPlayerController.playQueue(tracks, startIndex, sectionIndex)
    }

    fun togglePlayPause() = MusicPlayerController.togglePlayPause()

    fun seekTo(positionMs: Long) = MusicPlayerController.seekTo(positionMs)

    fun skipNext() = MusicPlayerController.playNextInQueue(autoAdvance = false)

    fun skipPrevious() = MusicPlayerController.playPreviousInQueue()

    fun enqueuePlayNext(track: TrackItem) = MusicPlayerController.enqueuePlayNext(track)
}

val LocalPlayerConnection = staticCompositionLocalOf<PlayerConnection?> { PlayerConnection }
