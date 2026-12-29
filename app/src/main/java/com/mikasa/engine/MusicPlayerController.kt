package com.mikasa.engine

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
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import com.mikasa.engine.playback.MikasaPlaybackBridge
import kotlinx.serialization.json.Json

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
 * Application-wide playback controller backed by [PlaybackEngineCoordinator]:
 * - Dual ExoPlayer instances for READY-gated predictive preloading and 3-second smooth crossfade ramps
 * - Adaptive track selection configured for fast startup and stall-free quality adaptation
 * - Foreground MediaPlayback Service + in-place MediaSession player handoff + Network WakeLock
 * - SABR + HTTP composite Media3 DataSource
 * - Detailed Logcat + Toast error visibility for stream resolve vs ExoPlayer playback errors
 */
object MusicPlayerController {
    private const val TAG = "MusicPlayerController"
    private const val PREFS_NAME = "mikasa_music_prefs"
    private const val KEY_STARRED_TRACKS = "starred_tracks_json"
    private const val KEY_STARRED_ARTISTS = "starred_artists_set"
    private const val ADAPTIVE_MIN_DURATION_FOR_QUALITY_INCREASE_MS = 5_000
    private const val ADAPTIVE_BANDWIDTH_FRACTION = 0.8f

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
    private var coordinator: PlaybackEngineCoordinator? = null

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
        coordinator?.onAudioFocusChange(focusChange)
    }

    private class ExoPlayerAdapter(
        override val id: String,
        val exoPlayer: ExoPlayer,
    ) : PlayerAdapter {
        override val playbackState: Int
            get() = exoPlayer.playbackState

        override val isPlaying: Boolean
            get() = exoPlayer.isPlaying

        override val playWhenReady: Boolean
            get() = exoPlayer.playWhenReady

        override val currentPosition: Long
            get() = exoPlayer.currentPosition

        override val duration: Long
            get() = exoPlayer.duration

        override val currentMediaId: String?
            get() = exoPlayer.currentMediaItem?.mediaId

        override val playbackSuppressionReason: Int
            get() = exoPlayer.playbackSuppressionReason

        override var volume: Float
            get() = exoPlayer.volume
            set(value) {
                exoPlayer.volume = value.coerceIn(0f, 1f)
            }

        override fun setMediaItem(track: TrackItem, stream: ResolvedStream) {
            exoPlayer.setMediaItem(buildMediaItem(track, stream))
        }

        override fun prepare(playWhenReady: Boolean) {
            exoPlayer.playWhenReady = playWhenReady
            exoPlayer.prepare()
        }

        override fun play() {
            exoPlayer.play()
        }

        override fun pause() {
            exoPlayer.pause()
        }

        override fun stop() {
            exoPlayer.stop()
        }

        override fun clearMediaItems() {
            exoPlayer.clearMediaItems()
        }

        override fun seekTo(positionMs: Long) {
            exoPlayer.seekTo(positionMs.coerceAtLeast(0L))
        }
    }

    private val streamResolverAdapter = object : StreamResolverAdapter {
        override suspend fun resolve(videoId: String, trackTitle: String): ResolvedStream {
            val resolved = InnerTubeEngine.player(videoId = videoId, trackTitle = trackTitle)
            StreamSessionRegistry.register(videoId, resolved)
            return resolved
        }

        override fun averageResolveLatencyMs(): Long = InnerTubeEngine.averageResolveLatencyMs()

        override fun isStreamExpired(stream: ResolvedStream, nowEpochMs: Long): Boolean =
            InnerTubeEngine.isStreamExpired(stream, nowEpochMs)

        override fun invalidateCachedStream(videoId: String) {
            InnerTubeEngine.invalidateCachedStream(videoId)
        }
    }

    private val hostCallbacks = object : PlaybackHostCallbacks {
        override fun onUiStateChanged(state: PlayerUiState) {
            _playerState.value = state
        }

        override fun onActivePlayerCommitted(player: PlayerAdapter) {
            (player as? ExoPlayerAdapter)?.exoPlayer?.let { exo ->
                MusicPlaybackService.updateActivePlayer(exo)
            }
        }

        override fun onSyncServicePlayback() {
            appContext?.let { MusicPlaybackService.syncPlayback(it) }
        }

        override fun onRequestAudioFocus() {
            requestAudioFocus()
        }

        override fun onShowError(message: String, error: Throwable?) {
            Log.e("ERROR", message, error)
            appContext?.let { ctx ->
                Toast.makeText(ctx, message, Toast.LENGTH_LONG).show()
            }
        }

        override fun onDiagnostic(event: PlaybackDiagnosticEvent) {
            Log.d(
                TAG,
                "[${event.transitionId}] ${event.event} cur=${event.currentTrackId ?: "-"} next=${event.nextTrackId ?: "-"} ${event.detail}",
            )
        }
    }

    fun getActivePlayer(): Player? =
        (coordinator?.activePlayer as? ExoPlayerAdapter)?.exoPlayer ?: playerA

    @OptIn(UnstableApi::class)
    fun initialize(context: Context) {
        if (coordinator != null && playerA != null && playerB != null) return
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

        lateinit var adapterA: ExoPlayerAdapter
        lateinit var adapterB: ExoPlayerAdapter

        val exoA = buildExoPlayer(appCtx, dataSourceFactory, audioAttributes) { adapterA }
        val exoB = buildExoPlayer(appCtx, dataSourceFactory, audioAttributes) { adapterB }
        adapterA = ExoPlayerAdapter("playerA", exoA)
        adapterB = ExoPlayerAdapter("playerB", exoB)

        playerA = exoA
        playerB = exoB

        val engine = PlaybackEngineCoordinator(
            playerA = adapterA,
            playerB = adapterB,
            resolver = streamResolverAdapter,
            host = hostCallbacks,
            scope = scope,
            ioDispatcher = Dispatchers.IO,
            clockMs = { SystemClock.elapsedRealtime() },
            wallClockMs = { System.currentTimeMillis() },
        )
        coordinator = engine
        engine.startProgressTicker()
    }

    @OptIn(UnstableApi::class)
    private fun buildExoPlayer(
        appCtx: Context,
        dataSourceFactory: MikasaDataSourceFactory,
        audioAttributes: AudioAttributes,
        adapterProvider: () -> PlayerAdapter,
    ): ExoPlayer {
        val trackSelector = DefaultTrackSelector(
            appCtx,
            AdaptiveTrackSelection.Factory(
                ADAPTIVE_MIN_DURATION_FOR_QUALITY_INCREASE_MS,
                AdaptiveTrackSelection.DEFAULT_MAX_DURATION_FOR_QUALITY_DECREASE_MS,
                AdaptiveTrackSelection.DEFAULT_MIN_DURATION_TO_RETAIN_AFTER_DISCARD_MS,
                ADAPTIVE_BANDWIDTH_FRACTION,
            ),
        )
        return ExoPlayer.Builder(appCtx)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setTrackSelector(trackSelector)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                setWakeMode(C.WAKE_MODE_NETWORK)
                volume = 1f
                addListener(createPlayerListener(adapterProvider))
            }
    }

    private fun createPlayerListener(adapterProvider: () -> PlayerAdapter): Player.Listener =
        object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                coordinator?.onPlayerIsPlayingChanged(adapterProvider(), isPlaying)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                coordinator?.onMediaItemTransition(adapterProvider(), mediaItem?.mediaId, reason)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                coordinator?.onPlaybackStateChanged(adapterProvider(), playbackState)
            }

            override fun onPlayerError(error: PlaybackException) {
                coordinator?.onPlayerError(
                    owner = adapterProvider(),
                    errorCodeName = error.errorCodeName,
                    errorCode = error.errorCode,
                    errorMessage = error.message,
                )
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
        coordinator?.updateHomeCache(tracks, sections)
    }

    fun syncExternalPlayerState(state: PlayerUiState) {
        _playerState.value = state
    }

    fun playQueue(tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int = -1) {
        if (MikasaPlaybackBridge.playTracks(tracks, startIndex)) return
        coordinator?.playQueue(tracks, startIndex, sectionIndex)
    }

    fun enqueuePlayNext(track: TrackItem) {
        if (MikasaPlaybackBridge.enqueueNext(track)) return
        coordinator?.enqueuePlayNext(track)
    }

    fun togglePlayPause() {
        if (MikasaPlaybackBridge.togglePlayPause()) return
        coordinator?.togglePlayPause()
    }

    fun pausePlayback() {
        if (MikasaPlaybackBridge.pause()) return
        coordinator?.pausePlayback()
    }

    fun playNextInQueue(autoAdvance: Boolean = false) {
        if (MikasaPlaybackBridge.seekToNext()) return
        coordinator?.playNextInQueue(autoAdvance)
    }

    fun playPreviousInQueue() {
        if (MikasaPlaybackBridge.seekToPrevious()) return
        coordinator?.playPreviousInQueue()
    }

    fun seekTo(positionMs: Long) {
        if (MikasaPlaybackBridge.seekTo(positionMs)) return
        coordinator?.seekTo(positionMs)
    }

    fun setRepeatMode(mode: RepeatMode) {
        if (MikasaPlaybackBridge.setRepeatMode(mode)) return
        coordinator?.setRepeatMode(mode)
    }

    fun setShuffleEnabled(enabled: Boolean) {
        if (MikasaPlaybackBridge.setShuffleEnabled(enabled)) return
        coordinator?.setShuffleEnabled(enabled)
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
