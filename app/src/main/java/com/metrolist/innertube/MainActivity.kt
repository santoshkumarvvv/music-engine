package com.metrolist.innertube

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.metrolist.innertube.ui.components.MikasaMiniPlayer
import com.metrolist.innertube.ui.components.Settings
import com.metrolist.innertube.ui.components.MikasaNowPlayingSheet
import com.metrolist.innertube.ui.components.MikasaSongActionSheet
import com.metrolist.innertube.ui.screens.MikasaHomeScreen
import com.metrolist.innertube.ui.screens.DEFAULT_MIKASA_MOOD_CHIPS
import com.metrolist.innertube.ui.screens.MikasaHomeState
import com.metrolist.innertube.ui.screens.MikasaLibraryScreen
import com.metrolist.innertube.ui.screens.MikasaSearchScreen
import com.metrolist.innertube.ui.screens.MikasaSettingsScreen
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.MikasaTheme
import com.metrolist.innertubex.pages.BrowseLink
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class MikasaNavTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    LIBRARY("Library", Icons.Rounded.LibraryMusic),
    SEARCH("Search", Icons.Rounded.Search),
    SETTINGS("Settings", Icons.Rounded.Settings),
}

class MainActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_HISTORY = "mikasa_search_history_prefs"
        private const val KEY_HISTORY = "recent_queries_csv"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
        )

        Settings.shared.init(this)
        MusicPlayerController.initialize(this)
        requestNotificationPermissionIfNeeded()
        checkForAppUpdateOnStart(showUpToDateToast = false)

        val installedVersion = getInstalledVersionName()

        setContent {
            MikasaTheme {
                MikasaAppRoot(
                    versionName = installedVersion,
                    initialHistory = loadSearchHistory(),
                    onPersistHistory = ::saveSearchHistory,
                    onOpenArtist = ::openArtistDetail,
                    onCheckUpdate = { checkForAppUpdateOnStart(showUpToDateToast = true) },
                    onShowToast = { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() },
                )
            }
        }
    }

    private fun openArtistDetail(artistName: String, avatarUrl: String?, browseId: String?) {
        val intent = Intent(this, ArtistDetailActivity::class.java).apply {
            putExtra(ArtistDetailActivity.EXTRA_ARTIST_NAME, artistName)
            putExtra(ArtistDetailActivity.EXTRA_ARTIST_AVATAR, avatarUrl)
            putExtra(ArtistDetailActivity.EXTRA_ARTIST_BROWSE_ID, browseId)
        }
        startActivity(intent)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001,
                )
            }
        }
    }

    private fun loadSearchHistory(): List<String> {
        val prefs = getSharedPreferences(PREFS_HISTORY, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_HISTORY, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(15)
    }

    private fun saveSearchHistory(list: List<String>) {
        val prefs = getSharedPreferences(PREFS_HISTORY, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_HISTORY, list.take(15).joinToString("\n")).apply()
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
                    .setMessage("Mikasa v${updateInfo.latestVersion} is available (current v$currentVersion). Download and install now?")
                    .setPositiveButton(getString(R.string.update_install)) { _, _ ->
                        try {
                            UpdateChecker.downloadAndInstallApk(
                                context = this@MainActivity,
                                downloadUrl = updateInfo.downloadUrl,
                            )
                            Toast.makeText(
                                this@MainActivity,
                                "Downloading Mikasa v${updateInfo.latestVersion}…",
                                Toast.LENGTH_SHORT,
                            ).show()
                        } catch (e: Exception) {
                            Log.e("MainActivity", "APK download/install trigger failed", e)
                            Toast.makeText(
                                this@MainActivity,
                                "Update download failed: ${e.message}",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                    .setNegativeButton(getString(R.string.update_later), null)
                    .show()
            } else if (showUpToDateToast) {
                Toast.makeText(
                    this@MainActivity,
                    "You are on the latest Mikasa version (v$currentVersion)",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
}

@Composable
private fun MikasaAppRoot(
    versionName: String,
    initialHistory: List<String>,
    onPersistHistory: (List<String>) -> Unit,
    onOpenArtist: (artistName: String, avatarUrl: String?, browseId: String?) -> Unit,
    onCheckUpdate: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val playerState by MusicPlayerController.playerState.collectAsStateWithLifecycle()
    val starredTracks by MusicPlayerController.starredTracks.collectAsStateWithLifecycle()
    val starredArtists by MusicPlayerController.starredArtists.collectAsStateWithLifecycle()
    val starredVideoIds = remember(starredTracks) { starredTracks.mapTo(mutableSetOf()) { it.videoId } }

    var activeTab by remember { mutableStateOf(MikasaNavTab.HOME) }
    var homeState by remember { mutableStateOf(MikasaHomeState()) }
    var searchHistory by remember { mutableStateOf(initialHistory) }
    var selectedSongMenu by remember { mutableStateOf<TrackItem?>(null) }
    var showNowPlayingSheet by remember { mutableStateOf(false) }

    // Back press on secondary tabs returns to Home cleanly
    BackHandler(enabled = activeTab != MikasaNavTab.HOME) {
        activeTab = MikasaNavTab.HOME
    }

    suspend fun fetchHome(chip: BrowseLink?, isPullRefresh: Boolean) {
        homeState = homeState.copy(
            isLoading = !isPullRefresh && homeState.allTracks.isEmpty(),
            isRefreshing = isPullRefresh,
            selectedChip = chip,
            error = null,
        )
        try {
            val loaded = withContext(Dispatchers.IO) {
                val tracksMap = linkedMapOf<String, TrackItem>()
                val artistsMap = linkedMapOf<String, ArtistProfile>()
                val albumsMap = linkedMapOf<String, AlbumCardData>()
                val trackSections = mutableListOf<List<TrackItem>>()

                val homePage = if (chip != null && chip.params.isNullOrBlank()) {
                    // Mood chip selected (e.g. Pop, House, Deep House): fetch live songs, artists & playlists for this mood
                    val moodRes = InnerTubeEngine.search("${chip.title} hits music")
                    moodRes.tracks.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                    moodRes.artists.forEach { artistsMap.putIfAbsent(it.browseId ?: it.name.lowercase(), it) }
                    moodRes.albums.forEach { albumsMap.putIfAbsent(it.id, it) }
                    if (moodRes.tracks.isNotEmpty()) trackSections.add(moodRes.tracks)

                    val moodSections = buildList {
                        if (moodRes.tracks.isNotEmpty()) {
                            add(
                                HomeSectionData(
                                    header = "${chip.title} Picks",
                                    items = moodRes.items,
                                    tracks = moodRes.tracks,
                                    artists = emptyList(),
                                    albums = emptyList(),
                                )
                            )
                        }
                        if (moodRes.albums.isNotEmpty()) {
                            add(
                                HomeSectionData(
                                    header = "${chip.title} Albums & Mixes",
                                    items = moodRes.items,
                                    tracks = emptyList(),
                                    artists = emptyList(),
                                    albums = moodRes.albums,
                                )
                            )
                        }
                    }
                    HomePage(
                        title = chip.title,
                        chips = emptyList(),
                        sections = moodSections,
                        continuation = null,
                    )
                } else {
                    val page = InnerTubeEngine.home(params = chip?.params)
                    page.sections.forEach { section ->
                        if (section.tracks.isNotEmpty()) trackSections.add(section.tracks)
                        section.tracks.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                        section.artists.forEach { artistsMap.putIfAbsent(it.browseId ?: it.name.lowercase(), it) }
                        section.albums.forEach { albumsMap.putIfAbsent(it.id, it) }
                    }

                    if (tracksMap.size < 10) {
                        val trending = runCatching {
                            InnerTubeEngine.search("Arijit Singh The Weeknd trending songs")
                        }.getOrNull()
                        trending?.tracks?.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                        trending?.artists?.forEach { artistsMap.putIfAbsent(it.browseId ?: it.name.lowercase(), it) }
                        trending?.albums?.forEach { albumsMap.putIfAbsent(it.id, it) }
                    }
                    page
                }

                val allTracks = tracksMap.values.toList()
                val allArtists = if (artistsMap.isNotEmpty()) {
                    artistsMap.values.toList()
                } else {
                    deriveArtistsFromTracks(allTracks)
                }
                val allAlbums = albumsMap.values.toList()

                Triple(homePage, Triple(allTracks, allArtists, allAlbums), trackSections)
            }

            val (page, collections, trackSections) = loaded
            val (allTracks, allArtists, allAlbums) = collections
            val mergedChips = buildList {
                val seen = mutableSetOf<String>()
                page.chips.forEach { c ->
                    if (seen.add(c.title.lowercase())) add(c)
                }
                DEFAULT_MIKASA_MOOD_CHIPS.forEach { c ->
                    if (seen.add(c.title.lowercase())) add(c)
                }
            }

            homeState = homeState.copy(
                isLoading = false,
                isRefreshing = false,
                error = null,
                chips = mergedChips,
                homePage = page,
                allTracks = allTracks,
                allArtists = allArtists,
                allAlbums = allAlbums,
            )
            MusicPlayerController.updateHomeCache(
                tracks = allTracks,
                artists = allArtists,
                sections = trackSections,
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e("MainActivity", "fetchHome failed: ${e.message}", e)
            homeState = homeState.copy(
                isLoading = false,
                isRefreshing = false,
                error = e.message ?: "Unable to connect to YouTube Music",
            )
        }
    }

    LaunchedEffect(Unit) {
        fetchHome(chip = null, isPullRefresh = false)
    }

    val hasMiniPlayer = playerState.currentTrack != null
    val bottomChromeHeight = if (hasMiniPlayer) 152.dp else 74.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .statusBarsPadding(),
    ) {
        // Primary Tab Content
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "mikasa_tab",
            modifier = Modifier.fillMaxSize(),
        ) { tab ->
            when (tab) {
                MikasaNavTab.HOME -> {
                    MikasaHomeScreen(
                        homeState = homeState,
                        playerState = playerState,
                        starredVideoIds = starredVideoIds,
                        bottomContentPadding = bottomChromeHeight,
                        fabBottomInset = bottomChromeHeight,
                        onRefresh = {
                            scope.launch { fetchHome(homeState.selectedChip, isPullRefresh = true) }
                        },
                        onSelectChip = { chip ->
                            scope.launch { fetchHome(chip, isPullRefresh = true) }
                        },
                        onPlayTracks = { tracks, idx, secIdx ->
                            MusicPlayerController.playQueue(tracks, idx, sectionIndex = secIdx)
                        },
                        onShuffleTracks = { tracks ->
                            if (tracks.isNotEmpty()) {
                                MusicPlayerController.playQueue(tracks.shuffled(), 0)
                                onShowToast("Shuffling ${tracks.size} tracks")
                            }
                        },
                        onToggleStar = { track ->
                            val nowStarred = MusicPlayerController.toggleStarTrack(track)
                            onShowToast(if (nowStarred) "Added to Starred" else "Removed from Starred")
                        },
                        onSongMoreClick = { selectedSongMenu = it },
                        onOpenArtist = { artist ->
                            onOpenArtist(artist.name, artist.avatarUrl, artist.browseId)
                        },
                        onOpenSettings = { activeTab = MikasaNavTab.SETTINGS },
                    )
                }

                MikasaNavTab.LIBRARY -> {
                    MikasaLibraryScreen(
                        starredTracks = starredTracks,
                        homeTracks = homeState.allTracks,
                        homeArtists = homeState.allArtists,
                        homeAlbums = homeState.allAlbums,
                        playerState = playerState,
                        starredVideoIds = starredVideoIds,
                        bottomContentPadding = bottomChromeHeight,
                        onRefresh = {
                            scope.launch { fetchHome(homeState.selectedChip, isPullRefresh = true) }
                            onShowToast("Refreshing library…")
                        },
                        onPlayTracks = { tracks, idx ->
                            MusicPlayerController.playQueue(tracks, idx)
                        },
                        onShuffleTracks = { tracks ->
                            if (tracks.isNotEmpty()) {
                                MusicPlayerController.playQueue(tracks.shuffled(), 0)
                            }
                        },
                        onToggleStar = { track ->
                            val nowStarred = MusicPlayerController.toggleStarTrack(track)
                            onShowToast(if (nowStarred) "Added to Starred" else "Removed from Starred")
                        },
                        onSongMoreClick = { selectedSongMenu = it },
                        onOpenArtist = { artist ->
                            onOpenArtist(artist.name, artist.avatarUrl, artist.browseId)
                        },
                    )
                }

                MikasaNavTab.SEARCH -> {
                    MikasaSearchScreen(
                        searchHistory = searchHistory,
                        playerState = playerState,
                        starredVideoIds = starredVideoIds,
                        bottomContentPadding = bottomChromeHeight,
                        onSaveHistory = { q ->
                            val updated = (listOf(q) + searchHistory.filterNot { it.equals(q, ignoreCase = true) }).take(15)
                            searchHistory = updated
                            onPersistHistory(updated)
                        },
                        onRemoveHistory = { q ->
                            val updated = searchHistory.filterNot { it == q }
                            searchHistory = updated
                            onPersistHistory(updated)
                        },
                        onClearHistory = {
                            searchHistory = emptyList()
                            onPersistHistory(emptyList())
                        },
                        onPlayTracks = { tracks, idx ->
                            MusicPlayerController.playQueue(tracks, idx)
                        },
                        onToggleStar = { track ->
                            val nowStarred = MusicPlayerController.toggleStarTrack(track)
                            onShowToast(if (nowStarred) "Added to Starred" else "Removed from Starred")
                        },
                        onSongMoreClick = { selectedSongMenu = it },
                        onOpenArtist = { artist ->
                            onOpenArtist(artist.name, artist.avatarUrl, artist.browseId)
                        },
                    )
                }

                MikasaNavTab.SETTINGS -> {
                    MikasaSettingsScreen(
                        versionName = versionName,
                        starredTracksCount = starredTracks.size,
                        starredArtistsCount = starredArtists.size,
                        searchHistoryCount = searchHistory.size,
                        bottomContentPadding = bottomChromeHeight,
                        onCheckForUpdate = onCheckUpdate,
                        onClearSearchHistory = {
                            searchHistory = emptyList()
                            onPersistHistory(emptyList())
                            onShowToast("Search history cleared")
                        },
                        onRefreshFeed = {
                            scope.launch { fetchHome(homeState.selectedChip, isPullRefresh = true) }
                            onShowToast("Refreshing Mikasa library…")
                        },
                    )
                }
            }
        }

        // Bottom Floating MiniPlayer + Rounded Bottom Navigation Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            AnimatedVisibility(
                visible = hasMiniPlayer,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
            ) {
                val activeTrack = playerState.currentTrack
                if (activeTrack != null) {
                    MikasaMiniPlayer(
                        state = playerState,
                        isStarred = activeTrack.videoId in starredVideoIds,
                        onTogglePlayPause = { MusicPlayerController.togglePlayPause() },
                        onSkipNext = { MusicPlayerController.playNextInQueue(autoAdvance = false) },
                        onSkipPrevious = { MusicPlayerController.playPreviousInQueue() },
                        onToggleStar = {
                            val nowStarred = MusicPlayerController.toggleStarTrack(activeTrack)
                            onShowToast(if (nowStarred) "Added to Starred" else "Removed from Starred")
                        },
                        onExpand = { showNowPlayingSheet = true },
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }

            MikasaBottomNavBar(
                activeTab = activeTab,
                onSelectTab = { activeTab = it },
            )
        }
    }

    // Song Action Bottom Sheet
    val menuTrack = selectedSongMenu
    if (menuTrack != null) {
        MikasaSongActionSheet(
            track = menuTrack,
            isStarred = menuTrack.videoId in starredVideoIds,
            onDismiss = { selectedSongMenu = null },
            onPlayNow = { MusicPlayerController.playQueue(listOf(menuTrack), 0) },
            onPlayNext = {
                MusicPlayerController.enqueuePlayNext(menuTrack)
                onShowToast("Playing next: ${menuTrack.title}")
            },
            onToggleStar = {
                val nowStarred = MusicPlayerController.toggleStarTrack(menuTrack)
                onShowToast(if (nowStarred) "Added to Starred" else "Removed from Starred")
            },
            onOpenArtist = {
                onOpenArtist(
                    extractPrimaryArtistName(menuTrack.artist),
                    menuTrack.thumbnail,
                    menuTrack.artistBrowseId,
                )
            },
        )
    }

    // Expanded Now Playing Sheet
    if (showNowPlayingSheet && playerState.currentTrack != null) {
        val current = playerState.currentTrack!!
        MikasaNowPlayingSheet(
            state = playerState,
            isStarred = current.videoId in starredVideoIds,
            onDismiss = { showNowPlayingSheet = false },
            onTogglePlayPause = { MusicPlayerController.togglePlayPause() },
            onSkipNext = { MusicPlayerController.playNextInQueue(autoAdvance = false) },
            onSkipPrevious = { MusicPlayerController.playPreviousInQueue() },
            onSeekTo = { MusicPlayerController.seekTo(it) },
            onToggleStar = {
                val nowStarred = MusicPlayerController.toggleStarTrack(current)
                onShowToast(if (nowStarred) "Added to Starred" else "Removed from Starred")
            },
            onOpenArtist = {
                onOpenArtist(
                    extractPrimaryArtistName(current.artist),
                    current.thumbnail,
                    current.artistBrowseId,
                )
            },
        )
    }
}

@Composable
private fun MikasaBottomNavBar(
    activeTab: MikasaNavTab,
    onSelectTab: (MikasaNavTab) -> Unit,
) {
    Surface(
        color = MikasaColors.NavBarSurface,
        border = BorderStroke(0.5.dp, MikasaColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MikasaNavTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val pillBg = if (selected) MikasaColors.SurfaceActiveGold else Color.Transparent
                val iconTint = if (selected) MikasaColors.GoldPrimary else MikasaColors.TextSecondary
                val labelColor = if (selected) MikasaColors.TextPrimary else MikasaColors.TextSecondary

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(pillBg)
                        .clickable { onSelectTab(tab) },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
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
                browseId = track.artistBrowseId,
            )
            shapeIdx++
        }
    }
    return map.values.take(14)
}
