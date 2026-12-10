package com.metrolist.innertube

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.RelativeCornerSize
import com.google.android.material.shape.ShapeAppearanceModel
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
    private lateinit var homeFeedAdapter: HomeFeedAdapter
    private lateinit var homeArtistsAdapter: ArtistAvatarAdapter
    private lateinit var searchAdapter: SongAdapter
    private lateinit var libraryTrackAdapter: SongAdapter
    private lateinit var libraryArtistsAdapter: ArtistAvatarAdapter

    private var featuredTrack: TrackItem? = null
    private var homeTracks: List<TrackItem> = emptyList()
    private var homeArtists: List<ArtistProfile> = emptyList()
    private val artistBrowseIds = mutableMapOf<String, String>()
    private var searchJob: Job? = null
    private val groupTracksCache = mutableMapOf<String, List<TrackItem>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MusicPlayerController.initialize(this)

        bindViews()
        configureUnifiedHomeFeedContainer()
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

    /**
     * Keeps cardFeatured and rvHomeArtists VISIBLE; rvPickedForYou hosts Picked for you and group sections.
     */
    private fun configureUnifiedHomeFeedContainer() {
        cardFeatured.visibility = View.VISIBLE
        rvHomeArtists.visibility = View.VISIBLE
    }

    private fun setupAdapters() {
        homeFeedAdapter = HomeFeedAdapter(
            onFeaturedPlay = { track, sectionTracks ->
                val queue = buildList {
                    add(track)
                    addAll(sectionTracks.filterNot { it.videoId == track.videoId })
                }
                MusicPlayerController.playQueue(queue, 0, sectionIndex = 0)
            },
            onSongPlay = { tracks, position, sectionIndex ->
                if (tracks.isNotEmpty() && position in tracks.indices) {
                    MusicPlayerController.playQueue(tracks, position, sectionIndex = sectionIndex)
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
            onOpenArtistClick = { artistName, thumb, anchor ->
                ArtistDetailActivity.launch(this, artistName, thumb, anchor)
            },
            onResolveGroupTracks = { group, onLoaded ->
                resolveTracksForGroup(group, onLoaded)
            },
        )
        rvPickedForYou.layoutManager = LinearLayoutManager(this)
        rvPickedForYou.adapter = homeFeedAdapter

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

    private fun resolveTracksForGroup(
        group: HomeGroupItem,
        onLoaded: (List<TrackItem>) -> Unit,
    ) {
        if (group.tracks.isNotEmpty()) {
            onLoaded(group.tracks)
            return
        }
        val cacheKey = group.id
        groupTracksCache[cacheKey]?.let { cached ->
            onLoaded(cached)
            return
        }
        lifecycleScope.launch {
            try {
                val query = listOfNotNull(
                    group.title.takeIf { it.isNotBlank() },
                    group.subtitle?.takeIf { it.isNotBlank() && !it.equals(group.title, ignoreCase = true) },
                ).joinToString(" ")
                val fetched = withContext(Dispatchers.IO) {
                    val unique = linkedMapOf<String, TrackItem>()
                    val targetBrowseId = group.browseId?.takeIf { it.isNotBlank() }
                    if (targetBrowseId != null) {
                        runCatching {
                            val browseResp = InnerTube.instance.browse(
                                client = YouTubeClient.WEB_REMIX,
                                browseId = targetBrowseId,
                            )
                            browseResp.sections.forEach { sec ->
                                sec.items.forEach { item ->
                                    item.toTrackItemOrNull()?.let { track ->
                                        unique.putIfAbsent(track.videoId, track)
                                    }
                                }
                                sec.carousels.forEach { carousel ->
                                    carousel.items.forEach { item ->
                                        item.toTrackItemOrNull()?.let { track ->
                                            unique.putIfAbsent(track.videoId, track)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (unique.isEmpty()) {
                        val searchResp = InnerTube.instance.search(
                            query = query.ifBlank { group.title },
                            client = YouTubeClient.WEB_REMIX,
                        )
                        searchResp.items.forEach { item ->
                            item.toTrackItemOrNull()?.let { track ->
                                unique.putIfAbsent(track.videoId, track)
                            }
                        }
                    }
                    unique.values.take(10)
                }
                val resolved = if (fetched.isNotEmpty()) {
                    fetched
                } else {
                    homeTracks.filter {
                        it.artist.contains(group.title, ignoreCase = true) ||
                            it.title.contains(group.title, ignoreCase = true)
                    }.ifEmpty { homeTracks.take(6) }
                }
                groupTracksCache[cacheKey] = resolved
                onLoaded(resolved)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("MainActivity", "Failed to expand group '${group.title}'", e)
                val fallback = homeTracks.take(6)
                onLoaded(fallback)
            }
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
                MusicPlayerController.playQueue(queue, 0, sectionIndex = 0)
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
        val artists = homeArtists.ifEmpty { deriveArtistsFromTracks(homeTracks) }
        tvLibraryDetailTitle.text = getString(R.string.lib_artists)
        rvLibraryDetail.layoutManager = GridLayoutManager(this, 3)
        rvLibraryDetail.adapter = libraryArtistsAdapter
        libraryArtistsAdapter.submitList(artists)
        tvLibraryDetailEmpty.visibility = if (artists.isEmpty()) View.VISIBLE else View.GONE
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
                homeFeedAdapter.setPlayingVideoId(activeId)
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

    private data class ParsedHomeData(
        val allTracks: List<TrackItem>,
        val feedItems: List<HomeFeedItem>,
        val trackSections: List<List<TrackItem>>,
        val carouselArtists: List<ArtistProfile>,
        val extractedArtistBrowseIds: Map<String, String>,
    )

    private fun loadHomeContent() {
        lifecycleScope.launch {
            layoutHomeLoading.visibility = View.VISIBLE
            var activeEndpoint = "browse(FEmusic_home)"
            try {
                val parsed = withContext(Dispatchers.IO) {
                    activeEndpoint = "browse(FEmusic_home)"
                    val browsePage = InnerTube.instance.browse(
                        client = YouTubeClient.WEB_REMIX,
                        browseId = "FEmusic_home",
                    )

                    val allTracksMap = linkedMapOf<String, TrackItem>()
                    val rawSectionEntries = mutableListOf<Triple<String, List<Item>, List<TrackItem>>>()
                    val carouselArtistProfilesMap = linkedMapOf<String, ArtistProfile>()
                    val extractedBrowseIds = linkedMapOf<String, String>()
                    var artistShapeIndex = 0

                    browsePage.sections.forEachIndexed { idx, section ->
                        val sectionHeader = section.title?.trim()?.takeIf { it.isNotEmpty() }
                            ?: section.carousels.firstOrNull()?.title?.trim()?.takeIf { it.isNotEmpty() }
                            ?: if (idx == 0) "Picked for you" else "Recommended #${idx + 1}"

                        val carouselItems = section.carousels.flatMap { it.items }
                        val rawItems = buildList {
                            addAll(section.items)
                            addAll(carouselItems)
                        }

                        // Fix 1 & Fix 5: Extract artist avatar, name, and browseId from musicCarouselShelfRenderer -> musicTwoRowItemRenderer
                        // Strictly take UC ID from browseEndpoint.browseId (never watchEndpoint)
                        carouselItems.filter { it.isTwoRowItem }.forEach { twoRowItem ->
                            val cleanName = twoRowItem.title.trim()
                            val browseId = twoRowItem.browseId?.trim()?.takeIf { it.isNotEmpty() }
                            val avatarUrl = upgradeThumbnailUrl(twoRowItem.thumbnail)
                            if (cleanName.isNotEmpty() && browseId != null) {
                                val isUcArtist = browseId.startsWith("UC")
                                val key = cleanName.lowercase()
                                if (isUcArtist) {
                                    extractedBrowseIds[key] = browseId
                                    if (!carouselArtistProfilesMap.containsKey(key)) {
                                        carouselArtistProfilesMap[key] = ArtistProfile(
                                            name = cleanName,
                                            avatarUrl = avatarUrl,
                                            shapeType = artistShapeIndex % 3,
                                        )
                                        artistShapeIndex++
                                    }
                                } else {
                                    extractedBrowseIds.putIfAbsent(key, browseId)
                                }
                            }
                        }

                        val sectionTracks = linkedMapOf<String, TrackItem>()
                        rawItems.forEach { item ->
                            item.toTrackItemOrNull()?.let { track ->
                                sectionTracks.putIfAbsent(track.videoId, track)
                                allTracksMap.putIfAbsent(track.videoId, track)
                            }
                        }

                        if (rawItems.isNotEmpty()) {
                            rawSectionEntries.add(Triple(sectionHeader, rawItems, sectionTracks.values.toList()))
                        }
                    }

                    if (allTracksMap.size < 14) {
                        activeEndpoint = "search(home_fallback)"
                        val searchResult = InnerTube.instance.search(
                            query = "Arijit Singh The Weeknd Atif Aslam trending songs",
                            client = YouTubeClient.WEB_REMIX,
                        )
                        val fallbackTracks = mutableListOf<TrackItem>()
                        searchResult.items.forEach { item ->
                            item.toTrackItemOrNull()?.let { track ->
                                if (allTracksMap.putIfAbsent(track.videoId, track) == null) {
                                    fallbackTracks.add(track)
                                }
                            }
                        }
                        if (fallbackTracks.isNotEmpty()) {
                            rawSectionEntries.add(Triple("Trending Now", emptyList(), fallbackTracks))
                        }
                    }

                    val allTracks = allTracksMap.values.toList()
                    val feedItems = mutableListOf<HomeFeedItem>()
                    val trackSections = mutableListOf<List<TrackItem>>()
                    val twoRowArtistProfilesList = carouselArtistProfilesMap.values.toList()

                    // Fix 2: Do NOT duplicate Featured card inside HomeFeedAdapter — cardFeatured in XML stays VISIBLE.
                    // HomeFeedAdapter renders Picked for you and browse group sections.
                    rawSectionEntries.forEachIndexed { idx, (headerTitle, rawItems, sectionTracks) ->
                        val lowerTitle = headerTitle.lowercase()
                        val twoRowItems = rawItems.filter { it.isTwoRowItem }
                        val ucTwoRowItems = twoRowItems.filter { it.browseId?.startsWith("UC") == true }
                        val isArtistHeader = ucTwoRowItems.isNotEmpty() ||
                            lowerTitle.contains("artist") ||
                            lowerTitle.contains("singer") ||
                            lowerTitle.contains("inspired by") ||
                            lowerTitle.contains("similar to")
                        val isAlbumHeader = lowerTitle.contains("album") ||
                            lowerTitle.contains("playlist") ||
                            lowerTitle.contains("mix") ||
                            lowerTitle.contains("radio") ||
                            lowerTitle.contains("release") ||
                            lowerTitle.contains("chart") ||
                            lowerTitle.contains("mood") ||
                            lowerTitle.contains("discover") ||
                            lowerTitle.contains("community") ||
                            lowerTitle.contains("take it easy") ||
                            (lowerTitle.contains("quick picks") && idx > 0)

                        val nonVideoGroupItems = rawItems.filter { it.videoId.isNullOrBlank() && it.title.isNotBlank() }

                        if (isArtistHeader) {
                            val groups = buildArtistGroups(
                                rawItems = rawItems,
                                sectionTracks = sectionTracks,
                                allTracks = allTracks,
                                extractedArtistProfiles = twoRowArtistProfilesList,
                            )
                            if (groups.isNotEmpty()) {
                                feedItems.add(
                                    HomeFeedItem.ArtistCarousel(
                                        sectionTitle = headerTitle,
                                        artists = groups,
                                    )
                                )
                            }
                        } else if (isAlbumHeader || (nonVideoGroupItems.size >= 2 && sectionTracks.size < nonVideoGroupItems.size)) {
                            val groups = buildAlbumGroups(
                                rawItems = rawItems,
                                sectionTracks = sectionTracks,
                                sectionHeader = headerTitle,
                                extractedArtistProfiles = twoRowArtistProfilesList,
                            )
                            if (groups.isNotEmpty()) {
                                feedItems.add(
                                    HomeFeedItem.AlbumGrid(
                                        sectionTitle = headerTitle,
                                        albums = groups,
                                    )
                                )
                            }
                            if (sectionTracks.isNotEmpty()) {
                                trackSections.add(sectionTracks)
                            }
                        } else if (sectionTracks.isNotEmpty()) {
                            val sectionIdx = trackSections.size
                            trackSections.add(sectionTracks)
                            feedItems.add(
                                HomeFeedItem.SongRowSection(
                                    sectionTitle = headerTitle,
                                    tracks = sectionTracks,
                                    sectionIndex = sectionIdx,
                                )
                            )
                        } else if (nonVideoGroupItems.isNotEmpty()) {
                            val groups = buildAlbumGroups(
                                rawItems = nonVideoGroupItems,
                                sectionTracks = emptyList(),
                                sectionHeader = headerTitle,
                                extractedArtistProfiles = twoRowArtistProfilesList,
                            )
                            if (groups.isNotEmpty()) {
                                feedItems.add(
                                    HomeFeedItem.AlbumGrid(
                                        sectionTitle = headerTitle,
                                        albums = groups,
                                    )
                                )
                            }
                        }
                    }

                    ParsedHomeData(
                        allTracks = allTracks,
                        feedItems = feedItems,
                        trackSections = trackSections.ifEmpty { if (allTracks.isNotEmpty()) listOf(allTracks) else emptyList() },
                        carouselArtists = twoRowArtistProfilesList,
                        extractedArtistBrowseIds = extractedBrowseIds,
                    )
                }

                if (parsed.extractedArtistBrowseIds.isNotEmpty()) {
                    artistBrowseIds.putAll(parsed.extractedArtistBrowseIds)
                }

                if (parsed.allTracks.isNotEmpty()) {
                    homeTracks = parsed.allTracks
                    bindFeaturedTrack(parsed.allTracks.first())
                    homeFeedAdapter.submitFeed(parsed.feedItems)

                    // Populate visible rvHomeArtists carousel: prefer UC browseEndpoint musicTwoRowItemRenderer artists, else derived artists
                    val resolvedArtists = if (parsed.carouselArtists.isNotEmpty()) {
                        parsed.carouselArtists
                    } else {
                        deriveArtistsFromTracks(parsed.allTracks)
                    }
                    if (resolvedArtists.isNotEmpty()) {
                        homeArtists = resolvedArtists
                        homeArtistsAdapter.submitList(homeArtists)
                    }

                    MusicPlayerController.updateHomeCache(
                        tracks = homeTracks,
                        artists = homeArtists,
                        sections = parsed.trackSections,
                    )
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

    private fun buildArtistGroups(
        rawItems: List<Item>,
        sectionTracks: List<TrackItem>,
        allTracks: List<TrackItem>,
        extractedArtistProfiles: List<ArtistProfile>,
    ): List<HomeGroupItem> {
        val map = linkedMapOf<String, HomeGroupItem>()
        val sectionTwoRowArtists = mutableListOf<ArtistProfile>()
        var shapeIdx = 0

        rawItems.filter { it.isTwoRowItem }.forEach { item ->
            val cleanName = item.title.trim()
            val ucBrowseId = item.browseId?.trim()?.takeIf { it.startsWith("UC") }
            val anyBrowseId = item.browseId?.trim()?.takeIf { it.isNotEmpty() }
            val avatar = upgradeThumbnailUrl(item.thumbnail)
            if (cleanName.isNotEmpty() && !cleanName.equals("YouTube Music", ignoreCase = true)) {
                val profile = ArtistProfile(
                    name = cleanName,
                    avatarUrl = avatar,
                    shapeType = shapeIdx % 3,
                )
                shapeIdx++
                sectionTwoRowArtists.add(profile)

                val key = cleanName.lowercase()
                if (!map.containsKey(key)) {
                    val matchingTracks = (sectionTracks + allTracks)
                        .distinctBy { it.videoId }
                        .filter { it.artist.contains(cleanName, ignoreCase = true) }
                    map[key] = HomeGroupItem(
                        id = "artist_${ucBrowseId ?: key}",
                        title = cleanName,
                        subtitle = item.artist?.takeIf { it.isNotBlank() } ?: "Artist",
                        artworkUrl = avatar ?: matchingTracks.firstOrNull()?.thumbnail,
                        tracks = matchingTracks,
                        isArtist = true,
                        browseId = ucBrowseId ?: anyBrowseId,
                        artistProfiles = listOf(profile),
                    )
                }
            }
        }

        // Fix 5: Attach extracted artistProfiles list to HomeGroupItem only if non-empty
        val profilesToAttach = sectionTwoRowArtists.ifEmpty { extractedArtistProfiles }
        if (profilesToAttach.isNotEmpty() && map.isNotEmpty()) {
            map.keys.toList().forEach { key ->
                val existing = map[key] ?: return@forEach
                map[key] = existing.copy(artistProfiles = profilesToAttach)
            }
        }

        if (map.isEmpty()) {
            sectionTracks.forEach { track ->
                val name = extractPrimaryArtistName(track.artist)
                val key = name.lowercase()
                if (name != "YouTube Music" && !map.containsKey(key)) {
                    val matching = allTracks.filter { it.artist.contains(name, ignoreCase = true) }
                    map[key] = HomeGroupItem(
                        id = "artist_$key",
                        title = name,
                        subtitle = "${matching.size} songs",
                        artworkUrl = track.thumbnail,
                        tracks = matching,
                        isArtist = true,
                        browseId = artistBrowseIds[key],
                        artistProfiles = if (profilesToAttach.isNotEmpty()) profilesToAttach else emptyList(),
                    )
                }
            }
        }
        return map.values.take(12)
    }

    private fun buildAlbumGroups(
        rawItems: List<Item>,
        sectionTracks: List<TrackItem>,
        sectionHeader: String,
        extractedArtistProfiles: List<ArtistProfile>,
    ): List<HomeGroupItem> {
        val groups = mutableListOf<HomeGroupItem>()
        val seen = mutableSetOf<String>()

        // Extract any musicTwoRowItemRenderer profiles in this carousel shelf
        val twoRowProfiles = mutableListOf<ArtistProfile>()
        rawItems.filter { it.isTwoRowItem }.forEachIndexed { idx, item ->
            val cleanTitle = item.title.trim()
            val avatar = upgradeThumbnailUrl(item.thumbnail)
            val browseId = item.browseId?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanTitle.isNotEmpty() && browseId != null) {
                twoRowProfiles.add(
                    ArtistProfile(
                        name = cleanTitle,
                        avatarUrl = avatar,
                        shapeType = idx % 3,
                    )
                )
            }
        }
        val profilesToFill = twoRowProfiles.ifEmpty { extractedArtistProfiles }

        rawItems.forEachIndexed { idx, item ->
            val cleanTitle = item.title.trim()
            if (cleanTitle.isNotEmpty() && seen.add(cleanTitle.lowercase())) {
                val directTrack = item.toTrackItemOrNull()
                val related = buildList {
                    if (directTrack != null) add(directTrack)
                    val primary = extractPrimaryArtistName(item.artist.orEmpty())
                    sectionTracks.forEach { t ->
                        if (t.videoId != directTrack?.videoId &&
                            (t.artist.contains(primary, ignoreCase = true) || t.title.contains(cleanTitle, ignoreCase = true))
                        ) {
                            add(t)
                        }
                    }
                }.distinctBy { it.videoId }

                groups.add(
                    HomeGroupItem(
                        id = "album_${sectionHeader.lowercase()}_${idx}_${cleanTitle.lowercase()}",
                        title = cleanTitle,
                        subtitle = item.artist?.takeIf { it.isNotBlank() } ?: sectionHeader,
                        artworkUrl = upgradeThumbnailUrl(item.thumbnail),
                        tracks = related,
                        isArtist = false,
                        browseId = item.browseId?.trim()?.takeIf { it.isNotEmpty() },
                        artistProfiles = if (profilesToFill.isNotEmpty()) profilesToFill else emptyList(),
                    )
                )
            }
        }
        return groups.take(8)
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
            val updateInfo = try {
                UpdateChecker.checkForUpdate(
                    owner = "santoshkumarvvv",
                    repo = "music-engine",
                    currentSavedVersion = currentVersion,
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("MainActivity", "Update check failed for v$currentVersion", e)
                null
            }

            if (updateInfo != null && !isFinishing && !isDestroyed) {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(getString(R.string.update_title))
                    .setMessage("Version v${updateInfo.latestVersion} is available (current v$currentVersion). Download and install now?")
                    .setPositiveButton(getString(R.string.update_install)) { _, _ ->
                        try {
                            UpdateChecker.downloadAndInstallApk(
                                context = this@MainActivity,
                                downloadUrl = updateInfo.downloadUrl,
                            )
                            Toast.makeText(
                                this@MainActivity,
                                "Downloading v${updateInfo.latestVersion}…",
                                Toast.LENGTH_SHORT
                            ).show()
                        } catch (e: Exception) {
                            Log.e("MainActivity", "APK download/install trigger failed", e)
                            Toast.makeText(
                                this@MainActivity,
                                "Update download failed: ${e.message}",
                                Toast.LENGTH_LONG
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

// =========================================================================
// Multi-ViewHolder Home Feed Models & Adapter
// ViewHolder Types: FEATURED, SONG_ROW, ARTIST_CAROUSEL, ALBUM_GRID
// =========================================================================

private data class HomeGroupItem(
    val id: String,
    val title: String,
    val subtitle: String?,
    val artworkUrl: String?,
    val tracks: List<TrackItem>,
    val isArtist: Boolean,
    val browseId: String? = null,
    val artistProfiles: List<ArtistProfile> = emptyList(),
)

private sealed class HomeFeedItem {
    data class Featured(
        val sectionTitle: String,
        val track: TrackItem,
        val sectionTracks: List<TrackItem>,
    ) : HomeFeedItem()

    data class SongRowSection(
        val sectionTitle: String,
        val tracks: List<TrackItem>,
        val sectionIndex: Int,
    ) : HomeFeedItem()

    data class ArtistCarousel(
        val sectionTitle: String,
        val artists: List<HomeGroupItem>,
    ) : HomeFeedItem()

    data class AlbumGrid(
        val sectionTitle: String,
        val albums: List<HomeGroupItem>,
    ) : HomeFeedItem()
}

private class HomeFeedAdapter(
    private val onFeaturedPlay: (track: TrackItem, sectionTracks: List<TrackItem>) -> Unit,
    private val onSongPlay: (tracks: List<TrackItem>, position: Int, sectionIndex: Int) -> Unit,
    private val onPlayNextClick: (track: TrackItem) -> Unit,
    private val onToggleStarClick: (track: TrackItem) -> Unit,
    private val onOpenArtistClick: (artistName: String, thumbnail: String?, anchorView: View) -> Unit,
    private val onResolveGroupTracks: (group: HomeGroupItem, onLoaded: (List<TrackItem>) -> Unit) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_FEATURED = 1
        const val VIEW_TYPE_SONG_ROW = 2
        const val VIEW_TYPE_ARTIST_CAROUSEL = 3
        const val VIEW_TYPE_ALBUM_GRID = 4
    }

    private val feedItems = mutableListOf<HomeFeedItem>()
    private var playingVideoId: String? = null
    private val expandedGroupBySection = mutableMapOf<Int, HomeGroupItem?>()
    private val expandedTracksByGroupId = mutableMapOf<String, List<TrackItem>>()
    private val loadingGroupIds = mutableSetOf<String>()

    fun submitFeed(items: List<HomeFeedItem>) {
        feedItems.clear()
        feedItems.addAll(items)
        expandedGroupBySection.clear()
        notifyDataSetChanged()
    }

    fun setPlayingVideoId(videoId: String?) {
        if (playingVideoId == videoId) return
        playingVideoId = videoId
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (feedItems[position]) {
        is HomeFeedItem.Featured -> VIEW_TYPE_FEATURED
        is HomeFeedItem.SongRowSection -> VIEW_TYPE_SONG_ROW
        is HomeFeedItem.ArtistCarousel -> VIEW_TYPE_ARTIST_CAROUSEL
        is HomeFeedItem.AlbumGrid -> VIEW_TYPE_ALBUM_GRID
    }

    override fun getItemCount(): Int = feedItems.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val ctx = parent.context
        return when (viewType) {
            VIEW_TYPE_FEATURED -> FeaturedViewHolder(buildFeaturedSectionView(ctx))
            VIEW_TYPE_SONG_ROW -> SongRowSectionViewHolder(buildSongRowSectionView(ctx))
            VIEW_TYPE_ARTIST_CAROUSEL -> ArtistCarouselViewHolder(buildExpandableCarouselSectionView(ctx))
            VIEW_TYPE_ALBUM_GRID -> AlbumGridViewHolder(buildExpandableGridSectionView(ctx))
            else -> throw IllegalArgumentException("Unknown HomeFeed viewType: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = feedItems[position]) {
            is HomeFeedItem.Featured -> (holder as FeaturedViewHolder).bind(item)
            is HomeFeedItem.SongRowSection -> (holder as SongRowSectionViewHolder).bind(item)
            is HomeFeedItem.ArtistCarousel -> (holder as ArtistCarouselViewHolder).bind(item, position)
            is HomeFeedItem.AlbumGrid -> (holder as AlbumGridViewHolder).bind(item, position)
        }
    }

    // ---------------- ViewHolder 1: FEATURED ----------------

    private inner class FeaturedViewHolder(root: View) : RecyclerView.ViewHolder(root) {
        private val tvSectionTitle: TextView = root.findViewWithTag("sectionTitle")
        private val card: MaterialCardView = root.findViewWithTag("featuredCard")
        private val ivBanner: ImageView = root.findViewWithTag("featuredBanner")
        private val badgeLayout: View = root.findViewWithTag("featuredBadge")
        private val ivArtistLogo: ShapeableImageView = root.findViewWithTag("featuredArtistLogo")
        private val tvArtistName: TextView = root.findViewWithTag("featuredArtistName")
        private val tvTitle: TextView = root.findViewWithTag("featuredTitle")
        private val btnPlay: ImageButton = root.findViewWithTag("featuredPlayBtn")

        fun bind(item: HomeFeedItem.Featured) {
            val track = item.track
            val artistName = extractPrimaryArtistName(track.artist)
            tvSectionTitle.text = item.sectionTitle
            tvTitle.text = track.title
            tvArtistName.text = artistName
            ivBanner.load(track.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }
            ivArtistLogo.load(track.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }
            val triggerPlay = { onFeaturedPlay(track, item.sectionTracks) }
            card.setOnClickListener { triggerPlay() }
            btnPlay.setOnClickListener { triggerPlay() }
            badgeLayout.setOnClickListener {
                onOpenArtistClick(artistName, track.thumbnail, ivArtistLogo)
            }
        }
    }

    // ---------------- ViewHolder 2: SONG_ROW ----------------

    private inner class SongRowSectionViewHolder(root: View) : RecyclerView.ViewHolder(root) {
        private val tvSectionTitle: TextView = root.findViewWithTag("sectionTitle")
        private val rowsContainer: LinearLayout = root.findViewWithTag("songRowsContainer")

        fun bind(item: HomeFeedItem.SongRowSection) {
            tvSectionTitle.text = item.sectionTitle
            rowsContainer.removeAllViews()
            val inflater = LayoutInflater.from(itemView.context)
            item.tracks.forEachIndexed { idx, track ->
                val row = inflater.inflate(R.layout.item_song_card, rowsContainer, false)
                bindSongRowView(row, track, item.tracks, idx, item.sectionIndex)
                rowsContainer.addView(row)
            }
        }
    }

    // ---------------- ViewHolder 3: ARTIST_CAROUSEL ----------------

    private inner class ArtistCarouselViewHolder(root: View) : RecyclerView.ViewHolder(root) {
        private val tvSectionTitle: TextView = root.findViewWithTag("sectionTitle")
        private val rvCarousel: RecyclerView = root.findViewWithTag("horizontalCarousel")
        private val expandedCard: MaterialCardView = root.findViewWithTag("expandedSongsCard")
        private val tvExpandedTitle: TextView = root.findViewWithTag("expandedGroupTitle")
        private val btnExpandedArtistPage: TextView = root.findViewWithTag("btnOpenArtistPage")
        private val pbExpandedLoading: ProgressBar = root.findViewWithTag("expandedLoading")
        private val expandedRowsContainer: LinearLayout = root.findViewWithTag("expandedRowsContainer")

        fun bind(item: HomeFeedItem.ArtistCarousel, sectionPosition: Int) {
            tvSectionTitle.text = item.sectionTitle
            val activeGroup = expandedGroupBySection[sectionPosition]

            if (rvCarousel.layoutManager == null) {
                rvCarousel.layoutManager =
                    LinearLayoutManager(itemView.context, LinearLayoutManager.HORIZONTAL, false)
            }
            rvCarousel.adapter = CircularArtistGroupAdapter(
                groups = item.artists,
                selectedGroupId = activeGroup?.id,
                onGroupTap = { tapped -> toggleExpandGroup(sectionPosition, tapped) },
            )

            bindExpandedGroupPanel(
                expandedCard = expandedCard,
                tvExpandedTitle = tvExpandedTitle,
                btnAction = btnExpandedArtistPage,
                pbLoading = pbExpandedLoading,
                rowsContainer = expandedRowsContainer,
                activeGroup = activeGroup,
                showArtistPageButton = true,
            )
        }
    }

    // ---------------- ViewHolder 4: ALBUM_GRID ----------------

    private inner class AlbumGridViewHolder(root: View) : RecyclerView.ViewHolder(root) {
        private val tvSectionTitle: TextView = root.findViewWithTag("sectionTitle")
        private val rvGrid: RecyclerView = root.findViewWithTag("albumGridRecycler")
        private val expandedCard: MaterialCardView = root.findViewWithTag("expandedSongsCard")
        private val tvExpandedTitle: TextView = root.findViewWithTag("expandedGroupTitle")
        private val btnExpandedAction: TextView = root.findViewWithTag("btnOpenArtistPage")
        private val pbExpandedLoading: ProgressBar = root.findViewWithTag("expandedLoading")
        private val expandedRowsContainer: LinearLayout = root.findViewWithTag("expandedRowsContainer")

        fun bind(item: HomeFeedItem.AlbumGrid, sectionPosition: Int) {
            tvSectionTitle.text = item.sectionTitle
            val activeGroup = expandedGroupBySection[sectionPosition]

            if (rvGrid.layoutManager == null) {
                rvGrid.layoutManager = GridLayoutManager(itemView.context, 2)
            }
            rvGrid.adapter = AlbumCardGridAdapter(
                groups = item.albums,
                selectedGroupId = activeGroup?.id,
                onGroupTap = { tapped -> toggleExpandGroup(sectionPosition, tapped) },
            )

            bindExpandedGroupPanel(
                expandedCard = expandedCard,
                tvExpandedTitle = tvExpandedTitle,
                btnAction = btnExpandedAction,
                pbLoading = pbExpandedLoading,
                rowsContainer = expandedRowsContainer,
                activeGroup = activeGroup,
                showArtistPageButton = false,
            )
        }
    }

    private fun toggleExpandGroup(sectionPosition: Int, tapped: HomeGroupItem) {
        val current = expandedGroupBySection[sectionPosition]
        if (current?.id == tapped.id) {
            expandedGroupBySection[sectionPosition] = null
            notifyItemChanged(sectionPosition)
            return
        }
        expandedGroupBySection[sectionPosition] = tapped
        val knownTracks = expandedTracksByGroupId[tapped.id] ?: tapped.tracks
        if (knownTracks.isNotEmpty()) {
            expandedTracksByGroupId[tapped.id] = knownTracks
            notifyItemChanged(sectionPosition)
        } else {
            loadingGroupIds.add(tapped.id)
            notifyItemChanged(sectionPosition)
            onResolveGroupTracks(tapped) { resolved ->
                loadingGroupIds.remove(tapped.id)
                expandedTracksByGroupId[tapped.id] = resolved
                notifyItemChanged(sectionPosition)
            }
        }
    }

    private fun bindExpandedGroupPanel(
        expandedCard: MaterialCardView,
        tvExpandedTitle: TextView,
        btnAction: TextView,
        pbLoading: ProgressBar,
        rowsContainer: LinearLayout,
        activeGroup: HomeGroupItem?,
        showArtistPageButton: Boolean,
    ) {
        if (activeGroup == null) {
            expandedCard.visibility = View.GONE
            return
        }
        expandedCard.visibility = View.VISIBLE
        tvExpandedTitle.text = activeGroup.title

        if (showArtistPageButton) {
            btnAction.visibility = View.VISIBLE
            btnAction.text = "Open Artist →"
            btnAction.setOnClickListener {
                onOpenArtistClick(activeGroup.title, activeGroup.artworkUrl, expandedCard)
            }
        } else {
            btnAction.visibility = View.VISIBLE
            btnAction.text = "Play All"
            btnAction.setOnClickListener {
                val tracks = expandedTracksByGroupId[activeGroup.id] ?: activeGroup.tracks
                if (tracks.isNotEmpty()) {
                    onSongPlay(tracks, 0, -1)
                }
            }
        }

        val isLoading = loadingGroupIds.contains(activeGroup.id)
        pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE

        rowsContainer.removeAllViews()
        val tracks = expandedTracksByGroupId[activeGroup.id] ?: activeGroup.tracks
        if (!isLoading && tracks.isNotEmpty()) {
            val inflater = LayoutInflater.from(expandedCard.context)
            tracks.forEachIndexed { idx, track ->
                val row = inflater.inflate(R.layout.item_song_card, rowsContainer, false)
                bindSongRowView(row, track, tracks, idx, -1)
                rowsContainer.addView(row)
            }
        }
    }

    private fun bindSongRowView(
        row: View,
        track: TrackItem,
        queue: List<TrackItem>,
        position: Int,
        sectionIndex: Int,
    ) {
        val ctx = row.context
        val root = row.findViewById<View>(R.id.rowSongRoot)
        val ivThumb = row.findViewById<ImageView>(R.id.ivThumbnail)
        val tvTitle = row.findViewById<TextView>(R.id.tvTitle)
        val tvArtist = row.findViewById<TextView>(R.id.tvArtist)
        val btnMenu = row.findViewById<ImageButton>(R.id.btnSongMenu)

        tvTitle.text = track.title
        tvArtist.text = if (track.duration != "--:--") {
            "${track.artist} • ${track.duration}"
        } else {
            track.artist
        }
        ivThumb.load(track.thumbnail) {
            crossfade(true)
            placeholder(R.drawable.ic_music_note_gold)
            error(R.drawable.ic_music_note_gold)
        }
        val isPlaying = track.videoId == playingVideoId
        tvTitle.setTextColor(
            ContextCompat.getColor(ctx, if (isPlaying) R.color.gold_bright else R.color.text_primary)
        )

        root.setOnClickListener {
            onSongPlay(queue, position, sectionIndex)
        }
        btnMenu.setOnClickListener { anchor ->
            val popup = PopupMenu(ctx, anchor)
            val isStarred = MusicPlayerController.isTrackStarred(track.videoId)
            popup.menu.add(0, 1, 0, "Play now")
            popup.menu.add(0, 2, 1, "Play next")
            popup.menu.add(0, 3, 2, if (isStarred) "Remove from Starred" else "Add to Starred")
            popup.menu.add(0, 4, 3, "Go to artist")
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    1 -> {
                        onSongPlay(queue, position, sectionIndex)
                        true
                    }
                    2 -> {
                        onPlayNextClick(track)
                        true
                    }
                    3 -> {
                        onToggleStarClick(track)
                        true
                    }
                    4 -> {
                        onOpenArtistClick(extractPrimaryArtistName(track.artist), track.thumbnail, ivThumb)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    // ---------------- Nested Adapters for Carousel & Album Grid ----------------

    private class CircularArtistGroupAdapter(
        private val groups: List<HomeGroupItem>,
        private val selectedGroupId: String?,
        private val onGroupTap: (HomeGroupItem) -> Unit,
    ) : RecyclerView.Adapter<CircularArtistGroupAdapter.VH>() {

        class VH(
            root: LinearLayout,
            val avatar: ShapeableImageView,
            val title: TextView,
        ) : RecyclerView.ViewHolder(root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val ctx = parent.context
            val d = ctx.resources.displayMetrics.density
            val root = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = RecyclerView.LayoutParams((104 * d).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = (12 * d).toInt()
                }
                setPadding((4 * d).toInt(), (4 * d).toInt(), (4 * d).toInt(), (4 * d).toInt())
                isClickable = true
                isFocusable = true
            }
            val avatar = ShapeableImageView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams((84 * d).toInt(), (84 * d).toInt())
                scaleType = ImageView.ScaleType.CENTER_CROP
                shapeAppearanceModel = ShapeAppearanceModel.builder()
                    .setAllCorners(CornerFamily.ROUNDED, 0f)
                    .setAllCornerSizes(RelativeCornerSize(0.5f))
                    .build()
                setBackgroundColor(ContextCompat.getColor(ctx, R.color.surface_card))
            }
            val title = TextView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (8 * d).toInt()
                }
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                textSize = 12.5f
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                setTypeface(null, Typeface.BOLD)
            }
            root.addView(avatar)
            root.addView(title)
            return VH(root, avatar, title)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val ctx = holder.itemView.context
            val d = ctx.resources.displayMetrics.density
            val group = groups[position]
            val isSelected = group.id == selectedGroupId
            holder.title.text = group.title
            holder.title.setTextColor(
                ContextCompat.getColor(ctx, if (isSelected) R.color.gold_bright else R.color.text_primary)
            )
            holder.avatar.strokeWidth = if (isSelected) 2.5f * d else 1f * d
            holder.avatar.strokeColor = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, if (isSelected) R.color.gold_primary else R.color.border_subtle)
            )
            holder.avatar.load(group.artworkUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }
            holder.itemView.setOnClickListener { onGroupTap(group) }
        }

        override fun getItemCount(): Int = groups.size
    }

    private class AlbumCardGridAdapter(
        private val groups: List<HomeGroupItem>,
        private val selectedGroupId: String?,
        private val onGroupTap: (HomeGroupItem) -> Unit,
    ) : RecyclerView.Adapter<AlbumCardGridAdapter.VH>() {

        class VH(
            val card: MaterialCardView,
            val artwork: ShapeableImageView,
            val title: TextView,
            val subtitle: TextView,
        ) : RecyclerView.ViewHolder(card)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val ctx = parent.context
            val d = ctx.resources.displayMetrics.density
            val card = MaterialCardView(ctx).apply {
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins((6 * d).toInt(), (6 * d).toInt(), (6 * d).toInt(), (6 * d).toInt())
                }
                radius = 16f * d
                cardElevation = 2f * d
                setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface_card))
                strokeWidth = (1 * d).toInt()
                strokeColor = ContextCompat.getColor(ctx, R.color.border_subtle)
                isClickable = true
                isFocusable = true
            }
            val inner = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((10 * d).toInt(), (10 * d).toInt(), (10 * d).toInt(), (12 * d).toInt())
            }
            val artwork = ShapeableImageView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (124 * d).toInt()
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
                shapeAppearanceModel = ShapeAppearanceModel.builder()
                    .setAllCorners(CornerFamily.ROUNDED, 12f * d)
                    .build()
                setBackgroundColor(ContextCompat.getColor(ctx, R.color.bg_gradient_top))
            }
            val title = TextView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (10 * d).toInt()
                }
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                textSize = 14f
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                setTypeface(null, Typeface.BOLD)
            }
            val subtitle = TextView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (3 * d).toInt()
                }
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                textSize = 12f
                setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            }
            inner.addView(artwork)
            inner.addView(title)
            inner.addView(subtitle)
            card.addView(inner)
            return VH(card, artwork, title, subtitle)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val ctx = holder.itemView.context
            val d = ctx.resources.displayMetrics.density
            val group = groups[position]
            val isSelected = group.id == selectedGroupId
            holder.title.text = group.title
            holder.subtitle.text = group.subtitle ?: "Tap to view tracks"
            holder.title.setTextColor(
                ContextCompat.getColor(ctx, if (isSelected) R.color.gold_bright else R.color.text_primary)
            )
            holder.card.strokeWidth = if (isSelected) (2 * d).toInt() else (1 * d).toInt()
            holder.card.strokeColor = ContextCompat.getColor(
                ctx,
                if (isSelected) R.color.gold_primary else R.color.border_subtle
            )
            holder.artwork.load(group.artworkUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }
            holder.card.setOnClickListener { onGroupTap(group) }
        }

        override fun getItemCount(): Int = groups.size
    }

    // ---------------- Programmatic Section View Builders ----------------

    private fun buildSectionHeader(ctx: Context): TextView {
        val d = ctx.resources.displayMetrics.density
        return TextView(ctx).apply {
            tag = "sectionTitle"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins((16 * d).toInt(), (20 * d).toInt(), (16 * d).toInt(), (10 * d).toInt())
            }
            textSize = 20f
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
    }

    private fun buildFeaturedSectionView(ctx: Context): View {
        val d = ctx.resources.displayMetrics.density
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(buildSectionHeader(ctx))

        val card = MaterialCardView(ctx).apply {
            tag = "featuredCard"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (224 * d).toInt()
            ).apply {
                marginStart = (16 * d).toInt()
                marginEnd = (16 * d).toInt()
            }
            radius = 20f * d
            cardElevation = 6f * d
            setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface_card))
            strokeColor = ContextCompat.getColor(ctx, R.color.border_subtle)
            strokeWidth = (1 * d).toInt()
            isClickable = true
            isFocusable = true
        }

        val frame = FrameLayout(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val ivBanner = ImageView(ctx).apply {
            tag = "featuredBanner"
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(R.drawable.ic_music_note_gold)
        }
        val scrim = View(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundResource(R.drawable.bg_featured_scrim)
        }

        val badge = LinearLayout(ctx).apply {
            tag = "featuredBadge"
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START
            ).apply {
                setMargins((14 * d).toInt(), (14 * d).toInt(), (14 * d).toInt(), (14 * d).toInt())
            }
            setBackgroundResource(R.drawable.bg_artist_chip_badge)
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding((6 * d).toInt(), (4 * d).toInt(), (12 * d).toInt(), (4 * d).toInt())
            isClickable = true
            isFocusable = true
        }
        val ivArtistLogo = ShapeableImageView(ctx).apply {
            tag = "featuredArtistLogo"
            layoutParams = LinearLayout.LayoutParams((28 * d).toInt(), (28 * d).toInt())
            scaleType = ImageView.ScaleType.CENTER_CROP
            shapeAppearanceModel = ShapeAppearanceModel.builder()
                .setAllCorners(CornerFamily.ROUNDED, 0f)
                .setAllCornerSizes(RelativeCornerSize(0.5f))
                .build()
            setImageResource(R.drawable.ic_music_note_gold)
        }
        val tvArtistName = TextView(ctx).apply {
            tag = "featuredArtistName"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (8 * d).toInt()
            }
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            textSize = 12.5f
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            setTypeface(null, Typeface.BOLD)
        }
        badge.addView(ivArtistLogo)
        badge.addView(tvArtistName)

        val bottomRow = LinearLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
            gravity = Gravity.BOTTOM or Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding((16 * d).toInt(), (16 * d).toInt(), (16 * d).toInt(), (16 * d).toInt())
        }
        val tvTitle = TextView(ctx).apply {
            tag = "featuredTitle"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = (12 * d).toInt()
            }
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            setShadowLayer(8f, 0f, 2f, Color.parseColor("#CC000000"))
            textSize = 24f
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
        }
        val btnPlay = ImageButton(ctx).apply {
            tag = "featuredPlayBtn"
            layoutParams = LinearLayout.LayoutParams((48 * d).toInt(), (48 * d).toInt())
            setBackgroundResource(R.drawable.bg_circle_gold)
            setPadding((10 * d).toInt(), (10 * d).toInt(), (10 * d).toInt(), (10 * d).toInt())
            setImageResource(R.drawable.ic_play_black)
        }
        bottomRow.addView(tvTitle)
        bottomRow.addView(btnPlay)

        frame.addView(ivBanner)
        frame.addView(scrim)
        frame.addView(badge)
        frame.addView(bottomRow)
        card.addView(frame)
        container.addView(card)
        return container
    }

    private fun buildSongRowSectionView(ctx: Context): View {
        val d = ctx.resources.displayMetrics.density
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(buildSectionHeader(ctx))

        val card = MaterialCardView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (16 * d).toInt()
                marginEnd = (16 * d).toInt()
            }
            radius = 18f * d
            cardElevation = 2f * d
            setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface_card))
            strokeColor = ContextCompat.getColor(ctx, R.color.border_subtle)
            strokeWidth = (1 * d).toInt()
        }

        val rowsContainer = LinearLayout(ctx).apply {
            tag = "songRowsContainer"
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, (4 * d).toInt(), 0, (4 * d).toInt())
        }
        card.addView(rowsContainer)
        container.addView(card)
        return container
    }

    private fun buildExpandableCarouselSectionView(ctx: Context): View {
        val d = ctx.resources.displayMetrics.density
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(buildSectionHeader(ctx))

        val rvCarousel = RecyclerView(ctx).apply {
            tag = "horizontalCarousel"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            clipToPadding = false
            setPadding((16 * d).toInt(), 0, (16 * d).toInt(), (4 * d).toInt())
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        container.addView(rvCarousel)
        container.addView(buildExpandedSongsPanel(ctx))
        return container
    }

    private fun buildExpandableGridSectionView(ctx: Context): View {
        val d = ctx.resources.displayMetrics.density
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(buildSectionHeader(ctx))

        val rvGrid = RecyclerView(ctx).apply {
            tag = "albumGridRecycler"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (10 * d).toInt()
                marginEnd = (10 * d).toInt()
            }
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        container.addView(rvGrid)
        container.addView(buildExpandedSongsPanel(ctx))
        return container
    }

    private fun buildExpandedSongsPanel(ctx: Context): MaterialCardView {
        val d = ctx.resources.displayMetrics.density
        val expandedCard = MaterialCardView(ctx).apply {
            tag = "expandedSongsCard"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins((16 * d).toInt(), (10 * d).toInt(), (16 * d).toInt(), (4 * d).toInt())
            }
            radius = 18f * d
            cardElevation = 4f * d
            setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface_card_active))
            strokeColor = ContextCompat.getColor(ctx, R.color.gold_dim)
            strokeWidth = (1 * d).toInt()
            visibility = View.GONE
        }

        val inner = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, (10 * d).toInt(), 0, (8 * d).toInt())
        }

        val headerBar = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding((16 * d).toInt(), (4 * d).toInt(), (16 * d).toInt(), (8 * d).toInt())
        }
        val tvGroupTitle = TextView(ctx).apply {
            tag = "expandedGroupTitle"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 15.5f
            setTextColor(ContextCompat.getColor(ctx, R.color.gold_bright))
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        val btnAction = TextView(ctx).apply {
            tag = "btnOpenArtistPage"
            textSize = 12.5f
            setTextColor(ContextCompat.getColor(ctx, R.color.gold_primary))
            setTypeface(null, Typeface.BOLD)
            setPadding((8 * d).toInt(), (6 * d).toInt(), (4 * d).toInt(), (6 * d).toInt())
            isClickable = true
            isFocusable = true
        }
        headerBar.addView(tvGroupTitle)
        headerBar.addView(btnAction)

        val pbLoading = ProgressBar(ctx).apply {
            tag = "expandedLoading"
            layoutParams = LinearLayout.LayoutParams((28 * d).toInt(), (28 * d).toInt()).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = (8 * d).toInt()
                bottomMargin = (8 * d).toInt()
            }
            indeterminateTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.gold_primary))
            visibility = View.GONE
        }

        val rowsContainer = LinearLayout(ctx).apply {
            tag = "expandedRowsContainer"
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        inner.addView(headerBar)
        inner.addView(pbLoading)
        inner.addView(rowsContainer)
        expandedCard.addView(inner)
        return expandedCard
    }
}
