package com.mikasa.engine.playback

import android.content.Context
import androidx.media3.common.Player
import com.mikasa.engine.MusicPlayerController
import com.mikasa.engine.PlayerUiState
import com.mikasa.engine.RepeatMode
import com.mikasa.engine.TrackItem
import com.mikasa.engine.formatDurationMs
import com.mikasa.music.extensions.toMediaItem
import com.mikasa.music.models.MediaMetadata as PrimaryMediaMetadata
import com.mikasa.music.playback.PlayerConnection
import com.mikasa.music.playback.queues.ListQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Unifies Mikasa's primary Media3/MusicService PlayerConnection with com.mikasa.engine's
 * MusicPlayerController so notifications, mini-player, 7 home widgets, and all 14 engine
 * screens read and drive the exact same active playback engine and queue.
 */
object MikasaPlaybackBridge {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var connection: PlayerConnection? = null
    private var syncJob: Job? = null
    private var tickerJob: Job? = null

    val hasLiveConnection: Boolean
        get() = connection != null

    fun attach(context: Context, playerConnection: PlayerConnection) {
        MusicPlayerController.initialize(context.applicationContext)
        if (connection === playerConnection && syncJob?.isActive == true) return
        connection = playerConnection
        syncJob?.cancel()
        tickerJob?.cancel()

        syncJob = scope.launch {
            launch {
                playerConnection.mediaMetadata.collectLatest { pushState(playerConnection) }
            }
            launch {
                playerConnection.isPlaying.collectLatest { pushState(playerConnection) }
            }
            launch {
                playerConnection.playbackState.collectLatest { pushState(playerConnection) }
            }
            launch {
                playerConnection.currentMediaItemIndex.collectLatest { pushState(playerConnection) }
            }
            launch {
                playerConnection.queueWindows.collectLatest { pushState(playerConnection) }
            }
        }

        tickerJob = scope.launch {
            while (isActive) {
                if (connection === playerConnection) {
                    pushState(playerConnection)
                }
                delay(if (playerConnection.isPlaying.value) 500L else 1200L)
            }
        }
        pushState(playerConnection)
    }

    fun detach() {
        syncJob?.cancel()
        tickerJob?.cancel()
        syncJob = null
        tickerJob = null
        connection = null
    }

    fun currentConnection(): PlayerConnection? = connection

    private fun pushState(conn: PlayerConnection) {
        val meta = conn.mediaMetadata.value
        val player = runCatching { conn.player }.getOrNull()
        val positionMs = runCatching { player?.currentPosition?.coerceAtLeast(0L) ?: 0L }.getOrDefault(0L)
        val rawDurationMs = runCatching { player?.duration ?: -1L }.getOrDefault(-1L)
        val metaDurationMs = (meta?.duration ?: -1).let { if (it > 0) it * 1000L else 0L }
        val durationMs = if (rawDurationMs > 0L) rawDurationMs else metaDurationMs
        val playbackState = conn.playbackState.value
        val isBuffering = playbackState == Player.STATE_BUFFERING
        val queueWindows = conn.queueWindows.value
        val queueIndex = conn.currentMediaItemIndex.value

        MusicPlayerController.syncExternalPlayerState(
            PlayerUiState(
                currentTrack = meta?.toTrackItem(),
                isPlaying = conn.isPlaying.value,
                isBuffering = isBuffering,
                positionMs = positionMs,
                durationMs = durationMs,
                queueIndex = queueIndex,
                queueSize = queueWindows.size,
            ),
        )
    }

    fun playTracks(
        tracks: List<TrackItem>,
        startIndex: Int = 0,
        queueTitle: String? = null,
    ): Boolean {
        val conn = connection ?: return false
        if (tracks.isEmpty()) return false
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        val mediaItems = tracks.map { it.toPrimaryMediaMetadata().toMediaItem() }
        conn.playQueue(
            ListQueue(
                title = queueTitle ?: tracks[safeIndex].title,
                items = mediaItems,
                startIndex = safeIndex,
            ),
        )
        return true
    }

    fun enqueueNext(track: TrackItem): Boolean {
        val conn = connection ?: return false
        conn.playNext(track.toPrimaryMediaMetadata().toMediaItem())
        return true
    }

    fun togglePlayPause(): Boolean {
        val conn = connection ?: return false
        conn.togglePlayPause()
        return true
    }

    fun pause(): Boolean {
        val conn = connection ?: return false
        conn.pause()
        return true
    }

    fun seekToNext(): Boolean {
        val conn = connection ?: return false
        conn.seekToNext()
        return true
    }

    fun seekToPrevious(): Boolean {
        val conn = connection ?: return false
        conn.seekToPrevious()
        return true
    }

    fun seekTo(positionMs: Long): Boolean {
        val conn = connection ?: return false
        conn.seekTo(positionMs.coerceAtLeast(0L))
        return true
    }

    fun setRepeatMode(mode: RepeatMode): Boolean {
        val conn = connection ?: return false
        val mapped = when (mode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        }
        runCatching { conn.player.repeatMode = mapped }
        return true
    }

    fun setShuffleEnabled(enabled: Boolean): Boolean {
        val conn = connection ?: return false
        runCatching { conn.player.shuffleModeEnabled = enabled }
        return true
    }

    fun toggleFavoriteCurrent(): Boolean {
        val conn = connection ?: return false
        conn.toggleLike()
        return true
    }

    fun PrimaryMediaMetadata.toTrackItem(): TrackItem =
        TrackItem(
            videoId = id,
            title = title,
            artist = artists.joinToString(" • ") { it.name }.ifBlank { "YouTube Music" },
            thumbnail = thumbnailUrl,
            duration = duration.takeIf { it > 0 }?.let { formatDurationMs(it * 1000L) } ?: "--:--",
            albumName = album?.title,
            artistBrowseId = artists.firstOrNull()?.id,
        )

    fun TrackItem.toPrimaryMediaMetadata(): PrimaryMediaMetadata {
        val parts = duration.trim().split(":").mapNotNull { it.toIntOrNull() }
        val durationSec = when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> -1
        }
        val artistNames = artist
            .split("•", ",", "&")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("YouTube Music") }
        return PrimaryMediaMetadata(
            id = videoId,
            title = title,
            artists = artistNames.mapIndexed { idx, name ->
                PrimaryMediaMetadata.Artist(
                    id = if (idx == 0) artistBrowseId else null,
                    name = name,
                )
            },
            duration = durationSec,
            thumbnailUrl = thumbnail,
            album = albumName?.takeIf { it.isNotBlank() }?.let {
                PrimaryMediaMetadata.Album(id = "album_${it.hashCode()}", title = it)
            },
        )
    }
}
