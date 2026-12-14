package com.metrolist.innertube

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes as PlatformAudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.PlayerMessage
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.sqrt

data class PlayerUiState(
    val currentTrack: TrackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queueIndex: Int = -1,
    val queueSize: Int = 0,
)

private data class NextTrackTarget(
    val queueIndex: Int,
    val switchToSection: List<TrackItem>?,
    val nextHomeSectionIndex: Int?,
    val track: TrackItem,
)

private data class PreloadedTrackEntry(
    val track: TrackItem,
    val resolved: ResolvedStream,
    val queueIndex: Int,
    val switchToSection: List<TrackItem>?,
    val nextHomeSectionIndex: Int?,
)

/**
 * Application-wide playback controller with:
 * - Two ExoPlayer instances sharing one persistent audioSessionId
 * - Media3 PreloadConfiguration (5s target) + 5-second-early InnerTubeEngine.player stream URL preload
 * - Media3 PlayerMessage position listener triggering 300ms equal-power crossfade at (duration - 300ms)
 *   with 100ms fade-in stagger ("dismiss feel": outgoing melts at 0..300ms, incoming rises at 100..400ms)
 * - Automatic hard-switch bypass when the next track duration is under 8 seconds
 */
object MusicPlayerController {
    private const val TAG = "MusicPlayerController"
    private const val PREFS_NAME = "mikasa_music_prefs"
    private const val KEY_STARRED_TRACKS = "starred_tracks_json"
    private const val KEY_STARRED_ARTISTS = "starred_artists_set"

    private const val PRELOAD_LEAD_MS = 5_000L
    private const val PRELOAD_TARGET_DURATION_US = 5_000_000L
    private const val CROSSFADE_DURATION_MS = 300L
    private const val FADE_IN_STAGGER_MS = 100L
    private const val FADE_FRAME_MS = 16L
    private const val MIN_NEXT_TRACK_DURATION_FOR_CROSSFADE_MS = 8_000L
    private const val MAX_CONSECUTIVE_FAILURES = 3

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var sharedAudioSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    private var playerA: ExoPlayer? = null
    private var playerB: ExoPlayer? = null
    private var activePlayer: ExoPlayer? = null
    private var standbyPlayer: ExoPlayer? = null

    private val playbackQueue = mutableListOf<TrackItem>()
    private var currentQueueIndex: Int = -1
    private val homeSectionsQueue = mutableListOf<List<TrackItem>>()
    private var currentHomeSectionIndex: Int = 0

    private var isResolvingTransition: Boolean = false
    private var isCrossfading: Boolean = false
    private var crossfadeTriggeredForVideoId: String? = null
    private var consecutiveFailures: Int = 0

    private var streamResolveJob: Job? = null
    private var preloadNextJob: Job? = null
    private var crossfadeJob: Job? = null
    private var progressTickerJob: Job? = null

    private var preloadPositionMessage: PlayerMessage? = null
    private var crossfadePositionMessage: PlayerMessage? = null
    private var preloadedEntry: PreloadedTrackEntry? = null
    private var preloadingVideoId: String? = null

    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    private val _starredTracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val starredTracks: StateFlow<List<TrackItem>> = _starredTracks.asStateFlow()

    private val _starredArtists = MutableStateFlow<Set<String>>(emptySet())
    val starredArtists: StateFlow<Set<String>> = _starredArtists.asStateFlow()

    private val _cachedHomeTracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val cachedHomeTracks: StateFlow<List<TrackItem>> = _cachedHomeTracks.asStateFlow()

    private val _cachedArtists = MutableStateFlow<List<ArtistProfile>>(emptyList())
    val cachedArtists: StateFlow<List<ArtistProfile>> = _cachedArtists.asStateFlow()

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> pausePlayback()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pausePlayback()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                if (!isCrossfading) activePlayer?.volume = 0.25f
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                if (!isCrossfading) activePlayer?.volume = 1f
            }
        }
    }

    fun getActivePlayer(): Player? = activePlayer

    @OptIn(UnstableApi::class)
    fun initialize(context: Context) {
        if (playerA != null && playerB != null) return
        val appCtx = context.applicationContext
        appContext = appCtx
        prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        audioManager = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        InnerTubeEngine.attachContext(appCtx)
        loadPersistedFavorites()

        val sessionId = ensureSharedAudioSessionId()
        val dataSourceFactory = MikasaDataSourceFactory()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // Strictly two ExoPlayer instances sharing one persistent audio session ID and Media3 5s preload config
        playerA = buildExoPlayer(appCtx, dataSourceFactory, audioAttributes, sessionId)
        playerB = buildExoPlayer(appCtx, dataSourceFactory, audioAttributes, sessionId)
        activePlayer = playerA
        standbyPlayer = playerB
        startProgressTicker()
    }

    private fun ensureSharedAudioSessionId(): Int {
        if (sharedAudioSessionId == C.AUDIO_SESSION_ID_UNSET || sharedAudioSessionId <= 0) {
            val generated = runCatching {
                audioManager?.generateAudioSessionId() ?: AudioManager.ERROR
            }.getOrDefault(AudioManager.ERROR)
            if (generated != AudioManager.ERROR && generated > 0) {
                sharedAudioSessionId = generated
            }
        }
        return sharedAudioSessionId
    }

    @OptIn(UnstableApi::class)
    private fun buildExoPlayer(
        appCtx: Context,
        dataSourceFactory: MikasaDataSourceFactory,
        audioAttributes: AudioAttributes,
        sessionId: Int,
    ): ExoPlayer {
        return ExoPlayer.Builder(appCtx)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                setWakeMode(C.WAKE_MODE_NETWORK)
                if (sessionId != C.AUDIO_SESSION_ID_UNSET && sessionId > 0) {
                    setAudioSessionId(sessionId)
                }
                setPreloadConfiguration(ExoPlayer.PreloadConfiguration(PRELOAD_TARGET_DURATION_US))
                volume = 1f
                addListener(createPlayerListener(this))
            }
    }

    private fun createPlayerListener(owner: ExoPlayer): Player.Listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (owner !== activePlayer) return
            _playerState.value = _playerState.value.copy(isPlaying = isPlaying)
            appContext?.let { MusicPlaybackService.syncPlayback(it) }
            if (isPlaying && !isCrossfading) {
                scheduleTrackTransitionMessages()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (owner !== activePlayer) return
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && !isResolvingTransition && !isCrossfading) {
                Log.d(TAG, "onMediaItemTransition(AUTO): auto-advancing to next track")
                playNextInQueue(autoAdvance = true)
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (owner !== activePlayer) return
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    _playerState.value = _playerState.value.copy(isBuffering = true)
                }
                Player.STATE_READY -> {
                    consecutiveFailures = 0
                    _playerState.value = _playerState.value.copy(
                        isBuffering = false,
                        durationMs = owner.duration.coerceAtLeast(0L),
                    )
                    appContext?.let { MusicPlaybackService.syncPlayback(it) }
                    if (!isCrossfading) {
                        scheduleTrackTransitionMessages()
                    }
                }
                Player.STATE_ENDED -> {
                    if (!isCrossfading && !isResolvingTransition) {
                        _playerState.value = _playerState.value.copy(
                            isPlaying = false,
                            isBuffering = false,
                        )
                        playNextInQueue(autoAdvance = true)
                    }
                }
                Player.STATE_IDLE -> {
                    _playerState.value = _playerState.value.copy(isBuffering = false)
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            if (owner !== activePlayer) return
            val trackTitle = _playerState.value.currentTrack?.title ?: "Track"
            val errorMsg = "ExoPlayer Error ($trackTitle): ${error.errorCodeName} — ${error.cause?.message ?: error.message}"
            Log.e("ERROR", errorMsg, error)
            _playerState.value = _playerState.value.copy(isBuffering = false, isPlaying = false)
            appContext?.let { ctx ->
                Toast.makeText(ctx, errorMsg, Toast.LENGTH_LONG).show()
            }
            consecutiveFailures++
            if (consecutiveFailures < MAX_CONSECUTIVE_FAILURES) {
                playNextInQueue(autoAdvance = true)
            } else {
                Log.e("ERROR", "Stopped auto-skip after $MAX_CONSECUTIVE_FAILURES consecutive ExoPlayer errors")
            }
        }
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            while (isActive) {
                val player = activePlayer
                val currentTrack = _playerState.value.currentTrack
                if (player != null && currentTrack != null) {
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val dur = player.duration.coerceAtLeast(0L)
                    _playerState.value = _playerState.value.copy(
                        positionMs = pos,
                        durationMs = dur,
                        isPlaying = player.isPlaying,
                    )
                }
                delay(250L)
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun scheduleTrackTransitionMessages() {
        cancelPositionMessages()
        val player = activePlayer ?: return
        val currentTrack = _playerState.value.currentTrack ?: return
        if (isCrossfading || isResolvingTransition) return

        val durationMs = player.duration
        if (durationMs == C.TIME_UNSET || durationMs <= CROSSFADE_DURATION_MS) return
        val currentWindowIndex = player.currentMediaItemIndex
        if (currentWindowIndex == C.INDEX_UNSET) return

        val nextTarget = peekNextTrackTarget() ?: return
        // Skip crossfade and allow clean hard-switch if the next track is under 8 seconds
        val nextMetadataDurationMs = parseDurationMs(nextTarget.track.duration)
        if (nextMetadataDurationMs != null && nextMetadataDurationMs < MIN_NEXT_TRACK_DURATION_FOR_CROSSFADE_MS) {
            clearPreloadedNext()
            return
        }

        val currentVideoId = currentTrack.videoId
        val currentPosMs = player.currentPosition.coerceAtLeast(0L)
        val preloadPosMs = (durationMs - PRELOAD_LEAD_MS).coerceAtLeast(0L)
        val fadeTriggerPosMs = (durationMs - CROSSFADE_DURATION_MS).coerceAtLeast(0L)

        // 1) Preload the next track's stream URL & prepare standby ExoPlayer 5 seconds before current track ends
        if (currentPosMs >= preloadPosMs) {
            preloadNextTrack(nextTarget)
        } else {
            preloadPositionMessage = player.createMessage { _, _ ->
                if (
                    activePlayer === player &&
                    !isCrossfading &&
                    _playerState.value.currentTrack?.videoId == currentVideoId
                ) {
                    peekNextTrackTarget()?.let { freshTarget ->
                        preloadNextTrack(freshTarget)
                    }
                }
            }
                .setLooper(player.applicationLooper)
                .setPosition(currentWindowIndex, preloadPosMs)
                .setDeleteAfterDelivery(true)
                .send()
        }

        // 2) Trigger 300ms equal-power staggered crossfade at (duration - 300ms) via position listener
        if (currentPosMs >= fadeTriggerPosMs) {
            if (player.isPlaying && crossfadeTriggeredForVideoId != currentVideoId) {
                crossfadeTriggeredForVideoId = currentVideoId
                startCrossfadeToNext(nextTarget, staggered = true)
            }
        } else {
            crossfadePositionMessage = player.createMessage { _, _ ->
                if (
                    activePlayer === player &&
                    player.isPlaying &&
                    !isCrossfading &&
                    !isResolvingTransition &&
                    _playerState.value.currentTrack?.videoId == currentVideoId &&
                    crossfadeTriggeredForVideoId != currentVideoId
                ) {
                    val freshTarget = peekNextTrackTarget()
                    if (freshTarget != null) {
                        crossfadeTriggeredForVideoId = currentVideoId
                        startCrossfadeToNext(freshTarget, staggered = true)
                    }
                }
            }
                .setLooper(player.applicationLooper)
                .setPosition(currentWindowIndex, fadeTriggerPosMs)
                .setDeleteAfterDelivery(true)
                .send()
        }
    }

    private fun cancelPositionMessages() {
        preloadPositionMessage?.let { try { it.cancel() } catch (_: Exception) {} }
        preloadPositionMessage = null
        crossfadePositionMessage?.let { try { it.cancel() } catch (_: Exception) {} }
        crossfadePositionMessage = null
    }

    private fun clearPreloadedNext() {
        preloadNextJob?.cancel()
        preloadNextJob = null
        preloadedEntry = null
        preloadingVideoId = null
        if (!isCrossfading) {
            standbyPlayer?.stop()
            standbyPlayer?.clearMediaItems()
            standbyPlayer?.volume = 1f
        }
    }

    @OptIn(UnstableApi::class)
    private fun preloadNextTrack(target: NextTrackTarget) {
        val nextTrack = target.track
        val nextDurMs = parseDurationMs(nextTrack.duration)
        if (nextDurMs != null && nextDurMs < MIN_NEXT_TRACK_DURATION_FOR_CROSSFADE_MS) {
            clearPreloadedNext()
            return
        }
        if (preloadedEntry?.track?.videoId == nextTrack.videoId || preloadingVideoId == nextTrack.videoId) {
            return
        }
        preloadNextJob?.cancel()
        preloadingVideoId = nextTrack.videoId
        preloadNextJob = scope.launch {
            try {
                val resolved = withContext(Dispatchers.IO) {
                    InnerTubeEngine.player(
                        videoId = nextTrack.videoId,
                        trackTitle = nextTrack.title,
                    )
                }
                StreamSessionRegistry.register(nextTrack.videoId, resolved)
                val standby = standbyPlayer ?: return@launch
                if (isCrossfading) return@launch
                val sessionId = ensureSharedAudioSessionId()
                if (sessionId != C.AUDIO_SESSION_ID_UNSET && sessionId > 0) {
                    standby.setAudioSessionId(sessionId)
                }
                standby.setPreloadConfiguration(ExoPlayer.PreloadConfiguration(PRELOAD_TARGET_DURATION_US))
                standby.stop()
                standby.clearMediaItems()
                standby.volume = 0f
                standby.playWhenReady = false
                standby.setMediaItem(buildMediaItem(nextTrack, resolved))
                standby.prepare()
                preloadedEntry = PreloadedTrackEntry(
                    track = nextTrack,
                    resolved = resolved,
                    queueIndex = target.queueIndex,
                    switchToSection = target.switchToSection,
                    nextHomeSectionIndex = target.nextHomeSectionIndex,
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.w(TAG, "5s preload failed for ${nextTrack.title}: ${e.message}")
            } finally {
                if (preloadingVideoId == nextTrack.videoId) {
                    preloadingVideoId = null
                }
            }
        }
    }

    fun updateHomeCache(
        tracks: List<TrackItem>,
        artists: List<ArtistProfile>,
        sections: List<List<TrackItem>> = emptyList(),
    ) {
        if (tracks.isNotEmpty()) {
            _cachedHomeTracks.value = tracks
        }
        if (artists.isNotEmpty()) {
            _cachedArtists.value = artists
        }
        val nonEmptySections = sections.filter { it.isNotEmpty() }
        if (nonEmptySections.isNotEmpty()) {
            homeSectionsQueue.clear()
            homeSectionsQueue.addAll(nonEmptySections)
            currentHomeSectionIndex = 0
        } else if (tracks.isNotEmpty() && homeSectionsQueue.isEmpty()) {
            homeSectionsQueue.add(tracks)
            currentHomeSectionIndex = 0
        }
    }

    fun playQueue(tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int = -1) {
        if (tracks.isEmpty() || startIndex !in tracks.indices) return
        if (sectionIndex >= 0) {
            currentHomeSectionIndex = sectionIndex
        }
        consecutiveFailures = 0
        playbackQueue.clear()
        playbackQueue.addAll(tracks)
        playTrackAtIndex(startIndex, crossfadeIfPlaying = false)
    }

    fun enqueuePlayNext(track: TrackItem) {
        if (playbackQueue.isEmpty()) {
            playQueue(listOf(track), 0)
            return
        }
        val insertIndex = (currentQueueIndex + 1).coerceIn(0, playbackQueue.size)
        playbackQueue.add(insertIndex, track)
        _playerState.value = _playerState.value.copy(queueSize = playbackQueue.size)
        clearPreloadedNext()
        scheduleTrackTransitionMessages()
    }

    private fun playTrackAtIndex(index: Int, crossfadeIfPlaying: Boolean = false) {
        if (index !in playbackQueue.indices) return
        val outgoing = activePlayer
        val nextTrack = playbackQueue[index]
        val nextDurMs = parseDurationMs(nextTrack.duration)
        val allowCrossfade = nextDurMs == null || nextDurMs >= MIN_NEXT_TRACK_DURATION_FOR_CROSSFADE_MS
        val shouldCrossfade =
            crossfadeIfPlaying && allowCrossfade && outgoing != null && outgoing.isPlaying && standbyPlayer != null
        if (shouldCrossfade) {
            startCrossfadeToNext(
                target = NextTrackTarget(
                    queueIndex = index,
                    switchToSection = null,
                    nextHomeSectionIndex = null,
                    track = nextTrack,
                ),
                staggered = false,
            )
            return
        }

        cancelCrossfade()
        clearPreloadedNext()
        currentQueueIndex = index
        crossfadeTriggeredForVideoId = null
        isResolvingTransition = true

        activePlayer?.stop()
        activePlayer?.volume = 1f
        standbyPlayer?.stop()
        standbyPlayer?.volume = 1f

        _playerState.value = PlayerUiState(
            currentTrack = nextTrack,
            isPlaying = false,
            isBuffering = true,
            positionMs = 0L,
            durationMs = 0L,
            queueIndex = index,
            queueSize = playbackQueue.size,
        )
        appContext?.let { MusicPlaybackService.syncPlayback(it) }

        streamResolveJob?.cancel()
        streamResolveJob = scope.launch {
            try {
                val resolved = withContext(Dispatchers.IO) {
                    InnerTubeEngine.player(
                        videoId = nextTrack.videoId,
                        trackTitle = nextTrack.title,
                    )
                }
                StreamSessionRegistry.register(nextTrack.videoId, resolved)
                val player = activePlayer ?: return@launch
                requestAudioFocus()
                player.volume = 1f
                player.setMediaItem(buildMediaItem(nextTrack, resolved))
                player.prepare()
                player.play()
                MusicPlaybackService.updateActivePlayer(player)
                appContext?.let { MusicPlaybackService.syncPlayback(it) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val msg = "${nextTrack.title} — Stream resolve failed: ${e.message}"
                Log.e("ERROR", msg, e)
                _playerState.value = _playerState.value.copy(isBuffering = false, isPlaying = false)
                appContext?.let { ctx ->
                    Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
                }
                consecutiveFailures++
                if (consecutiveFailures < MAX_CONSECUTIVE_FAILURES && index + 1 < playbackQueue.size) {
                    playTrackAtIndex(index + 1, crossfadeIfPlaying = false)
                }
            } finally {
                isResolvingTransition = false
            }
        }
    }

    /**
     * 300ms equal-power staggered dual-ExoPlayer crossfade on a single shared audioSessionId:
     * - Next track URL & buffer are preloaded 5s ahead via Media3 PreloadConfiguration + position listener.
     * - If next track duration < 8 seconds, skips crossfade and hard-switches cleanly.
     * - Fade-out (A): t_A in [0, 1] over 300ms (0..300ms), power P_A = 1 - t_A², gain = sqrt(1 - t_A²).
     * - Fade-in (B): starts 100ms after fade-out begins for dismiss feel, t_B in [0, 1] over 300ms (100..400ms),
     *   power P_B = t_B², gain = sqrt(t_B²) = t_B.
     */
    @OptIn(UnstableApi::class)
    private fun startCrossfadeToNext(target: NextTrackTarget, staggered: Boolean) {
        val outgoing = activePlayer ?: return
        val incoming = standbyPlayer ?: return
        cancelPositionMessages()
        crossfadeJob?.cancel()
        isCrossfading = true

        crossfadeJob = scope.launch {
            try {
                // Ensure any in-flight 5s preload finishes before falling back to resolve
                if (preloadingVideoId == target.track.videoId) {
                    preloadNextJob?.join()
                }

                val preloaded = preloadedEntry?.takeIf { it.track.videoId == target.track.videoId }
                val nextTrack = target.track

                // Check metadata duration guard (< 8s -> hard switch)
                val metaDurMs = parseDurationMs(nextTrack.duration)
                if (metaDurMs != null && metaDurMs < MIN_NEXT_TRACK_DURATION_FOR_CROSSFADE_MS) {
                    isCrossfading = false
                    clearPreloadedNext()
                    return@launch
                }

                val resolved = preloaded?.resolved ?: withContext(Dispatchers.IO) {
                    InnerTubeEngine.player(
                        videoId = nextTrack.videoId,
                        trackTitle = nextTrack.title,
                    )
                }.also { StreamSessionRegistry.register(nextTrack.videoId, it) }

                if (preloaded == null) {
                    val sessionId = ensureSharedAudioSessionId()
                    if (sessionId != C.AUDIO_SESSION_ID_UNSET && sessionId > 0) {
                        incoming.setAudioSessionId(sessionId)
                    }
                    incoming.setPreloadConfiguration(ExoPlayer.PreloadConfiguration(PRELOAD_TARGET_DURATION_US))
                    incoming.stop()
                    incoming.clearMediaItems()
                    incoming.volume = 0f
                    incoming.playWhenReady = false
                    incoming.setMediaItem(buildMediaItem(nextTrack, resolved))
                    incoming.prepare()
                }

                // Wait briefly only if incoming wasn't already buffered by the 5s preload
                var waitedMs = 0L
                while (incoming.playbackState == Player.STATE_BUFFERING && waitedMs < 1_500L) {
                    delay(16L)
                    waitedMs += 16L
                }

                // Check actual decoded duration guard (< 8s -> skip crossfade & hard-switch cleanly)
                val actualNextDurationMs = incoming.duration
                if (
                    actualNextDurationMs != C.TIME_UNSET &&
                    actualNextDurationMs > 0L &&
                    actualNextDurationMs < MIN_NEXT_TRACK_DURATION_FOR_CROSSFADE_MS
                ) {
                    preloadedEntry = null
                    isCrossfading = false
                    if (target.switchToSection != null && target.switchToSection.isNotEmpty()) {
                        target.nextHomeSectionIndex?.let { currentHomeSectionIndex = it }
                        playbackQueue.clear()
                        playbackQueue.addAll(target.switchToSection)
                    }
                    currentQueueIndex = target.queueIndex
                    crossfadeTriggeredForVideoId = null
                    activePlayer = incoming
                    standbyPlayer = outgoing
                    outgoing.stop()
                    outgoing.clearMediaItems()
                    outgoing.volume = 1f
                    incoming.volume = 1f
                    requestAudioFocus()
                    incoming.play()
                    _playerState.value = PlayerUiState(
                        currentTrack = nextTrack,
                        isPlaying = true,
                        isBuffering = false,
                        positionMs = 0L,
                        durationMs = actualNextDurationMs,
                        queueIndex = target.queueIndex,
                        queueSize = playbackQueue.size,
                    )
                    MusicPlaybackService.updateActivePlayer(incoming)
                    appContext?.let { MusicPlaybackService.syncPlayback(it) }
                    scheduleTrackTransitionMessages()
                    return@launch
                }

                // Commit queue pointers and promote B to primary
                if (target.switchToSection != null && target.switchToSection.isNotEmpty()) {
                    target.nextHomeSectionIndex?.let { currentHomeSectionIndex = it }
                    playbackQueue.clear()
                    playbackQueue.addAll(target.switchToSection)
                }
                if (target.queueIndex !in playbackQueue.indices) {
                    isCrossfading = false
                    return@launch
                }

                preloadedEntry = null
                currentQueueIndex = target.queueIndex
                crossfadeTriggeredForVideoId = null
                activePlayer = incoming
                standbyPlayer = outgoing
                requestAudioFocus()

                _playerState.value = PlayerUiState(
                    currentTrack = nextTrack,
                    isPlaying = true,
                    isBuffering = incoming.playbackState == Player.STATE_BUFFERING,
                    positionMs = 0L,
                    durationMs = incoming.duration.coerceAtLeast(0L),
                    queueIndex = target.queueIndex,
                    queueSize = playbackQueue.size,
                )
                MusicPlaybackService.updateActivePlayer(incoming)
                appContext?.let { MusicPlaybackService.syncPlayback(it) }

                val staggerMs = if (staggered) FADE_IN_STAGGER_MS else 0L
                val totalEnvelopeMs = CROSSFADE_DURATION_MS + staggerMs
                val startRealtimeMs = SystemClock.elapsedRealtime()
                var incomingStarted = false
                var outgoingStopped = false

                incoming.volume = 0f
                if (staggerMs == 0L) {
                    incoming.play()
                    incomingStarted = true
                }

                while (isActive) {
                    val elapsedMs = (SystemClock.elapsedRealtime() - startRealtimeMs).coerceAtLeast(0L)

                    // Outgoing A fades out over 0..300ms: P_A(t) = 1 - t², gain = sqrt(1 - t²)
                    if (!outgoingStopped) {
                        val tA = (elapsedMs.toFloat() / CROSSFADE_DURATION_MS.toFloat()).coerceIn(0f, 1f)
                        val gainA = sqrt((1f - tA * tA).coerceAtLeast(0f))
                        outgoing.volume = gainA
                        if (elapsedMs >= CROSSFADE_DURATION_MS) {
                            outgoing.stop()
                            outgoing.clearMediaItems()
                            outgoing.volume = 1f
                            outgoingStopped = true
                        }
                    }

                    // Incoming B starts 100ms after fade-out begins and rises over 300ms: P_B(t) = t², gain = t
                    if (elapsedMs >= staggerMs) {
                        if (!incomingStarted) {
                            incoming.volume = 0f
                            incoming.play()
                            incomingStarted = true
                        }
                        val tB = ((elapsedMs - staggerMs).toFloat() / CROSSFADE_DURATION_MS.toFloat())
                            .coerceIn(0f, 1f)
                        incoming.volume = tB
                    }

                    if (elapsedMs >= totalEnvelopeMs) break
                    delay(FADE_FRAME_MS)
                }

                if (!incomingStarted) {
                    incoming.play()
                }
                incoming.volume = 1f
                if (!outgoingStopped) {
                    outgoing.stop()
                    outgoing.clearMediaItems()
                    outgoing.volume = 1f
                }
                consecutiveFailures = 0
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("ERROR", "Crossfade transition failed: ${e.message}", e)
                outgoing.volume = 1f
                incoming.stop()
                incoming.clearMediaItems()
                incoming.volume = 1f
                activePlayer = outgoing
                standbyPlayer = incoming
            } finally {
                isCrossfading = false
                scheduleTrackTransitionMessages()
            }
        }
    }

    private fun cancelCrossfade() {
        cancelPositionMessages()
        crossfadeJob?.cancel()
        crossfadeJob = null
        isCrossfading = false
    }

    private fun peekNextTrackTarget(): NextTrackTarget? {
        if (playbackQueue.isNotEmpty()) {
            val nextIdx = currentQueueIndex + 1
            if (nextIdx in playbackQueue.indices) {
                return NextTrackTarget(
                    queueIndex = nextIdx,
                    switchToSection = null,
                    nextHomeSectionIndex = null,
                    track = playbackQueue[nextIdx],
                )
            }
        }
        if (homeSectionsQueue.isNotEmpty()) {
            val nextSecIdx = (currentHomeSectionIndex + 1) % homeSectionsQueue.size
            val sec = homeSectionsQueue[nextSecIdx]
            if (sec.isNotEmpty()) {
                return NextTrackTarget(
                    queueIndex = 0,
                    switchToSection = sec,
                    nextHomeSectionIndex = nextSecIdx,
                    track = sec[0],
                )
            }
        }
        if (playbackQueue.size > 1) {
            return NextTrackTarget(
                queueIndex = 0,
                switchToSection = null,
                nextHomeSectionIndex = null,
                track = playbackQueue[0],
            )
        }
        return null
    }

    private fun parseDurationMs(rawDuration: String?): Long? {
        val trimmed = rawDuration?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val parts = trimmed.split(":").mapNotNull { it.trim().toLongOrNull() }
        if (parts.isEmpty()) return null
        val totalSeconds = when (parts.size) {
            1 -> parts[0]
            2 -> parts[0] * 60L + parts[1]
            3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
            else -> return null
        }
        return if (totalSeconds > 0L) totalSeconds * 1_000L else null
    }

    private fun buildMediaItem(track: TrackItem, resolved: ResolvedStream): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.albumName)
            .build()
        return MediaItem.Builder()
            .setMediaId(track.videoId)
            .setUri(resolved.url)
            .setMediaMetadata(metadata)
            .build()
    }

    fun togglePlayPause() {
        val player = activePlayer ?: return
        if (player.isPlaying) {
            pausePlayback()
        } else {
            requestAudioFocus()
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
            appContext?.let { MusicPlaybackService.syncPlayback(it) }
        }
    }

    fun pausePlayback() {
        cancelCrossfade()
        activePlayer?.pause()
        standbyPlayer?.stop()
        _playerState.value = _playerState.value.copy(isPlaying = false)
        appContext?.let { MusicPlaybackService.syncPlayback(it) }
    }

    fun playNextInQueue(autoAdvance: Boolean = false) {
        if (!autoAdvance) {
            consecutiveFailures = 0
        }
        if (playbackQueue.isEmpty()) {
            startNextHomeSection()
            return
        }
        val nextIndex = currentQueueIndex + 1
        if (nextIndex in playbackQueue.indices) {
            playTrackAtIndex(nextIndex, crossfadeIfPlaying = !autoAdvance)
        } else {
            if (!startNextHomeSection()) {
                playTrackAtIndex(0, crossfadeIfPlaying = !autoAdvance)
            }
        }
    }

    private fun startNextHomeSection(): Boolean {
        if (homeSectionsQueue.isEmpty()) {
            val fallback = _cachedHomeTracks.value
            if (fallback.isEmpty()) return false
            playbackQueue.clear()
            playbackQueue.addAll(fallback)
            playTrackAtIndex(0, crossfadeIfPlaying = false)
            return true
        }
        currentHomeSectionIndex = (currentHomeSectionIndex + 1) % homeSectionsQueue.size
        val nextSectionTracks = homeSectionsQueue[currentHomeSectionIndex]
        if (nextSectionTracks.isEmpty()) return false
        playbackQueue.clear()
        playbackQueue.addAll(nextSectionTracks)
        playTrackAtIndex(0, crossfadeIfPlaying = false)
        return true
    }

    fun playPreviousInQueue() {
        if (playbackQueue.isEmpty()) return
        consecutiveFailures = 0
        val player = activePlayer
        if (player != null && player.currentPosition > 3_000L) {
            player.seekTo(0L)
            scheduleTrackTransitionMessages()
            return
        }
        val prevIndex = if (currentQueueIndex > 0) currentQueueIndex - 1 else playbackQueue.lastIndex
        playTrackAtIndex(prevIndex, crossfadeIfPlaying = false)
    }

    fun seekTo(positionMs: Long) {
        activePlayer?.seekTo(positionMs.coerceAtLeast(0L))
        scheduleTrackTransitionMessages()
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    PlatformAudioAttributes.Builder()
                        .setUsage(PlatformAudioAttributes.USAGE_MEDIA)
                        .setContentType(PlatformAudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(audioFocusChangeListener)
                .build()
                .also { audioFocusRequest = it }
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                audioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN,
            )
        }
    }

    fun isTrackStarred(videoId: String): Boolean =
        _starredTracks.value.any { it.videoId == videoId }

    fun toggleStarTrack(track: TrackItem): Boolean {
        val current = _starredTracks.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.videoId == track.videoId }
        val nowStarred = if (existingIndex >= 0) {
            current.removeAt(existingIndex)
            false
        } else {
            current.add(0, track)
            true
        }
        _starredTracks.value = current
        persistStarredTracks(current)
        return nowStarred
    }

    fun isArtistStarred(artistName: String): Boolean =
        _starredArtists.value.any { it.equals(artistName, ignoreCase = true) }

    fun toggleStarArtist(artistName: String): Boolean {
        val trimmed = artistName.trim()
        if (trimmed.isEmpty()) return false
        val current = _starredArtists.value.toMutableSet()
        val existing = current.firstOrNull { it.equals(trimmed, ignoreCase = true) }
        val nowStarred = if (existing != null) {
            current.remove(existing)
            false
        } else {
            current.add(trimmed)
            true
        }
        _starredArtists.value = current
        prefs?.edit()?.putStringSet(KEY_STARRED_ARTISTS, current)?.apply()
        return nowStarred
    }

    private fun loadPersistedFavorites() {
        val rawTracks = prefs?.getString(KEY_STARRED_TRACKS, null)
        if (!rawTracks.isNullOrBlank()) {
            try {
                _starredTracks.value = json.decodeFromString<List<TrackItem>>(rawTracks)
            } catch (_: Exception) {
            }
        }
        val savedArtists = prefs?.getStringSet(KEY_STARRED_ARTISTS, emptySet()).orEmpty()
        _starredArtists.value = savedArtists.toSet()
    }

    private fun persistStarredTracks(tracks: List<TrackItem>) {
        try {
            val serialized = json.encodeToString(tracks)
            prefs?.edit()?.putString(KEY_STARRED_TRACKS, serialized)?.apply()
        } catch (_: Exception) {
        }
    }
}
