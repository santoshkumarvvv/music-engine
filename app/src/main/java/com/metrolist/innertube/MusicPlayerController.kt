package com.metrolist.innertube

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes as PlatformAudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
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
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class PlayerUiState(
    val currentTrack: TrackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queueIndex: Int = -1,
    val queueSize: Int = 0,
)

/**
 * Application-wide playback controller with:
 * - Dual ExoPlayer instances for 3-second smooth crossfade volume ramps
 * - Foreground MediaPlayback Service + MediaSession + Network WakeLock for screen-off playback
 * - SABR + HTTP composite Media3 DataSource
 * - Detailed Logcat + Toast error visibility for stream resolve vs ExoPlayer playback errors
 */
object MusicPlayerController {
    private const val TAG = "MusicPlayerController"
    private const val PREFS_NAME = "mikasa_music_prefs"
    private const val KEY_STARRED_TRACKS = "starred_tracks_json"
    private const val KEY_STARRED_ARTISTS = "starred_artists_set"
    private const val CROSSFADE_DURATION_MS = 3_000L
    private const val CROSSFADE_STEPS = 45
    private const val MIN_TRACK_DURATION_FOR_CROSSFADE_MS = 8_000L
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
    private var crossfadeJob: Job? = null
    private var progressTickerJob: Job? = null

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

        val dataSourceFactory = MikasaDataSourceFactory()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // Manage AudioFocus at controller level so dual ExoPlayers can overlap during 3s crossfade
        playerA = buildExoPlayer(appCtx, dataSourceFactory, audioAttributes)
        playerB = buildExoPlayer(appCtx, dataSourceFactory, audioAttributes)
        activePlayer = playerA
        standbyPlayer = playerB

        startProgressTicker()
    }

    @OptIn(UnstableApi::class)
    private fun buildExoPlayer(
        appCtx: Context,
        dataSourceFactory: MikasaDataSourceFactory,
        audioAttributes: AudioAttributes,
    ): ExoPlayer {
        return ExoPlayer.Builder(appCtx)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                setWakeMode(C.WAKE_MODE_NETWORK)
                volume = 1f
                addListener(createPlayerListener(this))
            }
    }

    private fun createPlayerListener(owner: ExoPlayer): Player.Listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (owner !== activePlayer) return
            _playerState.value = _playerState.value.copy(isPlaying = isPlaying)
            appContext?.let { MusicPlaybackService.syncPlayback(it) }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (owner !== activePlayer) return
            if (isCrossfading) {
                Log.d(TAG, "onMediaItemTransition: consumed while crossfading")
                return
            }
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && !isResolvingTransition) {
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
            if (owner !== activePlayer) {
                Log.e("ERROR", "Standby ExoPlayer error [${error.errorCodeName}/${error.errorCode}]: ${error.message}", error)
                return
            }
            val trackTitle = _playerState.value.currentTrack?.title ?: "Track"
            val errorMsg = "$trackTitle — ExoPlayer ${error.errorCodeName} (${error.errorCode}): ${error.message}"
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
                    val dur = player.duration
                    val durKnown = dur != C.TIME_UNSET && dur > 0L
                    _playerState.value = _playerState.value.copy(
                        positionMs = pos,
                        durationMs = if (durKnown) dur else 0L,
                        isPlaying = player.isPlaying,
                    )

                    // Trigger 3-second dual-ExoPlayer crossfade before current track ends
                    if (
                        player.isPlaying &&
                        !isCrossfading &&
                        !isResolvingTransition &&
                        crossfadeTriggeredForVideoId != currentTrack.videoId
                    ) {
                        val crossfadeWindowMs = CROSSFADE_DURATION_MS + 500L
                        val estimatedDurationMs = if (durKnown) {
                            dur
                        } else {
                            val parts = currentTrack.duration.trim().split(":")
                            when (parts.size) {
                                2 -> {
                                    val m = parts[0].toLongOrNull()
                                    val s = parts[1].toLongOrNull()
                                    if (m != null && s != null) (m * 60L + s) * 1000L else 0L
                                }
                                3 -> {
                                    val h = parts[0].toLongOrNull()
                                    val m = parts[1].toLongOrNull()
                                    val s = parts[2].toLongOrNull()
                                    if (h != null && m != null && s != null) (h * 3600L + m * 60L + s) * 1000L else 0L
                                }
                                else -> 0L
                            }
                        }
                        val shouldTrigger = if (durKnown) {
                            val remainingMs = dur - pos
                            dur > crossfadeWindowMs && remainingMs > 0L && remainingMs < crossfadeWindowMs
                        } else {
                            estimatedDurationMs > crossfadeWindowMs && pos > (estimatedDurationMs - crossfadeWindowMs)
                        }
                        if (shouldTrigger) {
                            val nextTarget = peekNextTrackIndex()
                            if (nextTarget != null) {
                                crossfadeTriggeredForVideoId = currentTrack.videoId
                                startCrossfadeToNext(nextTarget.first, nextTarget.second)
                            }
                        }
                    }
                }
                delay(250L)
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
    }

    private fun playTrackAtIndex(index: Int, crossfadeIfPlaying: Boolean = false) {
        if (index !in playbackQueue.indices) return
        val outgoing = activePlayer
        val shouldCrossfade = crossfadeIfPlaying && outgoing != null && outgoing.isPlaying && standbyPlayer != null

        if (shouldCrossfade) {
            startCrossfadeToNext(nextQueueIndex = index, switchToSection = null)
            return
        }

        cancelCrossfade()
        currentQueueIndex = index
        val track = playbackQueue[index]
        crossfadeTriggeredForVideoId = null
        isResolvingTransition = true

        activePlayer?.stop()
        activePlayer?.volume = 1f
        standbyPlayer?.stop()
        standbyPlayer?.volume = 1f

        _playerState.value = PlayerUiState(
            currentTrack = track,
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
                        videoId = track.videoId,
                        trackTitle = track.title,
                    )
                }
                StreamSessionRegistry.register(track.videoId, resolved)

                val player = activePlayer ?: return@launch
                requestAudioFocus()
                player.volume = 1f
                player.setMediaItem(buildMediaItem(track, resolved))
                player.prepare()
                player.play()
                MusicPlaybackService.updateActivePlayer(player)
                appContext?.let { MusicPlaybackService.syncPlayback(it) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val msg = "${track.title} — Stream resolve failed: ${e.message}"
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
     * Smooth 3-second dual-ExoPlayer crossfade:
     * resolves next track onto standbyPlayer at volume 0f, ramps incoming 0f->1f and outgoing 1f->0f,
     * then swaps activePlayer cleanly and rebinds MediaSession.
     */
    private fun startCrossfadeToNext(nextQueueIndex: Int, switchToSection: List<TrackItem>?) {
        val outgoing = activePlayer ?: return
        val incoming = standbyPlayer ?: return

        crossfadeJob?.cancel()
        isCrossfading = true

        crossfadeJob = scope.launch(start = CoroutineStart.LAZY) {
            try {
                if (switchToSection != null && switchToSection.isNotEmpty()) {
                    playbackQueue.clear()
                    playbackQueue.addAll(switchToSection)
                }
                if (nextQueueIndex !in playbackQueue.indices) {
                    return@launch
                }

                val nextTrack = playbackQueue[nextQueueIndex]
                // 15-second stream resolution timeout, separate from the STATE_READY buffer wait
                val resolved = withTimeoutOrNull(15_000L) {
                    withContext(Dispatchers.IO) {
                        InnerTubeEngine.player(
                            videoId = nextTrack.videoId,
                            trackTitle = nextTrack.title,
                        )
                    }
                }
                if (resolved == null) {
                    Log.e("ERROR", "Crossfade stream resolution timed out after 15000ms for ${nextTrack.title}")
                    return@launch
                }
                StreamSessionRegistry.register(nextTrack.videoId, resolved)

                requestAudioFocus()
                incoming.stop()
                incoming.volume = 0f
                incoming.setMediaItem(buildMediaItem(nextTrack, resolved))
                incoming.prepare()
                incoming.play()

                // Wait for incoming to reach STATE_READY (no 10s buffer cap; 15s hard timeout)
                val ready = withTimeoutOrNull(15_000L) {
                    while (incoming.playbackState != Player.STATE_READY && incoming.playbackState != Player.STATE_ENDED) {
                        delay(50L)
                    }
                    incoming.playbackState == Player.STATE_READY
                } ?: false

                if (!ready) {
                    // Hard timeout or stalled stream: skip crossfade, gapless handoff with 200ms silence pad
                    outgoing.stop()
                    outgoing.clearMediaItems()
                    delay(200L)
                    incoming.volume = 1f
                } else {
                    val stepDelayMs = CROSSFADE_DURATION_MS / CROSSFADE_STEPS
                    for (step in 1..CROSSFADE_STEPS) {
                        val t = step.toFloat() / CROSSFADE_STEPS
                        incoming.volume = sin(t * PI.toFloat() / 2f)
                        outgoing.volume = cos(t * PI.toFloat() / 2f)
                        delay(stepDelayMs)
                    }

                    incoming.volume = 1f
                    outgoing.stop()
                    outgoing.clearMediaItems()
                }
                outgoing.volume = 1f
                // Swap active/standby pointers, clear trigger guard, and rebind MediaSession once after outgoing stops
                currentQueueIndex = nextQueueIndex
                activePlayer = incoming
                standbyPlayer = outgoing
                crossfadeTriggeredForVideoId = null
                _playerState.value = PlayerUiState(
                    currentTrack = nextTrack,
                    isPlaying = incoming.isPlaying,
                    isBuffering = incoming.playbackState == Player.STATE_BUFFERING,
                    positionMs = incoming.currentPosition.coerceAtLeast(0L),
                    durationMs = incoming.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L,
                    queueIndex = nextQueueIndex,
                    queueSize = playbackQueue.size,
                )
                MusicPlaybackService.updateActivePlayer(incoming)
                appContext?.let { MusicPlaybackService.syncPlayback(it) }
                consecutiveFailures = 0
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("ERROR", "Crossfade transition failed: ${e.message}", e)
                incoming.stop()
                incoming.clearMediaItems()
                incoming.volume = 1f
                outgoing.volume = 1f
                activePlayer = outgoing
                standbyPlayer = incoming
            } finally {
                if (currentCoroutineContext()[Job] === crossfadeJob) {
                    isCrossfading = false
                }
            }
        }
        crossfadeJob?.start()
    }

    private fun cancelCrossfade() {
        crossfadeJob?.cancel()
        crossfadeJob = null
        isCrossfading = false
    }

    private fun peekNextTrackIndex(): Pair<Int, List<TrackItem>?>? {
        if (playbackQueue.isNotEmpty()) {
            val nextIdx = currentQueueIndex + 1
            if (nextIdx in playbackQueue.indices) {
                return nextIdx to null
            }
        }
        if (homeSectionsQueue.isNotEmpty()) {
            val nextSecIdx = (currentHomeSectionIndex + 1) % homeSectionsQueue.size
            val sec = homeSectionsQueue[nextSecIdx]
            if (sec.isNotEmpty()) {
                currentHomeSectionIndex = nextSecIdx
                return 0 to sec
            }
        }
        if (playbackQueue.size > 1) {
            return 0 to null
        }
        return null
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
            return
        }
        val prevIndex = if (currentQueueIndex > 0) currentQueueIndex - 1 else playbackQueue.lastIndex
        playTrackAtIndex(prevIndex, crossfadeIfPlaying = false)
    }

    fun seekTo(positionMs: Long) {
        activePlayer?.seekTo(positionMs.coerceAtLeast(0L))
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
            runCatching {
                _starredTracks.value = json.decodeFromString<List<TrackItem>>(rawTracks)
            }
        }
        val savedArtists = prefs?.getStringSet(KEY_STARRED_ARTISTS, emptySet()).orEmpty()
        _starredArtists.value = savedArtists.toSet()
    }

    private fun persistStarredTracks(tracks: List<TrackItem>) {
        runCatching {
            val serialized = json.encodeToString(tracks)
            prefs?.edit()?.putString(KEY_STARRED_TRACKS, serialized)?.apply()
        }
    }
}
