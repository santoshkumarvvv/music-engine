package com.metrolist.innertube

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private enum class MainTab { HOME, LIBRARY, SEARCH }

    private var activeTab: MainTab = MainTab.HOME

    // Screen containers
    private lateinit var viewHome: View
    private lateinit var viewLibrary: View
    private lateinit var viewSearch: View

    // Home views
    private lateinit var btnProfile: ImageButton
    private lateinit var layoutHomeLoading: View
    private lateinit var cardFeatured: MaterialCardView
    private lateinit var ivFeaturedBanner: ImageView
    private lateinit var layoutFeaturedArtistBadge: View
    private lateinit var ivFeaturedArtistLogo: ShapeableImageView
    private lateinit var tvFeaturedArtistName: TextView
    private lateinit var tvFeaturedTitle: TextView
    private lateinit var btnFeaturedPlay: ImageButton
    private lateinit var rvPickedForYou: RecyclerView
    private lateinit var rvHomeArtists: RecyclerView

    // Library views
    private lateinit var btnLibraryMenu: ImageButton
    private lateinit var rowLibPlaylists: View
    private lateinit var rowLibAlbums: View
    private lateinit var rowLibArtists: View
    private lateinit var rowLibAllTracks: View
    private lateinit var cardStarredContainer: View
    private lateinit var ivStarredCardBg: ImageView
    private lateinit var tvStarredCount: TextView
    private lateinit var viewLibraryDetail: View
    private lateinit var btnLibraryDetailBack: ImageButton
    private lateinit var tvLibraryDetailTitle: TextView
    private lateinit var rvLibraryDetail: RecyclerView
    private lateinit var tvLibraryDetailEmpty: TextView

    // Search views
    private lateinit var etSearch: EditText
    private lateinit var btnClearSearch: ImageButton
    private lateinit var rvSearchResults: RecyclerView
    private lateinit var pbSearchLoading: ProgressBar
    private lateinit var tvSearchEmpty: TextView

    // Bottom Navigation views
    private lateinit var navTabHome: LinearLayout
    private lateinit var navTabLibrary: LinearLayout
    private lateinit var navTabSearch: LinearLayout
    private lateinit var ivNavHome: ImageView
    private lateinit var ivNavLibrary: ImageView
    private lateinit var ivNavSearch: ImageView
    private lateinit var tvNavHome: TextView
    private lateinit var tvNavLibrary: TextView
    private lateinit var tvNavSearch: TextView

    // Adapters
    private lateinit var pickedAdapter: SongAdapter
    private lateinit var homeArtistsAdapter: ArtistAvatarAdapter
    private lateinit var searchAdapter: SongAdapter
    private lateinit var libraryTrackAdapter: SongAdapter
    private lateinit var libraryArtistsAdapter: ArtistAvatarAdapter

    private var featuredTrack: TrackItem? = null
    private var homeTracks: List<TrackItem> = emptyList()
    private var homeArtists: List<ArtistProfile> = emptyList()
    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MusicPlayerController.initialize(this)

        bindViews()
        setupAdapters()
        setupHomeInteractions()
        setupLibraryInteractions()
        setupSearchInteractions()
        setupBottomNavigation()
        MiniPlayerBinder(findViewById(android.R.id.content), this)
        setupBackNavigation()

        observeSharedState()
        checkForAppUpdateOnStart(showUpToDateToast = false)
        loadHomeContent()
    }

    private fun bindViews() {
        viewHome = findViewById(R.id.viewHome)
        viewLibrary = findViewById(R.id.viewLibrary)
        viewSearch = findViewById(R.id.viewSearch)

        btnProfile = findViewById(R.id.btnProfile)
        layoutHomeLoading = findViewById(R.id.layoutHomeLoading)
        cardFeatured = findViewById(R.id.cardFeatured)
        ivFeaturedBanner = findViewById(R.id.ivFeaturedBanner)
        layoutFeaturedArtistBadge = findViewById(R.id.layoutFeaturedArtistBadge)
        ivFeaturedArtistLogo = findViewById(R.id.ivFeaturedArtistLogo)
        tvFeaturedArtistName = findViewById(R.id.tvFeaturedArtistName)
        tvFeaturedTitle = findViewById(R.id.tvFeaturedTitle)
        btnFeaturedPlay = findViewById(R.id.btnFeaturedPlay)
        rvPickedForYou = findViewById(R.id.rvPickedForYou)
        rvHomeArtists = findViewById(R.id.rvHomeArtists)

        btnLibraryMenu = findViewById(R.id.btnLibraryMenu)
        rowLibPlaylists = findViewById(R.id.rowLibPlaylists)
        rowLibAlbums = findViewById(R.id.rowLibAlbums)
        rowLibArtists = findViewById(R.id.rowLibArtists)
        rowLibAllTracks = findViewById(R.id.rowLibAllTracks)
        cardStarredContainer = findViewById(R.id.cardStarredContainer)
        ivStarredCardBg = findViewById(R.id.ivStarredCardBg)
        tvStarredCount = findViewById(R.id.tvStarredCount)
        viewLibraryDetail = findViewById(R.id.viewLibraryDetail)
        btnLibraryDetailBack = findViewById(R.id.btnLibraryDetailBack)
        tvLibraryDetailTitle = findViewById(R.id.tvLibraryDetailTitle)
        rvLibraryDetail = findViewById(R.id.rvLibraryDetail)
        tvLibraryDetailEmpty = findViewById(R.id.tvLibraryDetailEmpty)

        etSearch = findViewById(R.id.etSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        rvSearchResults = findViewById(R.id.rvSearchResults)
        pbSearchLoading = findViewById(R.id.pbSearchLoading)
        tvSearchEmpty = findViewById(R.id.tvSearchEmpty)

        navTabHome = findViewById(R.id.navTabHome)
        navTabLibrary = findViewById(R.id.navTabLibrary)
        navTabSearch = findViewById(R.id.navTabSearch)
        ivNavHome = findViewById(R.id.ivNavHome)
        ivNavLibrary = findViewById(R.id.ivNavLibrary)
        ivNavSearch = findViewById(R.id.ivNavSearch)
        tvNavHome = findViewById(R.id.tvNavHome)
        tvNavLibrary = findViewById(R.id.tvNavLibrary)
        tvNavSearch = findViewById(R.id.tvNavSearch)
    }


    private fun setupAdapters() {
        pickedAdapter = SongAdapter(
            onSongClick = { position, _ ->
                val list = pickedAdapter.getItems()
                if (list.isNotEmpty()) MusicPlayerController.playQueue(list, position)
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
            onOpenArtistClick = { artistName, thumb, anchor ->
                ArtistDetailActivity.launch(this, artistName, thumb, anchor)
            },
        )
        rvPickedForYou.layoutManager = LinearLayoutManager(this)
        rvPickedForYou.adapter = pickedAdapter

        homeArtistsAdapter = ArtistAvatarAdapter(forceCircular = false) { artist, avatarView ->
            ArtistDetailActivity.launch(this, artist.name, artist.avatarUrl, avatarView)
        }
        rvHomeArtists.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvHomeArtists.adapter = homeArtistsAdapter

        searchAdapter = SongAdapter(
            onSongClick = { position, _ ->
                val list = searchAdapter.getItems()
                if (list.isNotEmpty()) MusicPlayerController.playQueue(list, position)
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
            onOpenArtistClick = { artistName, thumb, anchor ->
                ArtistDetailActivity.launch(this, artistName, thumb, anchor)
            },
        )
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = searchAdapter

        libraryTrackAdapter = SongAdapter(
            onSongClick = { position, _ ->
                val list = libraryTrackAdapter.getItems()
                if (list.isNotEmpty()) MusicPlayerController.playQueue(list, position)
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
                if (tvLibraryDetailTitle.text == getString(R.string.lib_starred)) {
                    openLibraryTracks(getString(R.string.lib_starred), MusicPlayerController.starredTracks.value)
                }
            },
            onOpenArtistClick = { artistName, thumb, anchor ->
                ArtistDetailActivity.launch(this, artistName, thumb, anchor)
            },
        )

        libraryArtistsAdapter = ArtistAvatarAdapter(forceCircular = false) { artist, avatarView ->
            ArtistDetailActivity.launch(this, artist.name, artist.avatarUrl, avatarView)
        }
    }

    private fun setupHomeInteractions() {
        btnProfile.setOnClickListener {
            val version = getInstalledVersionName()
            val starredTracksCount = MusicPlayerController.starredTracks.value.size
            val starredArtistsCount = MusicPlayerController.starredArtists.value.size
            AlertDialog.Builder(this)
                .setTitle("InnerTube Music")
                .setMessage(
                    "Version: v$version\nStarred tracks: $starredTracksCount\nStarred artists: $starredArtistsCount"
                )
                .setPositiveButton("Check Update") { _, _ ->
                    checkForAppUpdateOnStart(showUpToDateToast = true)
                }
                .setNegativeButton("Close", null)
                .show()
        }

        val playFeatured = {
            val track = featuredTrack
            if (track != null) {
                val queue = buildList {
                    add(track)
                    addAll(homeTracks.filterNot { it.videoId == track.videoId })
                }
                MusicPlayerController.playQueue(queue, 0)
            }
        }
        cardFeatured.setOnClickListener { playFeatured() }
        btnFeaturedPlay.setOnClickListener { playFeatured() }

        layoutFeaturedArtistBadge.setOnClickListener {
            val track = featuredTrack ?: return@setOnClickListener
            val artistName = extractPrimaryArtistName(track.artist)
            ArtistDetailActivity.launch(this, artistName, track.thumbnail, ivFeaturedArtistLogo)
        }
    }

    private fun setupLibraryInteractions() {
        btnLibraryMenu.setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 1, 0, "Refresh library")
            popup.menu.add(0, 2, 1, "Check for updates")
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        loadHomeContent()
                        Toast.makeText(this, "Refreshing library…", Toast.LENGTH_SHORT).show()
                        true
                    }
                    2 -> {
                        checkForAppUpdateOnStart(showUpToDateToast = true)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        rowLibPlaylists.setOnClickListener {
            val combined = (MusicPlayerController.starredTracks.value + homeTracks)
                .distinctBy { it.videoId }
            openLibraryTracks(getString(R.string.lib_playlists), combined)
        }

        rowLibAlbums.setOnClickListener {
            val distinctAlbums = homeTracks.distinctBy { extractPrimaryArtistName(it.artist) }
            openLibraryTracks(getString(R.string.lib_albums), distinctAlbums)
        }

        rowLibArtists.setOnClickListener {
            openLibraryArtists()
        }

        rowLibAllTracks.setOnClickListener {
            val allTracks = (homeTracks + MusicPlayerController.starredTracks.value)
                .distinctBy { it.videoId }
            openLibraryTracks(getString(R.string.lib_all_tracks), allTracks)
        }

        cardStarredContainer.setOnClickListener {
            openLibraryTracks(getString(R.string.lib_starred), MusicPlayerController.starredTracks.value)
        }

        btnLibraryDetailBack.setOnClickListener {
            viewLibraryDetail.visibility = View.GONE
        }
    }

    private fun openLibraryTracks(title: String, tracks: List<TrackItem>) {
        tvLibraryDetailTitle.text = title
        rvLibraryDetail.layoutManager = LinearLayoutManager(this)
        rvLibraryDetail.adapter = libraryTrackAdapter
        libraryTrackAdapter.submitList(tracks)
        tvLibraryDetailEmpty.visibility = if (tracks.isEmpty()) View.VISIBLE else View.GONE
        viewLibraryDetail.visibility = View.VISIBLE
    }

    private fun openLibraryArtists() {
        tvLibraryDetailTitle.text = getString(R.string.lib_artists)
        val starredArtistProfiles = MusicPlayerController.starredArtists.value.mapIndexed { idx, name ->
            val match = homeArtists.firstOrNull { it.name.equals(name, ignoreCase = true) }
            match ?: ArtistProfile(name = name, avatarUrl = null, shapeType = idx % 3)
        }
        val combined = (starredArtistProfiles + homeArtists)
            .distinctBy { it.name.lowercase() }
        rvLibraryDetail.layoutManager =
            androidx.recyclerview.widget.GridLayoutManager(this, 3)
        rvLibraryDetail.adapter = libraryArtistsAdapter
        libraryArtistsAdapter.submitList(combined)
        tvLibraryDetailEmpty.visibility = if (combined.isEmpty()) View.VISIBLE else View.GONE
        viewLibraryDetail.visibility = View.VISIBLE
    }

    private fun setupSearchInteractions() {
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
                    pbSearchLoading.visibility = View.GONE
                    searchAdapter.submitList(emptyList())
                    tvSearchEmpty.visibility = View.VISIBLE
                    tvSearchEmpty.text = "Search any song, artist or album on YouTube Music"
                } else {
                    triggerSearch(query, immediate = false)
                }
            }
        })
    }

    private fun setupBottomNavigation() {
        navTabHome.setOnClickListener { selectTab(MainTab.HOME) }
        navTabLibrary.setOnClickListener { selectTab(MainTab.LIBRARY) }
        navTabSearch.setOnClickListener { selectTab(MainTab.SEARCH) }
        selectTab(MainTab.HOME)
    }

    private fun selectTab(tab: MainTab) {
        activeTab = tab
        if (tab != MainTab.SEARCH) {
            hideKeyboard()
        }
        if (tab != MainTab.LIBRARY) {
            viewLibraryDetail.visibility = View.GONE
        }

        viewHome.visibility = if (tab == MainTab.HOME) View.VISIBLE else View.GONE
        viewLibrary.visibility = if (tab == MainTab.LIBRARY) View.VISIBLE else View.GONE
        viewSearch.visibility = if (tab == MainTab.SEARCH) View.VISIBLE else View.GONE

        styleNavTab(navTabHome, ivNavHome, tvNavHome, tab == MainTab.HOME)
        styleNavTab(navTabLibrary, ivNavLibrary, tvNavLibrary, tab == MainTab.LIBRARY)
        styleNavTab(navTabSearch, ivNavSearch, tvNavSearch, tab == MainTab.SEARCH)
    }

    private fun styleNavTab(
        container: LinearLayout,
        icon: ImageView,
        label: TextView,
        isActive: Boolean,
    ) {
        val activeColor = ContextCompat.getColor(this, R.color.gold_primary)
        val whiteColor = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)

        if (isActive) {
            container.setBackgroundResource(R.drawable.bg_nav_pill_active)
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(activeColor))
            label.setTextColor(whiteColor)
            label.setTypeface(null, Typeface.BOLD)
        } else {
            container.background = null
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(inactiveColor))
            label.setTextColor(inactiveColor)
            label.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (activeTab == MainTab.LIBRARY && viewLibraryDetail.visibility == View.VISIBLE) {
                    viewLibraryDetail.visibility = View.GONE
                } else if (activeTab != MainTab.HOME) {
                    selectTab(MainTab.HOME)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun observeSharedState() {
        lifecycleScope.launch {
            MusicPlayerController.playerState.collect { state ->
                val activeId = state.currentTrack?.videoId
                pickedAdapter.setPlayingVideoId(activeId)
                searchAdapter.setPlayingVideoId(activeId)
                libraryTrackAdapter.setPlayingVideoId(activeId)
            }
        }

        lifecycleScope.launch {
            MusicPlayerController.starredTracks.collect { starredList ->
                val count = starredList.size
                tvStarredCount.text = if (count == 1) "1 track" else "$count tracks"
                val latestThumb = starredList.firstOrNull()?.thumbnail
                if (!latestThumb.isNullOrBlank()) {
                    ivStarredCardBg.load(latestThumb) {
                        crossfade(true)
                        transformations(BlurTransformation(radius = 16, downscale = 6))
                    }
                } else {
                    ivStarredCardBg.setImageDrawable(null)
                }
            }
        }
    }

    private fun loadHomeContent() {
        lifecycleScope.launch {
            layoutHomeLoading.visibility = View.VISIBLE
            var activeEndpoint = "browse(FEmusic_home)"
            try {
                val loadedTracks = withContext(Dispatchers.IO) {
                    val combined = linkedMapOf<String, TrackItem>()

                    activeEndpoint = "browse(FEmusic_home)"
                    val browsePage = InnerTube.instance.browse(
                        client = YouTubeClient.WEB_REMIX,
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

                    if (combined.size < 14) {
                        activeEndpoint = "search(home_fallback)"
                        val searchResult = InnerTube.instance.search(
                            query = "Arijit Singh The Weeknd Atif Aslam trending songs",
                            client = YouTubeClient.WEB_REMIX,
                        )
                        searchResult.items.forEach { item ->
                            item.toTrackItemOrNull()?.let { track ->
                                combined.putIfAbsent(track.videoId, track)
                            }
                        }
                    }

                    combined.values.toList()
                }

                if (loadedTracks.isNotEmpty()) {
                    homeTracks = loadedTracks
                    bindFeaturedTrack(loadedTracks.first())
                    val pickedList = loadedTracks.drop(1).take(10).ifEmpty { loadedTracks.take(10) }
                    pickedAdapter.submitList(pickedList)

                    homeArtists = deriveArtistsFromTracks(loadedTracks)
                    homeArtistsAdapter.submitList(homeArtists)
                    MusicPlayerController.updateHomeCache(homeTracks, homeArtists)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("MainActivity", "loadHomeContent failed at $activeEndpoint", e)
                Toast.makeText(
                    this@MainActivity,
                    "Load failed [$activeEndpoint]: ${e.message}",
                    Toast.LENGTH_LONG,
                ).show()
            } finally {
                layoutHomeLoading.visibility = View.GONE
            }
        }
    }

    private fun bindFeaturedTrack(track: TrackItem) {
        featuredTrack = track
        val artistName = extractPrimaryArtistName(track.artist)
        tvFeaturedTitle.text = track.title
        tvFeaturedArtistName.text = artistName

        ivFeaturedBanner.load(track.thumbnail) {
            crossfade(true)
            placeholder(R.drawable.ic_music_note_gold)
            error(R.drawable.ic_music_note_gold)
        }
        ivFeaturedArtistLogo.load(track.thumbnail) {
            crossfade(true)
            placeholder(R.drawable.ic_music_note_gold)
            error(R.drawable.ic_music_note_gold)
        }
    }

    private fun deriveArtistsFromTracks(tracks: List<TrackItem>): List<ArtistProfile> {
        val map = linkedMapOf<String, ArtistProfile>()
        var shapeIdx = 0
        tracks.forEach { track ->
            val name = extractPrimaryArtistName(track.artist)
            if (name != "YouTube Music" && !map.containsKey(name.lowercase())) {
                map[name.lowercase()] = ArtistProfile(
                    name = name,
                    avatarUrl = track.thumbnail,
                    shapeType = shapeIdx % 3,
                )
                shapeIdx++
            }
        }
        if (map.isEmpty()) {
            listOf("Arijit Singh", "The Weeknd", "Pritam", "Shreya Ghoshal", "A.R. Rahman")
                .forEachIndexed { idx, name ->
                    map[name.lowercase()] = ArtistProfile(
                        name = name,
                        avatarUrl = tracks.getOrNull(idx)?.thumbnail,
                        shapeType = idx % 3,
                    )
                }
        }
        return map.values.take(12)
    }

    private fun triggerSearch(query: String, immediate: Boolean) {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            if (!immediate) {
                delay(400L)
            }
            pbSearchLoading.visibility = View.VISIBLE
            tvSearchEmpty.visibility = View.GONE

            try {
                val results = withContext(Dispatchers.IO) {
                    val response = InnerTube.instance.search(
                        query = query,
                        client = YouTubeClient.WEB_REMIX,
                    )
                    val unique = linkedMapOf<String, TrackItem>()
                    response.items.forEach { item ->
                        item.toTrackItemOrNull()?.let { track ->
                            unique.putIfAbsent(track.videoId, track)
                        }
                    }
                    unique.values.toList()
                }

                searchAdapter.submitList(results)
                if (results.isEmpty()) {
                    tvSearchEmpty.text = getString(R.string.no_tracks_found)
                    tvSearchEmpty.visibility = View.VISIBLE
                } else {
                    tvSearchEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("MainActivity", "triggerSearch failed for query=$query", e)
                Toast.makeText(
                    this@MainActivity,
                    "Load failed [search]: ${e.message}",
                    Toast.LENGTH_LONG,
                ).show()
                searchAdapter.submitList(emptyList())
                tvSearchEmpty.text = getString(R.string.no_tracks_found)
                tvSearchEmpty.visibility = View.VISIBLE
            } finally {
                pbSearchLoading.visibility = View.GONE
            }
        }
    }

    private fun getInstalledVersionName(): String = runCatching {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
    }.getOrDefault("1.0.0")

    private fun checkForAppUpdateOnStart(showUpToDateToast: Boolean) {
        lifecycleScope.launch {
            val currentVersion = getInstalledVersionName()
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
                    .setMessage("Version v${updateInfo.latestVersion} is available. Download and install now?")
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
            } else if (showUpToDateToast) {
                Toast.makeText(this@MainActivity, "You are on the latest version (v$currentVersion)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        currentFocus?.let { view ->
            imm?.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}
