package com.metrolist.innertube.playback

import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.LyricsEntity
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.extensions.toMediaMetadata
import com.metrolist.innertube.extensions.toSong
import com.metrolist.innertube.extensions.toTrackItem
import com.metrolist.innertube.models.MediaMetadata
import com.metrolist.innertube.playback.queues.Queue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * StarSound PlayerConnection bridge wired directly onto Mikasa's untouched MusicPlayerController
 * (dual ExoPlayer 3-second crossfade + SABR MediaPlaybackService).
 */
object PlayerConnection {
    private val queueScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val playerState: StateFlow<PlayerUiState>
        get() = MusicPlayerController.playerState

    val isPlaying: StateFlow<Boolean>
        get() = MutableStateFlow(MusicPlayerController.playerState.value.isPlaying)

    val playbackState: StateFlow<Int>
        get() = MutableStateFlow(
            if (MusicPlayerController.playerState.value.isBuffering) androidx.media3.common.Player.STATE_BUFFERING
            else androidx.media3.common.Player.STATE_READY
        )

    val canSkipNext: StateFlow<Boolean> = MutableStateFlow(true)
    val canSkipPrevious: StateFlow<Boolean> = MutableStateFlow(true)
    val error: StateFlow<androidx.media3.common.PlaybackException?> = MutableStateFlow(null)

    val service: ServiceFacade = ServiceFacade

    object ServiceFacade {
        val hasPendingQueueRestoreFlow: StateFlow<Boolean> = MutableStateFlow(false)
        val castConnectionHandler: CastConnectionHandler? = null
    }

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
        val previousMediaItemIndex: Int get() = (MusicPlayerController.playerState.value.queueIndex - 1).coerceAtLeast(-1)
        val nextMediaItemIndex: Int
            get() {
                val st = MusicPlayerController.playerState.value
                return if (st.queueIndex + 1 < st.queueSize) st.queueIndex + 1 else -1
            }
        var playWhenReady: Boolean
            get() = MusicPlayerController.playerState.value.isPlaying
            set(value) {
                if (value != MusicPlayerController.playerState.value.isPlaying) {
                    MusicPlayerController.togglePlayPause()
                }
            }
        fun seekToPreviousMediaItem() = MusicPlayerController.playPreviousInQueue()
        fun seekToNext() = MusicPlayerController.playNextInQueue(autoAdvance = false)
        fun seekTo(@Suppress("UNUSED_PARAMETER") mediaItemIndex: Int, positionMs: Long) =
            MusicPlayerController.seekTo(positionMs)
    }

    fun seekToNext() = MusicPlayerController.playNextInQueue(autoAdvance = false)

    fun playQueue(queue: Queue) {
        queueScope.launch {
            val status = runCatching { queue.getInitialStatus() }.getOrNull() ?: return@launch
            val tracks = status.items.map { it.toTrackItem() }
            if (tracks.isEmpty()) return@launch
            MusicPlayerController.playQueue(
                tracks = tracks,
                startIndex = status.mediaItemIndex.coerceIn(0, tracks.lastIndex),
                sectionIndex = 0,
            )
        }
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
