package com.metrolist.innertube.playback

import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.LyricsEntity
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.extensions.toMediaMetadata
import com.metrolist.innertube.extensions.toSong
import com.metrolist.innertube.models.MediaMetadata
import com.metrolist.innertube.playback.queues.Queue
import com.metrolist.innertube.playback.queues.YouTubeQueue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

object PlayerConnection {
    val playerState: StateFlow<PlayerUiState>
        get() = MusicPlayerController.playerState

    val mediaMetadata: StateFlow<MediaMetadata?>
        get() = MutableStateFlow(MusicPlayerController.playerState.value.currentTrack?.toMediaMetadata())

    val currentLyrics: Flow<LyricsEntity?> = flowOf(null)

    val currentSong: Flow<Song?>
        get() = MusicPlayerController.playerState.map { it.currentTrack?.toSong() }

    val player: PlayerFacade = PlayerFacade

    object PlayerFacade {
        val duration: Long get() = MusicPlayerController.playerState.value.durationMs
        val currentPosition: Long get() = MusicPlayerController.playerState.value.positionMs
        val isPlaying: Boolean get() = MusicPlayerController.playerState.value.isPlaying
    }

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
