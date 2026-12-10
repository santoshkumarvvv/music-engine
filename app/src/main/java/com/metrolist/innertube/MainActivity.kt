package com.metrolist.innertube

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.card.MaterialCardView
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class MainActivity : AppCompatActivity() {

    private lateinit var tvSectionLabel: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnClearSearch: ImageButton
    private lateinit var rvSongs: RecyclerView
    private lateinit var layoutLoading: LinearLayout
    private lateinit var tvLoadingStatus: TextView
    private lateinit var tvEmptyState: TextView

    private lateinit var cardPlayerBar: MaterialCardView
    private lateinit var ivPlayerThumb: ImageView
    private lateinit var tvPlayerTitle: TextView
    private lateinit var tvPlayerArtist: TextView
    private lateinit var btnPrev: ImageButton
    private lateinit var btnPlayPause: ImageButton
    private lateinit var pbPlayerBuffering: ProgressBar
    private lateinit var btnNext: ImageButton
    private lateinit var tvCurrentTime: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var tvTotalTime: TextView

    private lateinit var songAdapter: SongAdapter
    private var exoPlayer: ExoPlayer? = null

    private val httpClient by lazy {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    }
                )
            }
        }
    }

    private val innerTube by lazy {
        InnerTube(
            httpClient = httpClient,
            locale = YouTubeLocale(hl = "en", gl = "IN"),
        )
    }

    private var homeTracks: List<TrackItem> = emptyList()
    private val playbackQueue = mutableListOf<TrackItem>()
    private var currentQueueIndex: Int = -1

    private var searchJob: Job? = null
    private var streamResolveJob: Job? = null
    private var progressUpdateJob: Job? = null
    private var isUserSeeking: Boolean = false

    companion object {
        private val FALLBACK_CLIENTS = listOf(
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
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        setupRecyclerView()
        setupExoPlayer()
        setupSearchBar()
        setupPlayerControls()
        startProgressTicker()

        checkForAppUpdateOnStart()
        loadInitialHomeTracks()
    }

    private fun bindViews() {
        tvSectionLabel = findViewById(R.id.tvSectionLabel)
        etSearch = findViewById(R.id.etSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        rvSongs = findViewById(R.id.rvSongs)
        layoutLoading = findViewById(R.id.layoutLoading)
        tvLoadingStatus = findViewById(R.id.tvLoadingStatus)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        cardPlayerBar = findViewById(R.id.cardPlayerBar)
        ivPlayerThumb = findViewById(R.id.ivPlayerThumb)
        tvPlayerTitle = findViewById(R.id.tvPlayerTitle)
        tvPlayerArtist = findViewById(R.id.tvPlayerArtist)
        btnPrev = findViewById(R.id.btnPrev)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        pbPlayerBuffering = findViewById(R.id.pbPlayerBuffering)
        btnNext = findViewById(R.id.btnNext)
        tvCurrentTime = findViewById(R.id.tvCurrentTime)
        seekBar = findViewById(R.id.seekBar)
        tvTotalTime = findViewById(R.id.tvTotalTime)
    }

    private fun setupRecyclerView() {
        songAdapter = SongAdapter { position, _ ->
            val displayedTracks = songAdapter.getItems()
            if (displayedTracks.isNotEmpty() && position in displayedTracks.indices) {
                playbackQueue.clear()
                playbackQueue.addAll(displayedTracks)
                playTrackAtQueueIndex(position)
            }
        }
        rvSongs.layoutManager = LinearLayoutManager(this)
        rvSongs.adapter = songAdapter
    }

    @OptIn(UnstableApi::class)
    private fun setupExoPlayer() {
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

        exoPlayer = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpDataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        updatePlayPauseIcon(isPlaying)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_BUFFERING -> setPlayerBuffering(true)
                            Player.STATE_READY -> {
                                setPlayerBuffering(false)
                                val dur = duration
                                if (dur > 0L && dur != C.TIME_UNSET) {
                                    val formatted = formatDurationMs(dur)
                                    tvTotalTime.text = formatted
                                    playbackQueue.getOrNull(currentQueueIndex)?.let { activeTrack ->
                                        songAdapter.updateTrackDuration(activeTrack.videoId, formatted)
                                    }
                                }
                            }
                            Player.STATE_ENDED -> {
                                setPlayerBuffering(false)
                                playNextInQueue(autoAdvance = true)
                            }
                            Player.STATE_IDLE -> {
                                setPlayerBuffering(false)
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        setPlayerBuffering(false)
                        Toast.makeText(
                            this@MainActivity,
                            "Stream playback error, skipping to next track…",
                            Toast.LENGTH_SHORT
                        ).show()
                        playNextInQueue(autoAdvance = true)
                    }
                })
            }
    }

    private fun setupSearchBar() {
        btnClearSearch.setOnClickListener {
            etSearch.setText("")
            hideKeyboard()
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = etSearch.text?.toString()?.trim().orEmpty()
                hideKeyboard()
                if (query.isNotEmpty()) {
                    triggerSearch(query, immediate = true)
                }
                true
            } else {
                false
            }
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim().orEmpty()
                btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE

                if (query.isEmpty()) {
                    searchJob?.cancel()
                    tvSectionLabel.text = getString(R.string.home_header)
                    if (homeTracks.isNotEmpty()) {
                        showTracks(homeTracks)
                    } else {
                        loadInitialHomeTracks()
                    }
                } else {
                    triggerSearch(query, immediate = false)
                }
            }
        })
    }

    private fun setupPlayerControls() {
        btnPlayPause.setOnClickListener {
            val player = exoPlayer ?: return@setOnClickListener
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0L)
                }
                player.play()
            }
        }

        btnNext.setOnClickListener {
            playNextInQueue(autoAdvance = false)
        }

        btnPrev.setOnClickListener {
            playPreviousInQueue()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val dur = exoPlayer?.duration ?: 0L
                    if (dur > 0L && dur != C.TIME_UNSET) {
                        val targetMs = (progress / 1000.0 * dur).toLong()
                        tvCurrentTime.text = formatDurationMs(targetMs)
                    }
                }
            }

            override fun onStartTrackingTouch(bar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(bar: SeekBar?) {
                isUserSeeking = false
                val player = exoPlayer ?: return
                val dur = player.duration
                if (dur > 0L && dur != C.TIME_UNSET) {
                    val targetMs = ((bar?.progress ?: 0) / 1000.0 * dur).toLong()
                    player.seekTo(targetMs)
                }
            }
        })
    }

    private fun startProgressTicker() {
        progressUpdateJob?.cancel()
        progressUpdateJob = lifecycleScope.launch {
            while (isActive) {
                val player = exoPlayer
                if (player != null && !isUserSeeking) {
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val dur = player.duration
                    tvCurrentTime.text = formatDurationMs(pos)
                    if (dur > 0L && dur != C.TIME_UNSET) {
                        tvTotalTime.text = formatDurationMs(dur)
                        val progress = ((pos.toDouble() / dur.toDouble()) * 1000.0).toInt().coerceIn(0, 1000)
                        seekBar.progress = progress
                    } else {
                        seekBar.progress = 0
                    }
                }
                delay(500L)
            }
        }
    }

    private fun checkForAppUpdateOnStart() {
        lifecycleScope.launch {
            val currentVersion = runCatching {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
            }.getOrDefault("1.0.0")

            val updateInfo = runCatching {
                UpdateChecker.checkForUpdate(
                    owner = "santoshkumarvvv",
                    repo = "music-engine",
                    currentSavedVersion = currentVersion,
                )
            }.getOrNull()

            if (updateInfo != null && !isFinishing && !isDestroyed) {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(getString(R.string.update_title))
                    .setMessage("A newer version (v${updateInfo.latestVersion}) is available. Download and install now?")
                    .setPositiveButton(getString(R.string.update_install)) { _, _ ->
                        runCatching {
                            UpdateChecker.downloadAndInstallApk(
                                context = this@MainActivity,
                                downloadUrl = updateInfo.downloadUrl,
                            )
                            Toast.makeText(
                                this@MainActivity,
                                "Downloading v${updateInfo.latestVersion}…",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton(getString(R.string.update_later), null)
                    .show()
            }
        }
    }

    private fun loadInitialHomeTracks() {
        lifecycleScope.launch {
            setLoadingState(true)
            val loadedTracks = withContext(Dispatchers.IO) {
                val combined = linkedMapOf<String, TrackItem>()

                runCatching {
                    val browsePage = innerTube.browse(
                        client = YouTubeClient.WEB,
                        browseId = "FEmusic_home",
                    )
                    browsePage.sections.forEach { section ->
                        section.items.forEach { item ->
                            item.toTrackItemOrNull()?.let { track ->
                                combined.putIfAbsent(track.videoId, track)
                            }
                        }
                        section.carousels.forEach { carousel ->
                            carousel.items.forEach { item ->
                                item.toTrackItemOrNull()?.let { track ->
                                    combined.putIfAbsent(track.videoId, track)
                                }
                            }
                        }
                    }
                }

                if (combined.size < 12) {
                    runCatching {
                        val searchResult = innerTube.search(
                            query = "Bollywood Trending Songs",
                            client = YouTubeClient.WEB,
                        )
                        searchResult.items.forEach { item ->
                            item.toTrackItemOrNull()?.let { track ->
                                combined.putIfAbsent(track.videoId, track)
                            }
                        }
                    }
                }

                combined.values.toList()
            }

            homeTracks = loadedTracks
            setLoadingState(false)
            if (etSearch.text.isNullOrBlank()) {
                tvSectionLabel.text = getString(R.string.home_header)
                showTracks(loadedTracks)
            }
        }
    }

    private fun triggerSearch(query: String, immediate: Boolean) {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            if (!immediate) {
                delay(420L)
            }
            tvSectionLabel.text = getString(R.string.search_results_header)
            setLoadingState(true)

            val results = withContext(Dispatchers.IO) {
                runCatching {
                    val response = innerTube.search(
                        query = query,
                        client = YouTubeClient.WEB,
                    )
                    val unique = linkedMapOf<String, TrackItem>()
                    response.items.forEach { item ->
                        item.toTrackItemOrNull()?.let { track ->
                            unique.putIfAbsent(track.videoId, track)
                        }
                    }
                    unique.values.toList()
                }.getOrDefault(emptyList())
            }

            setLoadingState(false)
            showTracks(results)
        }
    }

    private fun showTracks(tracks: List<TrackItem>) {
        songAdapter.submitList(tracks)
        tvEmptyState.visibility = if (tracks.isEmpty()) View.VISIBLE else View.GONE
        rvSongs.visibility = if (tracks.isEmpty()) View.INVISIBLE else View.VISIBLE
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            layoutLoading.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
        } else {
            layoutLoading.visibility = View.GONE
        }
    }

    private fun playTrackAtQueueIndex(index: Int) {
        if (index !in playbackQueue.indices) return
        currentQueueIndex = index
        val track = playbackQueue[index]

        cardPlayerBar.visibility = View.VISIBLE
        tvPlayerTitle.text = track.title
        tvPlayerArtist.text = track.artist
        tvCurrentTime.text = "0:00"
        tvTotalTime.text = if (track.duration != "--:--") track.duration else "0:00"
        seekBar.progress = 0

        ivPlayerThumb.load(track.thumbnail) {
            crossfade(true)
            placeholder(R.drawable.ic_music_note_gold)
            error(R.drawable.ic_music_note_gold)
        }

        songAdapter.setPlayingVideoId(track.videoId)
        exoPlayer?.stop()
        setPlayerBuffering(true)

        streamResolveJob?.cancel()
        streamResolveJob = lifecycleScope.launch {
            val streamUrl = withContext(Dispatchers.IO) {
                resolveStreamUrlWithFallback(track.videoId)
            }

            if (streamUrl.isNullOrBlank()) {
                setPlayerBuffering(false)
                Toast.makeText(
                    this@MainActivity,
                    "Unable to load stream for ${track.title}",
                    Toast.LENGTH_SHORT
                ).show()
                if (playbackQueue.size > 1 && index + 1 < playbackQueue.size) {
                    playTrackAtQueueIndex(index + 1)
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
        for (client in FALLBACK_CLIENTS) {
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

    private fun playNextInQueue(autoAdvance: Boolean) {
        if (playbackQueue.isEmpty()) return
        val nextIndex = currentQueueIndex + 1
        if (nextIndex in playbackQueue.indices) {
            playTrackAtQueueIndex(nextIndex)
        } else if (!autoAdvance && playbackQueue.isNotEmpty()) {
            playTrackAtQueueIndex(0)
        } else if (autoAdvance && playbackQueue.isNotEmpty()) {
            playTrackAtQueueIndex(0)
        }
    }

    private fun playPreviousInQueue() {
        if (playbackQueue.isEmpty()) return
        val player = exoPlayer
        if (player != null && player.currentPosition > 4_000L) {
            player.seekTo(0L)
            return
        }
        val prevIndex = if (currentQueueIndex > 0) currentQueueIndex - 1 else playbackQueue.lastIndex
        playTrackAtQueueIndex(prevIndex)
    }

    private fun setPlayerBuffering(buffering: Boolean) {
        if (buffering) {
            pbPlayerBuffering.visibility = View.VISIBLE
            btnPlayPause.visibility = View.INVISIBLE
        } else {
            pbPlayerBuffering.visibility = View.GONE
            btnPlayPause.visibility = View.VISIBLE
            updatePlayPauseIcon(exoPlayer?.isPlaying == true)
        }
    }

    private fun updatePlayPauseIcon(isPlaying: Boolean) {
        btnPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_pause_black else R.drawable.ic_play_black
        )
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        currentFocus?.let { view ->
            imm?.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    override fun onDestroy() {
        searchJob?.cancel()
        streamResolveJob?.cancel()
        progressUpdateJob?.cancel()
        exoPlayer?.release()
        exoPlayer = null
        runCatching { httpClient.close() }
        super.onDestroy()
    }
}
