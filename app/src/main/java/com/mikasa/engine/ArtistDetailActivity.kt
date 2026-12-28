package com.mikasa.engine

import com.mikasa.music.R

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.imageview.ShapeableImageView
import com.metrolist.innertubex.pages.AlbumItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ArtistDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ARTIST_NAME = "extra_artist_name"
        const val EXTRA_ARTIST_AVATAR = "extra_artist_avatar"
        const val EXTRA_ARTIST_BROWSE_ID = "extra_artist_browse_id"
        const val TRANSITION_NAME_AVATAR = "artist_avatar_transition"

        fun launch(
            activity: Activity,
            artistName: String,
            avatarUrl: String?,
            sharedAvatarView: View,
            browseId: String? = null,
        ) {
            sharedAvatarView.transitionName = TRANSITION_NAME_AVATAR
            val intent = Intent(activity, ArtistDetailActivity::class.java).apply {
                putExtra(EXTRA_ARTIST_NAME, artistName)
                putExtra(EXTRA_ARTIST_AVATAR, avatarUrl)
                putExtra(EXTRA_ARTIST_BROWSE_ID, browseId)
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
    private var artistBrowseId: String? = null
    private var artistTracks: List<TrackItem> = emptyList()
    private var artistReleases: List<AlbumItem> = emptyList()
    private var transitionStarted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportPostponeEnterTransition()
        setContentView(R.layout.activity_artist_detail)

        MusicPlayerController.initialize(this)

        artistName = intent.getStringExtra(EXTRA_ARTIST_NAME)?.takeIf { it.isNotBlank() } ?: "Artist"
        artistAvatarUrl = intent.getStringExtra(EXTRA_ARTIST_AVATAR)
        artistBrowseId = intent.getStringExtra(EXTRA_ARTIST_BROWSE_ID)?.takeIf { it.isNotBlank() }

        bindViews()
        setupHeader()
        setupAdapters()
        MiniPlayerBinder(findViewById(android.R.id.content), this)
        observePlayerAndStarState()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                supportFinishAfterTransition()
            }
        })

        lifecycleScope.launch {
            delay(350L)
            startTransitionSafely()
        }

        loadArtistData()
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
        tvLatestReleaseTitle.text = "$artistName — Top Releases"
        tvLatestReleaseYear.text = "Album / Single"

        btnArtistBack.setOnClickListener {
            supportFinishAfterTransition()
        }

        btnArtistStar.setOnClickListener {
            val starred = MusicPlayerController.toggleStarArtist(artistName)
            Toast.makeText(
                this,
                if (starred) "Added $artistName to Starred" else "Removed $artistName from Starred",
                Toast.LENGTH_SHORT,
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
            if (artistReleases.size > 1) {
                showReleasesPickerDialog()
            } else if (artistReleases.size == 1) {
                playAlbumRelease(artistReleases.first())
            } else if (artistTracks.isNotEmpty()) {
                MusicPlayerController.playQueue(artistTracks, 0)
            }
        }
    }

    private fun showReleasesPickerDialog() {
        val labels = artistReleases.map { album ->
            val yr = album.year?.let { " ($it)" }.orEmpty()
            "${album.title}$yr"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("$artistName — Albums & Singles")
            .setItems(labels) { _, which ->
                artistReleases.getOrNull(which)?.let { playAlbumRelease(it) }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun playAlbumRelease(album: AlbumItem) {
        lifecycleScope.launch {
            Toast.makeText(this@ArtistDetailActivity, "Loading ${album.title}…", Toast.LENGTH_SHORT).show()
            val tracks = withContext(Dispatchers.IO) {
                runCatching {
                    InnerTubeEngine.albumTracks(album.id)
                }.getOrDefault(emptyList())
            }
            if (tracks.isNotEmpty()) {
                MusicPlayerController.playQueue(tracks, 0)
            } else if (artistTracks.isNotEmpty()) {
                MusicPlayerController.playQueue(artistTracks, 0)
            } else {
                Toast.makeText(this@ArtistDetailActivity, "No playable tracks in ${album.title}", Toast.LENGTH_SHORT).show()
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
                    Toast.LENGTH_SHORT,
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
                launch(this, artist.name, artist.avatarUrl, avatarView, artist.browseId)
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
            try {
                val artistPage = withContext(Dispatchers.IO) {
                    val targetBrowseId = artistBrowseId
                        ?: InnerTubeEngine.resolveArtistBrowseId(artistName)
                    artistBrowseId = targetBrowseId
                    if (!targetBrowseId.isNullOrBlank()) {
                        runCatching { InnerTubeEngine.artist(targetBrowseId) }.getOrNull()
                    } else {
                        null
                    }
                }

                if (artistPage != null) {
                    val pageAvatar = upgradeThumbnailUrl(artistPage.artist.thumbnail)
                    if (!pageAvatar.isNullOrBlank()) {
                        artistAvatarUrl = pageAvatar
                        ivArtistHeroAvatar.load(pageAvatar)
                        ivArtistBlurBg.load(pageAvatar) {
                            crossfade(true)
                            transformations(BlurTransformation(radius = 20, downscale = 6))
                        }
                    }

                    artistReleases = (artistPage.albums + artistPage.singles).distinctBy { it.id }

                    var tracks = artistPage.topTracks
                    if (tracks.isEmpty() && artistReleases.isNotEmpty()) {
                        tracks = withContext(Dispatchers.IO) {
                            runCatching { InnerTubeEngine.albumTracks(artistReleases.first().id) }
                                .getOrDefault(emptyList())
                        }
                    }
                    if (tracks.isEmpty()) {
                        tracks = withContext(Dispatchers.IO) {
                            runCatching { InnerTubeEngine.search("$artistName songs").tracks }
                                .getOrDefault(emptyList())
                        }
                    }

                    artistTracks = tracks
                    mostPlayedAdapter.submitList(artistTracks.take(15))

                    val latestAlbum = artistReleases.firstOrNull()
                    if (latestAlbum != null) {
                        val albumsCount = artistPage.albums.size
                        val singlesCount = artistPage.singles.size
                        tvLatestReleaseTitle.text = latestAlbum.title
                        val meta = buildList {
                            latestAlbum.year?.let { add(it.toString()) }
                            if (albumsCount > 0) add("$albumsCount albums")
                            if (singlesCount > 0) add("$singlesCount singles")
                        }.joinToString(" • ").ifBlank { "Tap to play release" }
                        tvLatestReleaseYear.text = meta
                        ivLatestReleaseThumb.load(upgradeThumbnailUrl(latestAlbum.thumbnail) ?: artistAvatarUrl) {
                            crossfade(true)
                            placeholder(R.drawable.ic_music_note_gold)
                            error(R.drawable.ic_music_note_gold)
                        }
                    } else {
                        bindFallbackLatestTrack(artistTracks.firstOrNull())
                    }

                    val related = artistPage.relatedArtists.ifEmpty { buildRelatedArtists(artistTracks) }
                    relatedArtistsAdapter.submitList(related)
                } else {
                    val fallbackTracks = withContext(Dispatchers.IO) {
                        runCatching { InnerTubeEngine.search("$artistName songs").tracks }
                            .getOrDefault(emptyList())
                    }
                    artistTracks = fallbackTracks.ifEmpty {
                        MusicPlayerController.cachedHomeTracks.value.filter {
                            it.artist.contains(artistName, ignoreCase = true)
                        }.ifEmpty { MusicPlayerController.cachedHomeTracks.value.take(8) }
                    }
                    mostPlayedAdapter.submitList(artistTracks.take(12))
                    bindFallbackLatestTrack(artistTracks.firstOrNull())
                    relatedArtistsAdapter.submitList(buildRelatedArtists(artistTracks))
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("ArtistDetailActivity", "loadArtistData failed for $artistName", e)
                Toast.makeText(
                    this@ArtistDetailActivity,
                    "Artist load failed: ${e.message}",
                    Toast.LENGTH_SHORT,
                ).show()
            } finally {
                pbArtistLoading.visibility = View.GONE
            }
        }
    }

    private fun bindFallbackLatestTrack(latest: TrackItem?) {
        if (latest == null) return
        tvLatestReleaseTitle.text = latest.title
        tvLatestReleaseYear.text = latest.year ?: "Top Track"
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
                        browseId = track.artistBrowseId,
                    )
                )
            }
        }
        return map.values.toList()
    }
}
