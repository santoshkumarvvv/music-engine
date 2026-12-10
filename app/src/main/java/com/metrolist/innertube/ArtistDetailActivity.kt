package com.metrolist.innertube

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ArtistDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ARTIST_NAME = "extra_artist_name"
        const val EXTRA_ARTIST_AVATAR = "extra_artist_avatar"
        const val TRANSITION_NAME_AVATAR = "artist_avatar_transition"

        fun launch(
            activity: Activity,
            artistName: String,
            avatarUrl: String?,
            sharedAvatarView: View,
        ) {
            sharedAvatarView.transitionName = TRANSITION_NAME_AVATAR
            val intent = Intent(activity, ArtistDetailActivity::class.java).apply {
                putExtra(EXTRA_ARTIST_NAME, artistName)
                putExtra(EXTRA_ARTIST_AVATAR, avatarUrl)
            }
            val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                activity,
                sharedAvatarView,
                TRANSITION_NAME_AVATAR,
            )
            activity.startActivity(intent, options.toBundle())
        }
    }

    private lateinit var ivArtistBlurBg: ImageView
    private lateinit var ivArtistHeroAvatar: ShapeableImageView
    private lateinit var tvArtistDetailName: TextView
    private lateinit var btnArtistBack: ImageButton
    private lateinit var btnArtistStar: ImageButton
    private lateinit var btnArtistPlayAll: ImageButton

    private lateinit var cardLatestRelease: View
    private lateinit var ivLatestReleaseThumb: ShapeableImageView
    private lateinit var tvLatestReleaseTitle: TextView
    private lateinit var tvLatestReleaseYear: TextView

    private lateinit var pbArtistLoading: ProgressBar
    private lateinit var rvArtistMostPlayed: RecyclerView
    private lateinit var rvArtistRelatedCarousel: RecyclerView

    private lateinit var mostPlayedAdapter: SongAdapter
    private lateinit var relatedArtistsAdapter: ArtistAvatarAdapter

    private var artistName: String = "Artist"
    private var artistAvatarUrl: String? = null
    private var artistTracks: List<TrackItem> = emptyList()
    private var transitionStarted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportPostponeEnterTransition()
        setContentView(R.layout.activity_artist_detail)

        MusicPlayerController.initialize(this)

        artistName = intent.getStringExtra(EXTRA_ARTIST_NAME)?.takeIf { it.isNotBlank() } ?: "Artist"
        artistAvatarUrl = intent.getStringExtra(EXTRA_ARTIST_AVATAR)

        bindViews()
        setupAdapters()
        setupHeader()
        MiniPlayerBinder(findViewById(android.R.id.content), this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                supportFinishAfterTransition()
            }
        })

        observePlayerAndStarState()
        loadArtistData()

        lifecycleScope.launch {
            delay(280L)
            startTransitionSafely()
        }
    }

    private fun startTransitionSafely() {
        if (!transitionStarted) {
            transitionStarted = true
            supportStartPostponedEnterTransition()
        }
    }

    private fun bindViews() {
        ivArtistBlurBg = findViewById(R.id.ivArtistBlurBg)
        ivArtistHeroAvatar = findViewById(R.id.ivArtistHeroAvatar)
        tvArtistDetailName = findViewById(R.id.tvArtistDetailName)
        btnArtistBack = findViewById(R.id.btnArtistBack)
        btnArtistStar = findViewById(R.id.btnArtistStar)
        btnArtistPlayAll = findViewById(R.id.btnArtistPlayAll)

        cardLatestRelease = findViewById(R.id.cardLatestRelease)
        ivLatestReleaseThumb = findViewById(R.id.ivLatestReleaseThumb)
        tvLatestReleaseTitle = findViewById(R.id.tvLatestReleaseTitle)
        tvLatestReleaseYear = findViewById(R.id.tvLatestReleaseYear)

        pbArtistLoading = findViewById(R.id.pbArtistLoading)
        rvArtistMostPlayed = findViewById(R.id.rvArtistMostPlayed)
        rvArtistRelatedCarousel = findViewById(R.id.rvArtistRelatedCarousel)
    }

    private fun setupHeader() {
        ivArtistHeroAvatar.transitionName = TRANSITION_NAME_AVATAR
        tvArtistDetailName.text = artistName

        ivArtistHeroAvatar.load(artistAvatarUrl) {
            allowHardware(false)
            placeholder(R.drawable.ic_music_note_gold)
            error(R.drawable.ic_music_note_gold)
            listener(
                onSuccess = { _, _ -> startTransitionSafely() },
                onError = { _, _ -> startTransitionSafely() },
            )
        }

        ivArtistBlurBg.load(artistAvatarUrl) {
            crossfade(true)
            transformations(BlurTransformation(radius = 20, downscale = 6))
            error(R.drawable.bg_main_gradient)
        }

        ivLatestReleaseThumb.load(artistAvatarUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_music_note_gold)
            error(R.drawable.ic_music_note_gold)
        }
        tvLatestReleaseTitle.text = "$artistName — Essentials"
        tvLatestReleaseYear.text = "2025"

        btnArtistBack.setOnClickListener {
            supportFinishAfterTransition()
        }

        btnArtistStar.setOnClickListener {
            val starred = MusicPlayerController.toggleStarArtist(artistName)
            Toast.makeText(
                this,
                if (starred) "Added $artistName to Starred" else "Removed $artistName from Starred",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnArtistPlayAll.setOnClickListener {
            if (artistTracks.isNotEmpty()) {
                MusicPlayerController.playQueue(artistTracks, 0)
            } else {
                Toast.makeText(this, "Loading tracks for $artistName…", Toast.LENGTH_SHORT).show()
            }
        }

        cardLatestRelease.setOnClickListener {
            if (artistTracks.isNotEmpty()) {
                MusicPlayerController.playQueue(artistTracks, 0)
            }
        }
    }

    private fun setupAdapters() {
        mostPlayedAdapter = SongAdapter(
            onSongClick = { position, _ ->
                val list = mostPlayedAdapter.getItems()
                if (list.isNotEmpty()) {
                    MusicPlayerController.playQueue(list, position)
                }
            },
            onPlayNextClick = { track ->
                MusicPlayerController.enqueuePlayNext(track)
                Toast.makeText(this, "Playing next: ${track.title}", Toast.LENGTH_SHORT).show()
            },
            onToggleStarClick = { track ->
                val starred = MusicPlayerController.toggleStarTrack(track)
                Toast.makeText(
                    this,
                    if (starred) "Added to Starred" else "Removed from Starred",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onOpenArtistClick = { name, thumb, anchor ->
                if (!name.equals(artistName, ignoreCase = true)) {
                    launch(this, name, thumb, anchor)
                }
            },
        )
        rvArtistMostPlayed.layoutManager = LinearLayoutManager(this)
        rvArtistMostPlayed.adapter = mostPlayedAdapter

        relatedArtistsAdapter = ArtistAvatarAdapter(forceCircular = true) { artist, avatarView ->
            if (!artist.name.equals(artistName, ignoreCase = true)) {
                launch(this, artist.name, artist.avatarUrl, avatarView)
            }
        }
        rvArtistRelatedCarousel.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvArtistRelatedCarousel.adapter = relatedArtistsAdapter
    }

    private fun observePlayerAndStarState() {
        lifecycleScope.launch {
            MusicPlayerController.playerState.collect { state ->
                mostPlayedAdapter.setPlayingVideoId(state.currentTrack?.videoId)
            }
        }
        lifecycleScope.launch {
            MusicPlayerController.starredArtists.collect { starredSet ->
                val isStarred = starredSet.any { it.equals(artistName, ignoreCase = true) }
                btnArtistStar.setImageResource(
                    if (isStarred) R.drawable.ic_star_filled_gold else R.drawable.ic_star_outline
                )
            }
        }
    }

    private fun loadArtistData() {
        lifecycleScope.launch {
            pbArtistLoading.visibility = View.VISIBLE
            val fetchedTracks = withContext(Dispatchers.IO) {
                runCatching {
                    val result = MusicPlayerController.innerTube.search(
                        query = "$artistName songs",
                        client = YouTubeClient.WEB_REMIX,
                    )
                    val unique = linkedMapOf<String, TrackItem>()
                    result.items.forEach { item ->
                        item.toTrackItemOrNull()?.let { track ->
                            unique.putIfAbsent(track.videoId, track)
                        }
                    }
                    unique.values.toList()
                }.getOrDefault(emptyList())
            }

            pbArtistLoading.visibility = View.GONE
            artistTracks = if (fetchedTracks.isNotEmpty()) {
                fetchedTracks
            } else {
                MusicPlayerController.cachedHomeTracks.value.filter {
                    it.artist.contains(artistName, ignoreCase = true)
                }.ifEmpty { MusicPlayerController.cachedHomeTracks.value.take(8) }
            }

            mostPlayedAdapter.submitList(artistTracks.take(10))

            artistTracks.firstOrNull()?.let { latest ->
                tvLatestReleaseTitle.text = latest.title
                tvLatestReleaseYear.text = latest.year ?: "2025"
                val cover = latest.thumbnail ?: artistAvatarUrl
                ivLatestReleaseThumb.load(cover) {
                    crossfade(true)
                    placeholder(R.drawable.ic_music_note_gold)
                    error(R.drawable.ic_music_note_gold)
                }
                if (artistAvatarUrl.isNullOrBlank() && !latest.thumbnail.isNullOrBlank()) {
                    artistAvatarUrl = latest.thumbnail
                    ivArtistHeroAvatar.load(artistAvatarUrl)
                    ivArtistBlurBg.load(artistAvatarUrl) {
                        crossfade(true)
                        transformations(BlurTransformation(radius = 20, downscale = 6))
                    }
                }
            }

            val related = buildRelatedArtists(artistTracks)
            relatedArtistsAdapter.submitList(related)
        }
    }

    private fun buildRelatedArtists(tracks: List<TrackItem>): List<ArtistProfile> {
        val map = linkedMapOf<String, ArtistProfile>()
        MusicPlayerController.cachedArtists.value.forEach { artist ->
            if (!artist.name.equals(artistName, ignoreCase = true)) {
                map.putIfAbsent(artist.name.lowercase(), artist.copy(shapeType = ArtistProfile.SHAPE_CIRCLE))
            }
        }
        tracks.forEach { track ->
            val primary = extractPrimaryArtistName(track.artist)
            if (!primary.equals(artistName, ignoreCase = true) && primary != "YouTube Music") {
                map.putIfAbsent(
                    primary.lowercase(),
                    ArtistProfile(
                        name = primary,
                        avatarUrl = track.thumbnail,
                        shapeType = ArtistProfile.SHAPE_CIRCLE,
                    )
                )
            }
        }
        return map.values.toList()
    }
}
