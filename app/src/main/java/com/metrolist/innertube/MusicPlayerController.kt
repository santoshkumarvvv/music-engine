package com.metrolist.innertube

import android.content.Context
import android.content.SharedPreferences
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
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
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

    private const val PREFS_NAME = "innertube_music_prefs"
    private const val KEY_STARRED_TRACKS = "starred_tracks_json"
    private const val KEY_STARRED_ARTISTS = "starred_artists_set"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val serializerJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val httpClient: HttpClient by lazy {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(serializerJson)
            }
        }
    }

    val innerTube: InnerTube by lazy {
        InnerTube(
            httpClient = httpClient,
            locale = YouTubeLocale(hl = "en", gl = "IN"),
        )
    }

    private val fallbackClients = listOf(
        YouTubeClient.WEB,
        YouTubeClient(
            clientName = "ANDROID_VR",
            clientVersion = "1.43.32",
            userAgent = "com.google.android.apps.youtube.vr.oculus/1.43.32 (Linux; U; Android 12; en_US; Quest 3; Build/SQ3A.220605.009.A1; Cronet/107.0.5284.2)",
            useSignatureTimestamp = false,
        ),
        YouTubeClient(
            clientName = "IOS",
            clientVersion = "19.29.1",
            userAgent = "com.google.ios.youtube/19.29.1 (iPhone16,2; U; CPU iOS 17_5_1 like Mac OS X;)",
            useSignatureTimestamp = false,
        ),
    )

    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null
    private var exoPlayer: ExoPlayer? = null

    private val playbackQueue = mutableListOf<TrackItem>()
    private var currentQueueIndex: Int = -1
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
            .setUserAgent(YouTubeClient.WEB.userAgent)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setDefaultRequestProperties(
                mapOf(
                    "Referer" to "https://music.youtube.com/",
                    "Origin" to "https://music.youtube.com",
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
                        _playerState.value = _playerState.value.copy(isBuffering = false)
                        appContext?.let { ctx ->
                            Toast.makeText(ctx, "Stream error, playing next track…", Toast.LENGTH_SHORT).show()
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

    fun updateHomeCache(tracks: List<TrackItem>, artists: List<ArtistProfile>) {
        if (tracks.isNotEmpty()) {
            _cachedHomeTracks.value = tracks
        }
        if (artists.isNotEmpty()) {
            _cachedArtists.value = artists
        }
    }

    fun playQueue(tracks: List<TrackItem>, startIndex: Int) {
        if (tracks.isEmpty() || startIndex !in tracks.indices) return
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
            val streamUrl = withContext(Dispatchers.IO) {
                resolveStreamUrlWithFallback(track.videoId)
            }
            if (streamUrl.isNullOrBlank()) {
                _playerState.value = _playerState.value.copy(isBuffering = false)
                appContext?.let { ctx ->
                    Toast.makeText(ctx, "Unable to stream ${track.title}", Toast.LENGTH_SHORT).show()
                }
                if (playbackQueue.size > 1 && index + 1 < playbackQueue.size) {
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
        }
    }

    private suspend fun resolveStreamUrlWithFallback(videoId: String): String? {
        for (client in fallbackClients) {
            val url = runCatching {
                resolvePlayableAudioStreamUrl(
                    innerTube = innerTube,
                    videoId = videoId,
                    client = client,
                )
            }.getOrNull()
            if (!url.isNullOrBlank()) {
                return url
            }
        }
        return null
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
        if (playbackQueue.isEmpty()) return
        val nextIndex = currentQueueIndex + 1
        if (nextIndex in playbackQueue.indices) {
            playTrackAtIndex(nextIndex)
        } else {
            playTrackAtIndex(0)
        }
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
