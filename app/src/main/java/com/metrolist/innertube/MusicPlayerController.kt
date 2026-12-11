package com.metrolist.innertube

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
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

data class PlayerUiState(
    val currentTrack: TrackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queueIndex: Int = -1,
    val queueSize: Int = 0,
)

object MusicPlayerController {

    private const val TAG = "MusicPlayerController"
    private const val PREFS_NAME = "innertube_music_prefs"
    private const val KEY_STARRED_TRACKS = "starred_tracks_json"
    private const val KEY_STARRED_ARTISTS = "starred_artists_set"
    private const val CHROME_131_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val serializerJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val innerTube: InnerTube
        get() = InnerTube.instance

    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null
    private var exoPlayer: ExoPlayer? = null

    private val playbackQueue = mutableListOf<TrackItem>()
    private var currentQueueIndex: Int = -1
    private val homeSectionsQueue = mutableListOf<List<TrackItem>>()
    private var currentHomeSectionIndex: Int = 0
    private var isResolvingTransition: Boolean = false

    private var streamResolveJob: Job? = null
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

    @OptIn(UnstableApi::class)
    fun initialize(context: Context) {
        if (exoPlayer != null) return
        val appCtx = context.applicationContext
        appContext = appCtx
        prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadPersistedFavorites()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(CHROME_131_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setDefaultRequestProperties(
                mapOf(
                    "Referer" to "https://music.youtube.com",
                    "Origin" to "https://music.youtube.com",
                    "User-Agent" to CHROME_131_USER_AGENT,
                )
            )

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(appCtx)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpDataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _playerState.value = _playerState.value.copy(isPlaying = isPlaying)
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && !isResolvingTransition) {
                            Log.d(TAG, "onMediaItemTransition(AUTO): advancing queue index")
                            playNextInQueue(autoAdvance = true)
                        }
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_BUFFERING -> {
                                _playerState.value = _playerState.value.copy(isBuffering = true)
                            }
                            Player.STATE_READY -> {
                                val dur = duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
                                _playerState.value = _playerState.value.copy(
                                    isBuffering = false,
                                    durationMs = dur,
                                )
                            }
                            Player.STATE_ENDED -> {
                                _playerState.value = _playerState.value.copy(isBuffering = false)
                                playNextInQueue(autoAdvance = true)
                            }
                            Player.STATE_IDLE -> {
                                _playerState.value = _playerState.value.copy(isBuffering = false)
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        Log.e(TAG, "ExoPlayer playback error: ${error.message}", error)
                        _playerState.value = _playerState.value.copy(isBuffering = false)
                        appContext?.let { ctx ->
                            Toast.makeText(ctx, "Playback error: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                        playNextInQueue(autoAdvance = true)
                    }
                })
            }

        startProgressTicker()
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            while (isActive) {
                val player = exoPlayer
                if (player != null && _playerState.value.currentTrack != null) {
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
                        ?: _playerState.value.durationMs
                    _playerState.value = _playerState.value.copy(
                        positionMs = pos,
                        durationMs = dur,
                        isPlaying = player.isPlaying,
                    )
                }
                delay(400L)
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
        playbackQueue.clear()
        playbackQueue.addAll(tracks)
        playTrackAtIndex(startIndex)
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

    private fun playTrackAtIndex(index: Int) {
        if (index !in playbackQueue.indices) return
        currentQueueIndex = index
        val track = playbackQueue[index]

        isResolvingTransition = true
        exoPlayer?.stop()
        _playerState.value = PlayerUiState(
            currentTrack = track,
            isPlaying = false,
            isBuffering = true,
            positionMs = 0L,
            durationMs = 0L,
            queueIndex = index,
            queueSize = playbackQueue.size,
        )

        streamResolveJob?.cancel()
        streamResolveJob = scope.launch {
            val clientChain = listOf(
                YouTubeClient.ANDROID_VR,
                YouTubeClient.ANDROID_VR_STREAM,
                YouTubeClient.TVHTML5_SIMPLY_EMBEDDED,
            )
            var resolvedUrl: String? = null
            var lastError: Exception? = null
            try {
                for ((attemptIdx, candidateClient) in clientChain.withIndex()) {
                    try {
                        val url = withContext(Dispatchers.IO) {
                            resolvePlayableAudioStreamUrlForClient(
                                innerTube = innerTube,
                                videoId = track.videoId,
                                client = candidateClient,
                                trackTitle = track.title,
                            )
                        }
                        if (url.isNotBlank()) {
                            resolvedUrl = url
                            break
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        lastError = e
                        Log.e(
                            TAG,
                            "Stream client #${attemptIdx + 1}/${clientChain.size} (${candidateClient.clientName}/${candidateClient.clientVersion}) failed for '${track.title}': ${e.message}",
                            e,
                        )
                        // Do not jump to next track yet; give the remaining clients a chance
                    }
                }

                val streamUrl = resolvedUrl
                if (streamUrl.isNullOrBlank()) {
                    val failure = IllegalStateException(
                        "Failed to stream '${track.title}' after ${clientChain.size} clients: ${lastError?.message ?: "No playable audio"}",
                        lastError,
                    )
                    Log.e(TAG, failure.message, failure)
                    _playerState.value = _playerState.value.copy(isBuffering = false)
                    appContext?.let { ctx ->
                        Toast.makeText(ctx, failure.message, Toast.LENGTH_LONG).show()
                    }
                    if (index + 1 < playbackQueue.size) {
                        playTrackAtIndex(index + 1)
                    }
                    return@launch
                }

                val player = exoPlayer ?: return@launch
                val mediaItem = MediaItem.Builder()
                    .setMediaId(track.videoId)
                    .setUri(streamUrl)
                    .build()
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
            } finally {
                isResolvingTransition = false
            }
        }
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
        }
    }

    fun playNextInQueue(autoAdvance: Boolean = false) {
        if (playbackQueue.isEmpty()) {
            startNextHomeSection()
            return
        }
        val nextIndex = currentQueueIndex + 1
        if (nextIndex in playbackQueue.indices) {
            playTrackAtIndex(nextIndex)
        } else {
            // Queue finished -> start next section from Home "Picked for you"
            if (!startNextHomeSection()) {
                playTrackAtIndex(0)
            }
        }
    }

    private fun startNextHomeSection(): Boolean {
        if (homeSectionsQueue.isEmpty()) {
            val fallback = _cachedHomeTracks.value
            if (fallback.isEmpty()) return false
            playbackQueue.clear()
            playbackQueue.addAll(fallback)
            playTrackAtIndex(0)
            return true
        }
        currentHomeSectionIndex = (currentHomeSectionIndex + 1) % homeSectionsQueue.size
        val nextSectionTracks = homeSectionsQueue[currentHomeSectionIndex]
        if (nextSectionTracks.isEmpty()) return false
        playbackQueue.clear()
        playbackQueue.addAll(nextSectionTracks)
        playTrackAtIndex(0)
        return true
    }

    fun playPreviousInQueue() {
        if (playbackQueue.isEmpty()) return
        val player = exoPlayer
        if (player != null && player.currentPosition > 4_000L) {
            player.seekTo(0L)
            return
        }
        val prevIndex = if (currentQueueIndex > 0) currentQueueIndex - 1 else playbackQueue.lastIndex
        playTrackAtIndex(prevIndex)
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        player.seekTo(positionMs.coerceAtLeast(0L))
        _playerState.value = _playerState.value.copy(positionMs = positionMs.coerceAtLeast(0L))
    }

    fun isTrackStarred(videoId: String): Boolean =
        _starredTracks.value.any { it.videoId == videoId }

    fun toggleStarTrack(track: TrackItem): Boolean {
        val current = _starredTracks.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.videoId == track.videoId }
        val nowStarred = if (existingIdx >= 0) {
            current.removeAt(existingIdx)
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
        _starredArtists.value.any { it.equals(artistName.trim(), ignoreCase = true) }

    fun toggleStarArtist(artistName: String): Boolean {
        val normalized = artistName.trim()
        if (normalized.isEmpty()) return false
        val current = _starredArtists.value.toMutableSet()
        val existing = current.firstOrNull { it.equals(normalized, ignoreCase = true) }
        val nowStarred = if (existing != null) {
            current.remove(existing)
            false
        } else {
            current.add(normalized)
            true
        }
        _starredArtists.value = current
        prefs?.edit()?.putStringSet(KEY_STARRED_ARTISTS, current)?.apply()
        return nowStarred
    }

    private fun loadPersistedFavorites() {
        val p = prefs ?: return
        val rawTracks = p.getString(KEY_STARRED_TRACKS, null)
        if (!rawTracks.isNullOrBlank()) {
            val decoded = runCatching {
                serializerJson.decodeFromString<List<TrackItem>>(rawTracks)
            }.getOrDefault(emptyList())
            _starredTracks.value = decoded
        }
        val rawArtists = p.getStringSet(KEY_STARRED_ARTISTS, emptySet()).orEmpty()
        _starredArtists.value = rawArtists.toSet()
    }

    private fun persistStarredTracks(tracks: List<TrackItem>) {
        val encoded = runCatching { serializerJson.encodeToString(tracks) }.getOrNull() ?: return
        prefs?.edit()?.putString(KEY_STARRED_TRACKS, encoded)?.apply()
    }
}
