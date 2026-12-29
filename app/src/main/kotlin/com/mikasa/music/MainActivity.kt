/**
 * Iride Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music

import com.mikasa.music.BuildConfig

import com.mikasa.music.R
import com.mikasa.engine.UpdateChecker
import com.mikasa.engine.playback.MikasaPlaybackBridge
import com.mikasa.music.update.MikasaUpdateManager
import com.mikasa.music.update.MikasaGitHubUpdateManager
import com.mikasa.music.update.MikasaGitHubUpdateDialog

import com.mikasa.music.ui.component.IrideFolioDialog

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import com.mikasa.music.ui.component.IrideArtistNavigationTransitions
import com.mikasa.music.ui.component.LocalArtistPortraitNavigation
import com.mikasa.music.ui.component.LocalCollectionExpansionNavigation
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import kotlinx.coroutines.isActive
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.util.Consumer
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.edit
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.toBitmap
import com.mikasa.engine.UpdateModalState
import com.mikasa.engine.YouTube
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.mikasa.engine.cookie
import com.mikasa.engine.dataSyncId
import com.mikasa.engine.queue
import com.mikasa.engine.visitorData
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.WatchEndpoint
import com.mikasa.music.constants.AppBarHeight
import com.mikasa.music.constants.AppLanguageKey
import com.mikasa.music.constants.CheckForUpdatesKey
import com.mikasa.music.constants.DarkModeKey
import com.mikasa.music.constants.DefaultOpenTabKey
import com.mikasa.music.constants.DisableScreenshotKey
import com.mikasa.music.constants.DynamicThemeKey
import com.mikasa.music.constants.EnableHighRefreshRateKey
import com.mikasa.music.constants.DataSyncIdKey
import com.mikasa.music.constants.InnerTubeCookieKey
import com.mikasa.music.constants.OnboardingCompletedKey
import com.mikasa.music.constants.LastUpdateCheckKey
import com.mikasa.music.constants.   PendingUpdateNotesKey
import com.mikasa.music.constants.PendingUpdateTagKey
import com.mikasa.music.constants.PendingUpdateVersionNameKey
import com.mikasa.music.constants.PlayerAnchorKey
import com.mikasa.music.constants.ListenTogetherInTopBarKey
import com.mikasa.music.constants.ListenTogetherUsernameKey
import com.mikasa.music.constants.LyricsProviderOrderKey
import com.mikasa.music.constants.MiniPlayerHeight
import com.mikasa.music.constants.NavigationBarHeight
import com.mikasa.music.constants.PauseListenHistoryKey
import com.mikasa.music.constants.PauseSearchHistoryKey
import com.mikasa.music.constants.PreferredLyricsProvider
import com.mikasa.music.constants.PreferredLyricsProviderKey
import com.mikasa.music.constants.MainTopGradientKey
import com.mikasa.music.constants.PlayerBackgroundStyle
import com.mikasa.music.constants.PlayerBackgroundStyleKey
import com.mikasa.music.constants.PureBlackKey
import com.mikasa.music.constants.SYSTEM_DEFAULT
import com.mikasa.music.constants.SelectedThemeColorKey
import com.mikasa.music.constants.SimpMusicMigrationDoneKey
import com.mikasa.music.constants.CompactTopNavigationBarKey
import com.mikasa.music.constants.StopMusicOnTaskClearKey
import com.mikasa.music.constants.UpdateAnnouncementDismissedTagKey
import com.mikasa.music.constants.LastSessionEndedAtKey
import com.mikasa.music.constants.VisitorDataKey
import com.mikasa.music.db.MusicDatabase
import com.mikasa.music.db.entities.SearchHistory
import com.mikasa.music.extensions.toEnum
import com.mikasa.music.lyrics.LyricsProviderRegistry
import com.mikasa.music.models.toMediaMetadata
import com.mikasa.music.playback.DownloadUtil
import com.mikasa.music.playback.MusicService
import com.mikasa.music.utils.MiniPlayerSnapshotStore
import com.mikasa.music.playback.MusicService.MusicBinder
import com.mikasa.music.playback.PlayerConnection
import com.mikasa.music.playback.queues.YouTubeQueue
import com.mikasa.music.models.MediaMetadata
import com.mikasa.music.ui.component.AppNavigationRail
import com.mikasa.music.ui.component.TopNavigationBar
import com.mikasa.music.ui.component.TopScreenGradientBackground
import com.mikasa.music.ui.component.LocalIrideFolioScrimColor
import com.mikasa.music.ui.component.IrideFolio
import com.mikasa.music.ui.component.LocalPageNavigationAppearance
import com.mikasa.music.ui.component.LocalFloatingPanelAppearance
import com.mikasa.music.ui.component.rememberFloatingPanelAppearance
import com.mikasa.music.ui.component.PageNavigationAppearance
import com.mikasa.music.ui.component.DebugBubble
import com.mikasa.music.ui.component.FloatingPillBottomSpacing
import com.mikasa.music.ui.component.FloatingBottomNavigation
import com.mikasa.music.ui.component.FloatingBottomNavigationHeight
import com.mikasa.music.ui.component.FrostedPlayerNavigationBackdrop
import com.mikasa.music.ui.component.iridePlayerExpansionPhase
import com.mikasa.music.ui.component.LocalIrideBottomDockMotion
import com.mikasa.music.ui.component.rememberIrideBottomDockMotion
import com.mikasa.music.ui.component.irideBottomDockEdgeInset
import com.mikasa.music.ui.component.rememberFrostBackdrop
import com.mikasa.music.ui.component.recordFrostBackdrop
import com.mikasa.music.ui.component.invalidateFrostOnChanges
import com.mikasa.music.ui.component.LocalScreenFrostBackground
import com.mikasa.music.ui.component.IrideMiniPlayerHeight
import com.mikasa.music.ui.component.IrideMiniPlayerNavigationSpacing
import com.mikasa.music.ui.component.UpdateAvailableDialog
import com.mikasa.music.viewmodels.MainViewModel
import com.mikasa.music.ui.component.BottomSheetMenu
import com.mikasa.music.ui.component.BottomSheetPage
import com.mikasa.music.ui.component.LocalBottomSheetPageState
import com.mikasa.music.ui.component.observeSongMenuAnchor
import com.mikasa.music.ui.component.LocalScreenFrostBackdrop
import com.mikasa.music.ui.component.LocalSongMenuFooterHeight
import com.mikasa.music.ui.component.LocalMenuState
import com.mikasa.music.ui.component.collapsedAnchor
import com.mikasa.music.ui.component.dismissedAnchor
import com.mikasa.music.ui.component.persistablePlayerAnchor
import com.mikasa.music.ui.component.rememberBottomSheetState
import com.mikasa.music.ui.component.shimmer.ShimmerTheme
import com.mikasa.music.ui.menu.YouTubeSongMenu
import com.mikasa.music.ui.player.BottomSheetPlayer
import com.mikasa.music.ui.player.IrideMp3PlayerHandle
import com.mikasa.music.ui.player.IrideBridgeState
import com.mikasa.music.ui.screens.Screens
import com.mikasa.music.ui.screens.NavigationBuilder
import com.mikasa.music.ui.screens.settings.DarkMode
import com.mikasa.music.ui.screens.settings.NavigationTab
import com.mikasa.music.ui.theme.ColorSaver
import com.mikasa.music.ui.theme.DefaultThemeColor
import com.mikasa.music.ui.theme.ForceDarkTheme
import com.mikasa.music.ui.theme.IrideTheme
import com.mikasa.music.ui.theme.extractThemeColor
import com.mikasa.music.ui.utils.appBarScrollBehavior
import com.mikasa.music.ui.utils.IrideMotion
import com.mikasa.music.ui.utils.rememberReducedMotion
import com.mikasa.music.ui.utils.resetHeightOffset
import com.mikasa.music.utils.SyncUtils

import com.mikasa.music.utils.dataStore
import com.mikasa.music.utils.get
import com.mikasa.music.utils.rememberEnumPreference
import com.mikasa.music.utils.rememberPreference
import com.mikasa.music.utils.reportException
import com.mikasa.music.utils.setAppLocale
import com.mikasa.music.viewmodels.HomeViewModel
import com.mikasa.music.viewmodels.SharedContentViewModel
import com.valentinilk.shimmer.LocalShimmerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale
import javax.inject.Inject

@Suppress("DEPRECATION", "ASSIGNED_BUT_NEVER_ACCESSED_VARIABLE")
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    companion object {
        private const val ACTION_SEARCH = "com.mikasa.music.action.SEARCH"
        private const val ACTION_LIBRARY = "com.mikasa.music.action.LIBRARY"
        const val ACTION_RECOGNITION = "com.mikasa.music.action.RECOGNITION"
        const val EXTRA_AUTO_START_RECOGNITION = "auto_start_recognition"
        private const val FIRST_FRAME_HOLD_TIMEOUT_MS = 200L

        /** Reopening after at least this long counts as a fresh session, not a quick app switch. */
        private const val COLD_SESSION_GAP_MS = 8L * 60 * 60 * 1000

        /** Cap on the changelog excerpt persisted for the update announcement screen. */
        private const val MAX_PENDING_UPDATE_NOTES_LENGTH = 2500
    }

    private val mikasaUpdateManager: MikasaUpdateManager by lazy { MikasaUpdateManager(this) }

    @Inject
    lateinit var database: MusicDatabase

    @Inject
    lateinit var downloadUtil: DownloadUtil

    @Inject
    lateinit var syncUtils: SyncUtils

    @Inject
    lateinit var listenTogetherManager: com.mikasa.music.listentogether.ListenTogetherManager

    private lateinit var navController: NavHostController
    private var pendingIntent: Intent? = null
    private var latestVersionName by mutableStateOf(BuildConfig.VERSION_NAME)

    private var playerConnection: PlayerConnection? = null
    private var playerConnectionSnapshot by mutableStateOf<PlayerConnection?>(null)
    private var isServiceBound = false


    private val serviceConnection =
        object : ServiceConnection {
            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?,
            ) {
                if (service is MusicBinder) {
                    try {
                        playerConnection = PlayerConnection(this@MainActivity, service, database, lifecycleScope)
                        playerConnectionSnapshot = playerConnection
                        playerConnection?.let { MikasaPlaybackBridge.attach(applicationContext, it) }
                        Timber.tag("MainActivity").d("PlayerConnection created successfully")
                        listenTogetherManager.setPlayerConnection(playerConnection)
                    } catch (e: Exception) {
                        Timber.tag("MainActivity").e(e, "Failed to create PlayerConnection")
                        lifecycleScope.launch {
                            delay(500)
                            try {
                                playerConnection = PlayerConnection(this@MainActivity, service, database, lifecycleScope)
                                playerConnectionSnapshot = playerConnection
                                playerConnection?.let { MikasaPlaybackBridge.attach(applicationContext, it) }
                                listenTogetherManager.setPlayerConnection(playerConnection)
                            } catch (e2: Exception) {
                                Timber.tag("MainActivity").e(e2, "Failed to create PlayerConnection on retry")
                            }
                        }
                    }
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                MikasaPlaybackBridge.detach()
                listenTogetherManager.setPlayerConnection(null)
                playerConnection?.dispose()
                playerConnection = null
                playerConnectionSnapshot = null
            }
        }

    private fun safeUnbindService(source: String) {
        if (!isServiceBound) return
        try {
            unbindService(serviceConnection)
        } catch (e: IllegalArgumentException) {
            Timber.tag("MainActivity").w(e, "Service was not bound when attempting to unbind in $source")
        } finally {
            isServiceBound = false
            MikasaPlaybackBridge.detach()
            listenTogetherManager.setPlayerConnection(null)
            playerConnection?.dispose()
            playerConnection = null
            playerConnectionSnapshot = null
        }
    }



    override fun onStart() {
        super.onStart()
        mikasaUpdateManager.checkForUpdate(this)
        // GitHub-Releases auto-check for sideloaded installs (12h-throttled,
        // skipped when installed from Play Store where Play Core owns updates).
        MikasaGitHubUpdateManager.checkOnStart(this)
        // Optional notifications are disabled; do not request notification permission.
        // Re-asking here on every launch would only nag users who deliberately declined:
        // Android silences the prompt after two denials anyway, so the call is dead weight.

        if (!MusicService.isRunning) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.startForegroundService(this, Intent(this, MusicService::class.java))
            } else {
                startService(Intent(this, MusicService::class.java))
            }
        }
        if (!isServiceBound) {
            bindService(
                Intent(this, MusicService::class.java),
                serviceConnection,
                BIND_AUTO_CREATE,
            )
            isServiceBound = true
        }
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        mikasaUpdateManager.checkForUpdate(this, isResumeCheck = true)
        lifecycleScope.launch {
            val prefs = dataStore.data.first()
            val cookie = prefs[InnerTubeCookieKey]
            val visitorData = prefs[VisitorDataKey]

            if (!cookie.isNullOrEmpty()) {
                YouTube.cookie = cookie
            }
            if (!visitorData.isNullOrEmpty() && visitorData != "null") {
                YouTube.visitorData = visitorData
            }
            prefs[DataSyncIdKey]?.takeIf { it.isNotEmpty() }?.let { raw ->
                YouTube.dataSyncId = if (raw.contains("||")) {
                    if (raw.endsWith("||")) raw.substringBefore("||") else raw.substringAfter("||")
                } else {
                    raw
                }
            }

            if ((cookie != null && YouTube.cookie == null) ||
                (visitorData != null && YouTube.visitorData == null)) {
                (application as App).initializeSettings()
            }
        }
    }

    private fun persistableAnchor(anchor: Int): Int = persistablePlayerAnchor(anchor)

    @Deprecated("Required for Play Core startUpdateFlowForResult callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        mikasaUpdateManager.handleActivityResult(this, requestCode, resultCode)
    }

    override fun onDestroy() {
        if (isFinishing) {
            listenTogetherManager.disconnect()
            val anchor = persistableAnchor(App.playerAnchorCache)
            App.setPlayerAnchorCache(anchor)
            CoroutineScope(Dispatchers.IO).launch {
                dataStore.edit { it[PlayerAnchorKey] = anchor }
            }
        }
        mikasaUpdateManager.unregisterListener()
        super.onDestroy()
        val stopServiceOnClear =
            dataStore.get(StopMusicOnTaskClearKey, false) &&
                playerConnection?.isPlaying?.value == true &&
                isFinishing
        if (isServiceBound) {
            safeUnbindService("onDestroy()")
        }
        if (stopServiceOnClear) {
            stopService(Intent(this, MusicService::class.java))
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (::navController.isInitialized) {
            handleDeepLinkIntent(intent, navController)
        } else {
            pendingIntent = intent
        }
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Theme choice before the first frame. These reads go through the snapshot-backed
        // DataStore operator: after App.onCreate has warmed the store they never touch disk,
        // so unlike the previous runBlocking round trip they cannot stall the main thread
        // even on a cold process.
        setTheme(R.style.Theme_Mikasa_Splash)
        installSplashScreen()
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_LTR
        WindowCompat.setDecorFitsSystemWindows(window, false)

        listenTogetherManager.initialize()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val locale =
                dataStore[AppLanguageKey]
                    ?.takeUnless { it == SYSTEM_DEFAULT }
                    ?.let { Locale.forLanguageTag(it) }
                    ?: Locale.getDefault()
            setAppLocale(this, locale)
        }

        lifecycleScope.launch {
            dataStore.data
                .map { it[DisableScreenshotKey] ?: false }
                .distinctUntilChanged()
                .collectLatest {
                    if (it) {
                        window.setFlags(
                            WindowManager.LayoutParams.FLAG_SECURE,
                            WindowManager.LayoutParams.FLAG_SECURE,
                        )
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }
        }

        holdFirstFrameUntilReady()

        setContent {
            IrideApp(
                latestVersionName = latestVersionName,
                onLatestVersionNameChange = { latestVersionName = it },
                playerConnection = playerConnectionSnapshot,
                database = database,
                downloadUtil = downloadUtil,
                syncUtils = syncUtils,
            )
        }
        // NOTE: the automatic GitHub check is no longer fired from here on
        // every launch. MikasaGitHubUpdateManager.checkOnStart() (called from
        // onStart above) owns it with a persisted 12-hour throttle. The legacy
        // engine UpdateChecker remains for manual checks from Settings.
    }

    /**
     * Holds the very first frame back so the app is published with its layout already settled
     * against the real window insets, rather than publishing one laid out against a 0dp navigation
     * bar and visibly re-laying the mini player out when the insets land.
     *
     * Insets are dispatched before the first measure/layout, but the composition reading them
     * re-runs after it — so the second traversal is the first whose layout is settled. That is the
     * entire wait: roughly one frame, not a fixed delay. Composition, measure and layout keep
     * running throughout; only the publish waits, which is what the platform's splash handoff is
     * for. The deadline is a safety net for a device that never produces a second traversal.
     *
     * Deliberately NOT waiting on the MusicService binding: that used to matter only because
     * LocalPlayerConnection was a static CompositionLocal whose null -> instance flip recomposed
     * the world. With that fixed the bind is invisible, and waiting on it just held the launch —
     * and everything downstream of it, artwork included — for hundreds of milliseconds.
     */
    private fun holdFirstFrameUntilReady() {
        val content = findViewById<View>(android.R.id.content)
        val deadline = SystemClock.uptimeMillis() + FIRST_FRAME_HOLD_TIMEOUT_MS
        var traversals = 0
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val ready = ++traversals >= 2 || SystemClock.uptimeMillis() >= deadline
                    if (ready) {
                        content.viewTreeObserver.removeOnPreDrawListener(this)
                    } else {
                        content.postInvalidateOnAnimation()
                    }
                    return ready
                }
            },
        )
    }

    private fun isColdSessionLaunch(): Boolean {
        val endedAt = dataStore[LastSessionEndedAtKey] ?: return true
        return System.currentTimeMillis() - endedAt >= COLD_SESSION_GAP_MS
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun IrideApp(
        latestVersionName: String,
        onLatestVersionNameChange: (String) -> Unit,
        playerConnection: PlayerConnection?,
        database: MusicDatabase,
        downloadUtil: DownloadUtil,
        syncUtils: SyncUtils,
    ) {
        val checkForUpdates by rememberPreference(CheckForUpdatesKey, defaultValue = true)

        // Single silent update check per launch (cache-aware). When a compatible update is
        // found the APK is downloaded in the background and its metadata persisted; nothing
        // is shown during this session — the announcement interstitial surfaces on the NEXT
        // launch, driven purely by the persisted state so it renders instantly, offline too.
        // The Settings badge keeps working off latestVersionName.
        val mainViewModel: MainViewModel = hiltViewModel()
        val updateState by mainViewModel.updateState.collectAsState()
        val vmLatestVersion by mainViewModel.latestVersionName.collectAsState()
        LaunchedEffect(vmLatestVersion, checkForUpdates) {
            onLatestVersionNameChange(
                if (checkForUpdates) vmLatestVersion else BuildConfig.VERSION_NAME
            )
        }
        val appLifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(appLifecycleOwner, mainViewModel) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    mainViewModel.onHostResume()
                }
            }
            appLifecycleOwner.lifecycle.addObserver(observer)
            onDispose { appLifecycleOwner.lifecycle.removeObserver(observer) }
        }

        val enableDynamicTheme by rememberPreference(DynamicThemeKey, defaultValue = true)
        val enableHighRefreshRate by rememberPreference(EnableHighRefreshRateKey, defaultValue = true)

        LaunchedEffect(enableHighRefreshRate) {
            val window = this@MainActivity.window
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val layoutParams = window.attributes
                if (enableHighRefreshRate) {
                    layoutParams.preferredDisplayModeId = 0
                } else {
                    val modes = window.windowManager.defaultDisplay.supportedModes
                    val mode60 =
                        modes.firstOrNull { kotlin.math.abs(it.refreshRate - 60f) < 1f }
                            ?: modes.minByOrNull { kotlin.math.abs(it.refreshRate - 60f) }

                    if (mode60 != null) {
                        layoutParams.preferredDisplayModeId = mode60.modeId
                    }
                }
                window.attributes = layoutParams
            } else {
                val params = window.attributes
                if (enableHighRefreshRate) {
                    params.preferredRefreshRate = 0f
                } else {
                    params.preferredRefreshRate = 60f
                }
                window.attributes = params
            }
        }

        val useDarkTheme = true

        val pureBlackEnabled by rememberPreference(PureBlackKey, defaultValue = false)
        val pureBlack =
            remember(pureBlackEnabled, useDarkTheme) {
                pureBlackEnabled && useDarkTheme
            }

        val mainTopGradientEnabled by rememberPreference(MainTopGradientKey, defaultValue = true)
        val playerBackgroundStyle by rememberEnumPreference(
            PlayerBackgroundStyleKey,
            defaultValue = PlayerBackgroundStyle.BETTER_ANIMATED_GRADIENT,
        )
        val topGradientMediaMetadata by remember(playerConnection) {
            playerConnection?.mediaMetadata ?: MutableStateFlow<MediaMetadata?>(null)
        }.collectAsStateWithLifecycle()

        val (selectedThemeColorInt) = rememberPreference(SelectedThemeColorKey, defaultValue = DefaultThemeColor.toArgb())
        val selectedThemeColor = Color(selectedThemeColorInt)

        var targetThemeColor by rememberSaveable(stateSaver = ColorSaver) {
            mutableStateOf(selectedThemeColor)
        }
        var animateThemeColor by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            delay(1200)
            animateThemeColor = true
        }
        val themeColor by animateColorAsState(
            targetValue = targetThemeColor,
            animationSpec = if (animateThemeColor) tween(durationMillis = 600) else snap(),
            label = "themeColor"
        )
        val themeColorCache = remember { LinkedHashMap<String, Color>(21, 0.75f, true) }

        LaunchedEffect(selectedThemeColor) {
            if (!enableDynamicTheme) {
                targetThemeColor = selectedThemeColor
            }
        }

        LaunchedEffect(playerConnection, enableDynamicTheme, selectedThemeColor) {
            val playerConnection = playerConnection
            if (!enableDynamicTheme || playerConnection == null) {
                targetThemeColor = selectedThemeColor
                return@LaunchedEffect
            }

            playerConnection.service.currentMediaMetadata.collectLatest { song ->
                val thumbnailUrl = song?.thumbnailUrl
                if (thumbnailUrl != null) {
                    val cached = themeColorCache[thumbnailUrl]
                    if (cached != null) {
                        targetThemeColor = cached
                        return@collectLatest
                    }

                    withContext(Dispatchers.IO) {
                        try {
                            val result =
                                imageLoader.execute(
                                    ImageRequest
                                        .Builder(this@MainActivity)
                                        .data(thumbnailUrl)
                                        .allowHardware(false)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .networkCachePolicy(CachePolicy.ENABLED)
                                        .crossfade(false)
                                        .build(),
                                )
                            val extractedColor = result.image?.toBitmap()?.extractThemeColor() ?: selectedThemeColor
                            targetThemeColor = extractedColor
                            themeColorCache[thumbnailUrl] = extractedColor
                            if (themeColorCache.size > 20) {
                                themeColorCache.entries.iterator().also {
                                    it.next()
                                    it.remove()
                                }
                            }
                        } catch (e: Exception) {
                            targetThemeColor = selectedThemeColor
                        }
                    }
                } else {
                    targetThemeColor = selectedThemeColor
                }
            }
        }

        IrideTheme(
            darkTheme = useDarkTheme,
            pureBlack = pureBlack,
            themeColor = themeColor,
        ) {
            val systemNavigationMode by com.mikasa.music.utils.rememberSystemNavigationMode()
            BoxWithConstraints(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(if (pureBlack) Color.Black else MaterialTheme.colorScheme.surface),
            ) {
                val density = LocalDensity.current
                val configuration = LocalWindowInfo.current
                val cutoutInsets = WindowInsets.displayCutout
                val windowsInsets = WindowInsets.systemBars
                val insetLayoutKey = "${resources.configuration.orientation}_${density.density}"
                val liveBottomInsetPx = windowsInsets.getBottom(density)
                val rootInsets = androidx.core.view.ViewCompat.getRootWindowInsets(window.decorView)
                val bottomInsetPx = if (liveBottomInsetPx > 0) liveBottomInsetPx else {
                    rootInsets?.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())?.bottom
                        ?: MiniPlayerSnapshotStore.bottomInsetPx(insetLayoutKey)
                }
                val bottomInset = with(density) { bottomInsetPx.toDp() }
                LaunchedEffect(insetLayoutKey, bottomInsetPx) {
                    MiniPlayerSnapshotStore.updateBottomInset(insetLayoutKey, bottomInsetPx)
                }
                val bottomInsetDp = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

                val navController = rememberNavController()

                LaunchedEffect(Unit) {
                    if (dataStore.data.first()[SimpMusicMigrationDoneKey] != true) {
                        dataStore.edit { settings ->
                            val currentOrder = settings[LyricsProviderOrderKey] ?: ""
                            if (currentOrder.contains("SimpMusic") || !currentOrder.contains("Paxsenix")) {
                                val orderList = currentOrder.split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() && it != "SimpMusic" }
                                    .toMutableList()
                                if (!orderList.contains("Paxsenix")) {
                                    orderList.add("Paxsenix")
                                }
                                settings[LyricsProviderOrderKey] = orderList.joinToString(",")
                            }

                            if (settings[PreferredLyricsProviderKey] == "SIMPMUSIC") {
                                settings[PreferredLyricsProviderKey] = PreferredLyricsProvider.LRCLIB.name
                            }

                            settings[SimpMusicMigrationDoneKey] = true
                        }
                    }
                }

                val homeViewModel: HomeViewModel = hiltViewModel()
                val sharedContentViewModel: SharedContentViewModel = hiltViewModel()
                val accountImageUrl by homeViewModel.accountImageUrl.collectAsState()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val (previousTab, setPreviousTab) = rememberSaveable { mutableStateOf("home") }

                val (listenTogetherInTopBar) = rememberPreference(ListenTogetherInTopBarKey, defaultValue = true)
                val (compactTopNavigationBar) = rememberPreference(CompactTopNavigationBarKey, defaultValue = true)
                val navigationItems =
                    remember(listenTogetherInTopBar) {
                        val filtered = Screens.MainScreens.filter {
                            it != Screens.ListenTogether || !listenTogetherInTopBar
                        }
                        filtered.sortedBy { screen ->
                            when (screen) {
                                Screens.Home -> 0
                                Screens.Library -> 1
                                Screens.Account -> 2
                                Screens.Search -> 3
                                else -> 4
                            }
                        }
                    }
                val composeNavigator = remember(navController) {
                    navController.navigatorProvider.getNavigator<ComposeNavigator>("composable")
                }
                // NavHost attaches its navigator later in this composition. Wait for its first
                // entry before accessing navigator state, including when restoring a saved stack.
                val navigationBackStack = if (navBackStackEntry != null && composeNavigator.isAttached) {
                    composeNavigator.backStack.collectAsState().value
                } else {
                    emptyList()
                }
                val activeNavigationRoute = navigationBackStack.lastOrNull { entry ->
                    navigationItems.any { it.route == entry.destination.route }
                }?.destination?.route
                val defaultOpenTab =
                    remember {
                        dataStore[DefaultOpenTabKey].toEnum(defaultValue = NavigationTab.HOME)
                    }
                val tabOpenedFromShortcut =
                    remember {
                        when (intent?.action) {
                            ACTION_SEARCH -> NavigationTab.SEARCH
                            ACTION_LIBRARY -> NavigationTab.LIBRARY
                            else -> null
                        }
                    }

                val topLevelScreens =
                    remember {
                        listOf(
                            Screens.Home.route,
                            Screens.Library.route,
                            Screens.ListenTogether.route,
                            "settings",
                            "settings_hub",
                        )
                    }

                val (query, onQueryChange) =
                    rememberSaveable(stateSaver = TextFieldValue.Saver) {
                        mutableStateOf(TextFieldValue())
                    }

                val onSearch: (String) -> Unit =
                    remember {
                        { searchQuery ->
                            if (searchQuery.isNotEmpty()) {
                                navController.navigate("search/${URLEncoder.encode(searchQuery, "UTF-8")}")

                                if (dataStore[PauseSearchHistoryKey] != true) {
                                    lifecycleScope.launch(Dispatchers.IO) {
                                        database.query {
                                            insert(SearchHistory(query = searchQuery))
                                        }
                                    }
                                }
                            }
                        }
                    }

                val currentRoute by remember {
                    derivedStateOf { navBackStackEntry?.destination?.route }
                }

                val isFullscreenStory = currentRoute == "wrapped" || currentRoute?.startsWith("reverie/") == true
                val inSearchScreen by remember {
                    derivedStateOf { currentRoute?.startsWith("search/") == true }
                }
                val isTopLevelRoute by remember {
                    derivedStateOf {
                        currentRoute == null ||
                            navigationItems.any { it.route == currentRoute } ||
                            currentRoute?.startsWith("search/") == true
                    }
                }
                val isLandscape = configuration.containerDpSize.width > configuration.containerDpSize.height

                val showRail = false

                val curtainMode = !showRail

                val topGradientAlpha = if (mainTopGradientEnabled) 1f else 0f

                val playerTopPeek = if (curtainMode) maxHeight * 0.14f else 0.dp
                val dockEdgeInset = irideBottomDockEdgeInset()
                val playerReady = topGradientMediaMetadata != null
                val playerDockFraction by animateFloatAsState(
                    targetValue = if (playerReady) 1f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "playerDockVisibility",
                )
                val collapsedDockHeight = FloatingBottomNavigationHeight + IrideMiniPlayerNavigationSpacing +
                    IrideMiniPlayerHeight * playerDockFraction

                val playerBottomSheetState =
                    rememberBottomSheetState(
                        dismissedBound = 0.dp,
                        initialAnchor = persistableAnchor(App.playerAnchorCache),
                        collapsedBound = (if (curtainMode) dockEdgeInset else bottomInset) + when {
                            curtainMode -> FloatingBottomNavigationHeight +
                                (IrideMiniPlayerHeight + IrideMiniPlayerNavigationSpacing) * if (playerReady) 1f else 0f
                            !showRail -> MiniPlayerHeight + FloatingPillBottomSpacing
                            else -> MiniPlayerHeight
                        },
                        expandedBound = maxHeight - playerTopPeek,
                        preventDismissDrag = curtainMode,
                        onAnchorPersist = { anchor ->
                            App.setPlayerAnchorCache(anchor)
                            lifecycleScope.launch(Dispatchers.IO) {
                                dataStore.edit { it[PlayerAnchorKey] = persistableAnchor(anchor) }
                            }
                        },
                    )

                val playerCoversSystemBars by remember(playerBottomSheetState) {
                    derivedStateOf { playerBottomSheetState.progress >= 0.95f }
                }
                LaunchedEffect(useDarkTheme, playerCoversSystemBars, isFullscreenStory) {
                    setSystemBarAppearance(useDarkTheme || playerCoversSystemBars || isFullscreenStory)
                }

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(playerBottomSheetState, lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> {
                                UpdateChecker.onHostResume(this@MainActivity)
                            }
                            Lifecycle.Event.ON_STOP -> {
                                lifecycleScope.launch(Dispatchers.IO) {
                                    dataStore.edit {
                                        it[PlayerAnchorKey] = persistableAnchor(App.playerAnchorCache)
                                        it[LastSessionEndedAtKey] = System.currentTimeMillis()
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val curtainActive = curtainMode

                val irideBridgeState = remember { IrideBridgeState() }

                val playerAwareWindowInsets =
                    remember(bottomInset, dockEdgeInset, showRail, isTopLevelRoute, curtainActive, playerBottomSheetState.isDismissed, playerBottomSheetState.collapsedBound) {
                        var bottom = bottomInset
                        if (curtainActive) {
                            bottom = playerBottomSheetState.collapsedBound + 6.dp
                        } else if (!showRail) {
                            bottom += MiniPlayerHeight + FloatingPillBottomSpacing
                        } else {
                            if (!playerBottomSheetState.isDismissed) bottom += MiniPlayerHeight
                        }
                        windowsInsets
                            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
                            .add(WindowInsets(top = AppBarHeight, bottom = bottom))
                    }
                appBarScrollBehavior(
                    canScroll = {
                        !inSearchScreen &&
                            (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
                    },
                )

                val topAppBarScrollBehavior =
                    appBarScrollBehavior(
                        canScroll = {
                            !inSearchScreen &&
                                (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
                        },
                    )

                LaunchedEffect(navBackStackEntry) {
                    if ((currentRoute == Screens.Search.route || inSearchScreen) && playerBottomSheetState.progress > 0f) {
                        playerBottomSheetState.collapseSoft()
                    }
                    if (inSearchScreen) {
                        val searchQuery =
                            withContext(Dispatchers.IO) {
                                val rawQuery = navBackStackEntry?.arguments?.getString("query") ?: ""
                                try {
                                    URLDecoder.decode(rawQuery, "UTF-8")
                                } catch (e: IllegalArgumentException) {
                                    rawQuery
                                }
                            }
                        onQueryChange(
                            TextFieldValue(
                                searchQuery,
                                TextRange(searchQuery.length),
                            ),
                        )
                    } else if (navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route }) {
                        onQueryChange(TextFieldValue())
                    }

                    if (navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route }) {
                        if (navigationItems.fastAny { it.route == previousTab }) {
                            topAppBarScrollBehavior.state.resetHeightOffset()
                        }
                    }

                    topAppBarScrollBehavior.state.resetHeightOffset()

                    navController.currentBackStackEntry?.destination?.route?.let {
                        setPreviousTab(it)
                    }
                }

                LaunchedEffect(playerConnection, curtainMode) {
                    val connection = playerConnection ?: return@LaunchedEffect
                    connection.mediaMetadata.collectLatest { metadata ->
                        val mediaId = metadata?.id
                        if (curtainMode && mediaId != null &&
                            playerBottomSheetState.isDismissed
                        ) {
                            playerBottomSheetState.collapseSoft()
                        } else if (!curtainMode && metadata == null) {
                            if (!playerBottomSheetState.isDismissed) {
                                playerBottomSheetState.dismiss()
                            }
                        }
                    }
                }

                val coroutineScope = rememberCoroutineScope()
                var sharedSong: SongItem? by remember {
                    mutableStateOf(null)
                }
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) {
                    val initialPendingIntent = pendingIntent
                    if (initialPendingIntent != null) {
                        handleRecognitionIntent(initialPendingIntent, navController)
                        handleDeepLinkIntent(initialPendingIntent, navController)
                        pendingIntent = null
                    } else {
                        handleRecognitionIntent(intent, navController)
                        handleDeepLinkIntent(intent, navController)
                    }
                }

                DisposableEffect(Unit) {
                    val listener =
                        Consumer<Intent> { intent ->
                            handleRecognitionIntent(intent, navController)
                            handleDeepLinkIntent(intent, navController)
                        }

                    addOnNewIntentListener(listener)
                    onDispose { removeOnNewIntentListener(listener) }
                }

                val baseBg = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer

                val onNavItemClick: (Screens, Boolean) -> Unit =
                    remember(navController, composeNavigator, navigationItems, coroutineScope, topAppBarScrollBehavior, playerBottomSheetState) {
                        navigate@ { screen: Screens, _: Boolean ->
                            if (!composeNavigator.isAttached) return@navigate
                            if (playerBottomSheetState.isExpanded) {
                                playerBottomSheetState.collapseSoft()
                            }
                            val activeRoot = composeNavigator.backStack.value.lastOrNull { entry ->
                                navigationItems.any { it.route == entry.destination.route }
                            }?.destination?.route
                            if (activeRoot == screen.route) {
                                navController.popBackStack(screen.route, inclusive = false)
                                val targetEntry = navController.currentBackStackEntry
                                when (screen) {
                                    Screens.Search -> {
                                        val count = targetEntry?.savedStateHandle?.get<Int>("scrollToTopCount") ?: 0
                                        targetEntry?.savedStateHandle?.set("scrollToTopCount", count + 1)
                                    }
                                    Screens.Library -> targetEntry?.savedStateHandle?.set("resetLibrary", true)
                                    else -> targetEntry?.savedStateHandle?.set("scrollToTop", true)
                                }
                            } else {
                                navController.navigate(screen.route) {
                                    // Save the root too: Home can own an album/artist stack.
                                    if (activeRoot != null) {
                                        popUpTo(activeRoot) {
                                            inclusive = true
                                            saveState = true
                                        }
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            coroutineScope.launch { topAppBarScrollBehavior.state.resetHeightOffset() }
                        }
                    }

                val topNavBarController = remember(navigationItems, activeNavigationRoute, currentRoute, onNavItemClick, compactTopNavigationBar, accountImageUrl) {
                    TopNavBarController(
                        navigationItems = navigationItems,
                        currentRoute = activeNavigationRoute ?: currentRoute,
                        onItemClick = onNavItemClick,
                        compact = compactTopNavigationBar,
                        accountImageUrl = accountImageUrl,
                    )
                }
                val navigationBackdrop = rememberFrostBackdrop(
                    blurredScale = 0.5f,
                    rasterizeContent = true,
                    stableBlur = true,
                )
                val songMenuState = LocalMenuState.current
                val songMenuBackdrop = rememberFrostBackdrop(
                    blurredScale = 0.5f,
                    rasterizeContent = true,
                    stableBlur = true,
                )
                val pageNavigationAppearance = remember(navBackStackEntry) {
                    PageNavigationAppearance(navBackStackEntry?.id)
                }
                val floatingPanelAppearance = rememberFloatingPanelAppearance(pageNavigationAppearance, navigationBackdrop)
                val pageBackgroundBackdrop = rememberFrostBackdrop(
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    captureOnly = true,
                )
                // Cache the small blur steps instead of allocating a native effect on each animation frame.
                val playerPageBlurEffects = remember(density.density) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        List(21) { step ->
                            if (step == 0) null else {
                                val radius = with(density) { 5.dp.toPx() } * step / 20f
                                androidx.compose.ui.graphics.BlurEffect(
                                    radius, radius, androidx.compose.ui.graphics.TileMode.Clamp,
                                )
                            }
                        }
                    } else emptyList()
                }
                val folioDragOverlay = remember { com.mikasa.music.ui.component.IrideFolioDragOverlayState() }
                var artistTransitionTouchLocked by remember { mutableStateOf(false) }
                val folioPressIndication = com.mikasa.music.ui.component.rememberIrideFolioPressIndication()

                var topGradientScrimColor by remember {
                    mutableStateOf(Color.Black)
                }
                CompositionLocalProvider(
                    com.mikasa.music.ui.screens.LocalSystemNavigationMode provides systemNavigationMode,
                    com.mikasa.music.ui.component.LocalIrideFolioPressIndication provides folioPressIndication,
                    androidx.compose.foundation.LocalOverscrollFactory provides null,
                    com.mikasa.music.ui.component.LocalFolioDragOverlay provides folioDragOverlay,
                    LocalDatabase provides database,
                    LocalContentColor provides if (pureBlack) Color.White else contentColorFor(MaterialTheme.colorScheme.surface),
                    LocalPlayerConnection provides playerConnection,
                    LocalPlayerAwareWindowInsets provides playerAwareWindowInsets,
                    LocalDownloadUtil provides downloadUtil,
                    LocalShimmerTheme provides ShimmerTheme,
                    LocalSyncUtils provides syncUtils,
                    LocalListenTogetherManager provides listenTogetherManager,
                    LocalTopNavBarController provides topNavBarController,
                    LocalIrideFolioScrimColor provides lerp(Color.Black, topGradientScrimColor, topGradientAlpha),
                    com.mikasa.music.ui.component.LocalSharedTopGradient provides mainTopGradientEnabled,
                    LocalScreenFrostBackground provides pageBackgroundBackdrop,
                    LocalPageNavigationAppearance provides pageNavigationAppearance,
                    LocalFloatingPanelAppearance provides floatingPanelAppearance,
                    LocalIrideBottomDockMotion provides rememberIrideBottomDockMotion(),
                ) {
                    val playerScreenHeight = maxHeight
                    val floatingNavigationAlpha by remember(playerBottomSheetState, irideBridgeState) {
                        derivedStateOf {
                            if (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed) 1f
                            else irideBridgeState.miniPlayerAlpha
                        }
                    }
                    val floatingNavigationVisible = !isFullscreenStory &&
                        currentRoute != "onboarding" && floatingNavigationAlpha > 0f

                    // Capture the visible page, player and navigation before drawing any song menu.
                    Box(
                        Modifier.fillMaxSize()
                            .observeSongMenuAnchor(songMenuState)
                            .recordFrostBackdrop(
                                songMenuBackdrop,
                                enabled = songMenuState.isVisible && songMenuState.anchored,
                                trackScroll = true,
                            ),
                    ) {
                        // Blur the page itself so its rounded edges and every exposed area stay continuous.
                        Box(
                            Modifier.fillMaxSize()
                                .invalidateFrostOnChanges {
                                    playerBottomSheetState.progress
                                    folioDragOverlay.progress
                                }
                                .graphicsLayer {
                                    val playerProgress = if (curtainActive && !isFullscreenStory && currentRoute != "onboarding") {
                                        iridePlayerExpansionPhase(playerBottomSheetState.progress)
                                    } else 0f
                                    val progress = maxOf(playerProgress, folioDragOverlay.progress)
                                    renderEffect = playerPageBlurEffects.getOrNull((progress * 20f).toInt())
                                    alpha = 1f - 0.14f * progress
                                }
                                .recordFrostBackdrop(navigationBackdrop, trackScroll = true)
                        ) {
                            Scaffold(
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                // Folio pages own their transparent title and controls.
                                topBar = {},
                                bottomBar = {
                                    if (!curtainMode && !isFullscreenStory && currentRoute != "onboarding" && !playerBottomSheetState.isDismissed) {
                                        BottomSheetPlayer(
                                            state = playerBottomSheetState,
                                            navController = navController,
                                            pureBlack = pureBlack,
                                            showPeekContent = showRail,
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize(),
                            ) {
                                Row(Modifier.fillMaxSize()) {
                                    val onRailSearchLongClick: () -> Unit =
                                        remember(navController) {
                                            {
                                                navController.navigate("recognition") {
                                                    launchSingleTop = true
                                                }
                                            }
                                        }

                                    if (showRail && !isFullscreenStory && currentRoute != "onboarding") {
                                        AppNavigationRail(
                                            navigationItems = navigationItems,
                                            currentRoute = activeNavigationRoute ?: currentRoute,
                                            onItemClick = onNavItemClick,
                                            pureBlack = pureBlack,
                                            onSearchLongClick = onRailSearchLongClick,
                                            accountImageUrl = accountImageUrl,
                                        )
                                    }
                                    Box(
                                        Modifier
                                            .weight(1f),
                                    ) {
                                        Box(
                                            Modifier.fillMaxSize()
                                                .background(Color.Black)
                                                .recordFrostBackdrop(pageBackgroundBackdrop),
                                        ) {
                                            TopScreenGradientBackground(
                                                sharedBackground = true,
                                                mediaMetadata = topGradientMediaMetadata,
                                                playerBackground = playerBackgroundStyle,
                                                onTopColorChanged = { topGradientScrimColor = it },
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .graphicsLayer { alpha = topGradientAlpha },
                                            )
                                        }

                                        val onboardingCompleted = remember { dataStore[OnboardingCompletedKey] ?: false }

                                        fun topLevelIndex(route: String?) = navigationItems.indexOfFirst { it.route == route }

                                        val navAnimationsEnabled = !rememberReducedMotion()
                                        val navCrossfadeDuration = if (navAnimationsEnabled) IrideMotion.Short else 0

                                        IrideArtistNavigationTransitions(
                                            navController,
                                            onTouchLockChanged = { artistTransitionTouchLocked = it },
                                        ) {
                                            val portraitNavigation = LocalArtistPortraitNavigation.current
                                            val collectionNavigation = LocalCollectionExpansionNavigation.current
                                            NavHost(
                                                navController = navController,
                                                startDestination =
                                                    if (!onboardingCompleted) {
                                                        "onboarding"
                                                    } else {
                                                        when (tabOpenedFromShortcut ?: defaultOpenTab) {
                                                            NavigationTab.HOME -> Screens.Home
                                                            NavigationTab.LIBRARY -> Screens.Library
                                                            else -> Screens.Home
                                                        }.route
                                                    },
                                                enterTransition = {
                                                    if (portraitNavigation?.isPair(initialState, targetState) == true || collectionNavigation?.isPair(initialState, targetState) == true) {
                                                        EnterTransition.None
                                                    } else if (initialState.destination.route == Screens.Home.route &&
                                                        targetState.destination.route?.startsWith("artist/{artistId}?") == true &&
                                                        targetState.arguments?.getString("portraitSource") != null
                                                    ) {
                                                        EnterTransition.None
                                                    } else {
                                                        fadeIn(tween(navCrossfadeDuration, easing = IrideMotion.EaseOutQuart))
                                                    }
                                                },
                                                exitTransition = {
                                                    if (portraitNavigation?.isPair(initialState, targetState) == true || collectionNavigation?.isPair(initialState, targetState) == true) {
                                                        ExitTransition.None
                                                    } else if (initialState.destination.route == Screens.Home.route &&
                                                        targetState.destination.route?.startsWith("artist/{artistId}?") == true &&
                                                        targetState.arguments?.getString("portraitSource") != null
                                                    ) {
                                                        ExitTransition.None
                                                    } else {
                                                        fadeOut(tween(navCrossfadeDuration, easing = IrideMotion.EaseOutQuart))
                                                    }
                                                },
                                                popEnterTransition = {
                                                    if (portraitNavigation?.isPair(initialState, targetState) == true || collectionNavigation?.isPair(initialState, targetState) == true) {
                                                        EnterTransition.None
                                                    } else if (targetState.destination.route == Screens.Home.route &&
                                                        initialState.destination.route?.startsWith("artist/{artistId}?") == true &&
                                                        initialState.arguments?.getString("portraitSource") != null
                                                    ) {
                                                        EnterTransition.None
                                                    } else {
                                                        fadeIn(tween(navCrossfadeDuration, easing = IrideMotion.EaseOutQuart))
                                                    }
                                                },
                                                popExitTransition = {
                                                    if (portraitNavigation?.isPair(initialState, targetState) == true || collectionNavigation?.isPair(initialState, targetState) == true) {
                                                        ExitTransition.None
                                                    } else if (targetState.destination.route == Screens.Home.route &&
                                                        initialState.destination.route?.startsWith("artist/{artistId}?") == true &&
                                                        initialState.arguments?.getString("portraitSource") != null
                                                    ) {
                                                        ExitTransition.None
                                                    } else {
                                                        fadeOut(tween(navCrossfadeDuration, easing = IrideMotion.EaseOutQuart))
                                                    }
                                                },
                                                modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                                            ) {
                                                NavigationBuilder(
                                                    navController = navController,
                                                    scrollBehavior = topAppBarScrollBehavior,
                                                    latestVersionName = latestVersionName,
                                                    activity = this@MainActivity,
                                                    snackbarHostState = snackbarHostState,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // One surface contains the player row, divider and all navigation tabs.
                        if (curtainActive && !isFullscreenStory && currentRoute != "onboarding") {
                            FrostedPlayerNavigationBackdrop(
                                collapsedHeight = dockEdgeInset + collapsedDockHeight,
                                panelHeight = if (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed) {
                                    dockEdgeInset + collapsedDockHeight
                                } else playerBottomSheetState.value,
                                expansion = playerBottomSheetState.progress,
                                dividerAlpha = floatingNavigationAlpha * playerDockFraction,
                                playerVisibility = playerDockFraction,
                                backdrop = navigationBackdrop,
                                contentColor = floatingPanelAppearance.contentColor,
                                backgroundColor = floatingPanelAppearance.backgroundColor,
                                surfaceAlpha = floatingPanelAppearance.surfaceAlpha,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter),
                            )
                        }


                        if (curtainActive && !isFullscreenStory && currentRoute != "onboarding") {
                            if (playerBottomSheetState.progress > 0f) {
                                val closePlayerDescription = stringResource(R.string.mp3_close)
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(playerTopPeek)
                                        .semantics { contentDescription = closePlayerDescription }
                                        .draggable(
                                            state = playerBottomSheetState,
                                            orientation = Orientation.Vertical,
                                            onDragStopped = { velocity -> playerBottomSheetState.performFling(-velocity, null) },
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = playerBottomSheetState::collapseSoft,
                                        ),
                                ) {}
                            }
                            if (playerDockFraction > 0f) {
                                BottomSheetPlayer(
                                    state = playerBottomSheetState,
                                    navController = navController,
                                    pureBlack = pureBlack,
                                    showPeekContent = showRail,
                                    bridgeState = irideBridgeState,
                                    expandedTopInset = playerTopPeek,
                                    modifier = Modifier.graphicsLayer { alpha = playerDockFraction },
                                )
                            }
                            IrideMp3PlayerHandle(
                                state = playerBottomSheetState,
                                screenHeight = playerScreenHeight,
                                isExpandable = topGradientMediaMetadata != null,
                                contentColor = floatingPanelAppearance.contentColor,
                                handleAlpha = ((playerBottomSheetState.progress - 0.65f) / 0.3f).coerceIn(0f, 1f),
                            )
                        }

                        // Navigation stays above the collapsed player's touch layer; menus stay above both.
                        if (currentRoute != "onboarding") {
                            FloatingBottomNavigation(
                                navigationItems = navigationItems,
                                currentRoute = activeNavigationRoute ?: currentRoute,
                                onItemClick = onNavItemClick,
                                contentColor = floatingPanelAppearance.contentColor,
                                visible = floatingNavigationVisible,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = dockEdgeInset)
                                    .height(FloatingBottomNavigationHeight)
                                    .graphicsLayer {
                                        alpha = floatingNavigationAlpha
                                    },
                            )
                        }
                    }

                    val playerFooterHeight = if (playerBottomSheetState.isDismissed) {
                        bottomInset
                    } else playerBottomSheetState.collapsedBound
                    val songMenuFooterHeight = if (floatingNavigationVisible) {
                        maxOf(
                            playerFooterHeight,
                            dockEdgeInset + FloatingBottomNavigationHeight,
                        )
                    } else playerFooterHeight
                    CompositionLocalProvider(
                        LocalScreenFrostBackdrop provides songMenuBackdrop,
                        LocalSongMenuFooterHeight provides songMenuFooterHeight,
                    ) {
                        BottomSheetMenu(
                            state = LocalMenuState.current,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }

                    BottomSheetPage(
                        state = LocalBottomSheetPageState.current,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )

                    sharedSong?.let { song ->
                        playerConnection?.let {
                            IrideFolioDialog(onDismissRequest = { sharedSong = null }) {

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        YouTubeSongMenu(
                                            song = song,
                                            navController = navController,
                                            onDismiss = { sharedSong = null },
                                        )
                                    }

                            }
                        }
                    }

                    val updateCheckerState by UpdateChecker.modalState.collectAsStateWithLifecycle()
                    if (updateCheckerState is UpdateModalState.Hidden) {
                        UpdateAvailableDialog(
                            state = updateState,
                            onDownloadNow = { mainViewModel.downloadUpdate(it) },
                            onInstallNow = { mainViewModel.installUpdate() },
                            onRemindLater = { mainViewModel.remindMeLater() },
                            onDismissError = { mainViewModel.dismissError() },
                        )
                    }
                    UpdateCheckerModal(
                        state = updateCheckerState,
                        onUpdateNow = { UpdateChecker.startDownload(this@MainActivity) },
                        onInstallNow = { UpdateChecker.installPendingApk(this@MainActivity) },
                    )

                    // GitHub-Releases sideload dialog; suppressed while the
                    // legacy manual-check modal above is on screen.
                    if (updateCheckerState is UpdateModalState.Hidden) {
                        MikasaGitHubUpdateDialog()
                    }

                    DebugBubble()
                    if (artistTransitionTouchLocked) {
                        androidx.activity.compose.BackHandler { }
                        Box(
                            Modifier.fillMaxSize().pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        awaitPointerEvent().changes.forEach { it.consume() }
                                    }
                                }
                            },
                        )
                    }
                }
            }
            com.mikasa.music.ui.screens.DeviceExperienceGate(systemNavigationMode)
        }
    }

    /**
     * Handles the ACTION_RECOGNITION intent sent from the Music Recognizer Widget.
     * Always navigates to the recognition screen to show the result.
     */
    private fun handleRecognitionIntent(
        intent: Intent,
        navController: NavHostController,
    ) {
        if (intent.action != ACTION_RECOGNITION) return
        val autoStart = intent.getBooleanExtra(EXTRA_AUTO_START_RECOGNITION, false)
        intent.action = null
        intent.removeExtra(EXTRA_AUTO_START_RECOGNITION)
        navController.navigate(if (autoStart) "recognition?autoStart=true" else "recognition") {
            launchSingleTop = true
        }
    }

    private fun handleDeepLinkIntent(
        intent: Intent,
        navController: NavHostController,
    ) {
        val uri = intent.data ?: intent.extras?.getString(Intent.EXTRA_TEXT)?.toUri() ?: return
        intent.data = null
        intent.removeExtra(Intent.EXTRA_TEXT)
        val coroutineScope = lifecycle.coroutineScope

        val listenCode =
            uri.getQueryParameter("code")
                ?: uri.getQueryParameter("room")
                ?: uri.pathSegments.getOrNull(1)
        val isListenLink = uri.pathSegments.firstOrNull() == "listen" || uri.host?.equals("listen", ignoreCase = true) == true
        if (!listenCode.isNullOrBlank() && isListenLink) {
            val username = dataStore.get(ListenTogetherUsernameKey, "").ifBlank { "Guest" }
            listenTogetherManager.joinRoom(listenCode, username)
            return
        }

        when (val path = uri.pathSegments.firstOrNull()) {
            "playlist" -> {
                uri.getQueryParameter("list")?.let { playlistId ->
                    if (playlistId.startsWith("OLAK5uy_")) {
                        coroutineScope.launch(Dispatchers.IO) {
                            YouTube
                                .albumSongs(playlistId)
                                .onSuccess { songs ->
                                    val browseId =
                                        songs.firstOrNull()?.album?.id?.takeIf { it.isNotEmpty() }
                                            ?: com.iride.innertube.YouTube.albumSongs(playlistId)
                                                .getOrNull()
                                                ?.firstOrNull()
                                                ?.album
                                                ?.id
                                    browseId?.takeIf { it.isNotEmpty() }?.let { resolvedId ->
                                        withContext(Dispatchers.Main) {
                                            navController.navigate("album/$resolvedId")
                                        }
                                    }
                                }.onFailure { reportException(it) }
                        }
                    } else {
                        navController.navigate("online_playlist/$playlistId")
                    }
                }
            }

            "browse" -> {
                uri.lastPathSegment?.let { browseId ->
                    navController.navigate("album/$browseId")
                }
            }

            "channel", "c" -> {
                uri.lastPathSegment?.let { artistId ->
                    navController.navigate("artist/$artistId")
                }
            }

            "search" -> {
                uri.getQueryParameter("q")?.let {
                    navController.navigate("search/${URLEncoder.encode(it, "UTF-8")}")
                }
            }

            else -> {
                val videoId =
                    when {
                        path == "watch" -> uri.getQueryParameter("v")
                        uri.host == "youtu.be" -> uri.pathSegments.firstOrNull()
                        else -> null
                    }

                val playlistId = uri.getQueryParameter("list")

                if (videoId != null) {
                    coroutineScope.launch(Dispatchers.IO) {
                        YouTube
                            .queue(listOf(videoId), playlistId)
                            .onSuccess { queue ->
                                withContext(Dispatchers.Main) {
                                    playerConnection?.playQueue(
                                        YouTubeQueue(
                                            WatchEndpoint(videoId = queue.firstOrNull()?.id, playlistId = playlistId),
                                            queue.firstOrNull()?.toMediaMetadata(),
                                        ),
                                    )
                                }
                            }.onFailure {
                                reportException(it)
                            }
                    }
                } else if (playlistId != null) {
                    coroutineScope.launch(Dispatchers.IO) {
                        YouTube
                            .queue(null, playlistId)
                            .onSuccess { queue ->
                                val firstItem = queue.firstOrNull()
                                withContext(Dispatchers.Main) {
                                    playerConnection?.playQueue(
                                        YouTubeQueue(
                                            WatchEndpoint(videoId = firstItem?.id, playlistId = playlistId),
                                            firstItem?.toMediaMetadata(),
                                        ),
                                    )
                                }
                            }.onFailure {
                                reportException(it)
                            }
                    }
                }
            }
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun setSystemBarAppearance(isDark: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView.rootView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            window.statusBarColor = (if (isDark) Color.Transparent else Color.Black.copy(alpha = 0.2f)).toArgb()
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            window.navigationBarColor = (if (isDark) Color.Transparent else Color.Black.copy(alpha = 0.2f)).toArgb()
        }
    }
}

val LocalDatabase = staticCompositionLocalOf<MusicDatabase> { error("No database provided") }
val LocalPlayerConnection = compositionLocalOf<PlayerConnection?> { error("No PlayerConnection provided") }
val LocalPlayerAwareWindowInsets = compositionLocalOf<WindowInsets> { error("No WindowInsets provided") }
val LocalDownloadUtil = staticCompositionLocalOf<DownloadUtil> { error("No DownloadUtil provided") }
val LocalSyncUtils = staticCompositionLocalOf<SyncUtils> { error("No SyncUtils provided") }
val LocalListenTogetherManager = staticCompositionLocalOf<com.mikasa.music.listentogether.ListenTogetherManager?> { null }
val LocalIsPlayerExpanded = compositionLocalOf { false }

data class TopNavBarController(
    val navigationItems: List<Screens>,
    val currentRoute: String?,
    val onItemClick: (Screens, Boolean) -> Unit,
    val compact: Boolean = false,
    val accountImageUrl: String? = null,
)
val LocalTopNavBarController = compositionLocalOf<TopNavBarController?> { null }


@Composable
private fun UpdateCheckerModal(
    state: UpdateModalState,
    onUpdateNow: () -> Unit,
    onInstallNow: () -> Unit,
) {
    if (state is UpdateModalState.Hidden) return

    val context = LocalContext.current
    val launcherBitmap = remember(context) {
        runCatching {
            context.applicationInfo.loadIcon(context.packageManager).toBitmap(width = 128, height = 128).asImageBitmap()
        }.getOrNull()
    }

    val version = when (state) {
        is UpdateModalState.Available -> state.updateInfo.latestVersion
        is UpdateModalState.Downloading -> state.updateInfo.latestVersion
        is UpdateModalState.ReadyToInstall -> state.updateInfo.latestVersion
        is UpdateModalState.Error -> state.updateInfo.latestVersion
        UpdateModalState.Hidden -> ""
    }
    val changelog = when (state) {
        is UpdateModalState.Available -> state.updateInfo.changelogLine
        is UpdateModalState.Downloading -> state.updateInfo.changelogLine
        is UpdateModalState.ReadyToInstall -> state.updateInfo.changelogLine
        is UpdateModalState.Error -> state.updateInfo.changelogLine
        UpdateModalState.Hidden -> ""
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF121212),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF262626)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (launcherBitmap != null) {
                    Image(
                        bitmap = launcherBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = "Update Available",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF22C55E).copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.38f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E)),
                        )
                        Text(
                            text = "v$version",
                            color = Color(0xFF4ADE80),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = changelog,
                    color = Color(0xFFB3B3B3),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                when (state) {
                    is UpdateModalState.Downloading -> {
                        Spacer(modifier = Modifier.height(18.dp))
                        if (state.totalBytes > 0L) {
                            LinearProgressIndicator(
                                progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = Color(0xFF22C55E),
                                trackColor = Color(0xFF262626),
                                strokeCap = StrokeCap.Round,
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = Color(0xFF22C55E),
                                trackColor = Color(0xFF262626),
                                strokeCap = StrokeCap.Round,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val downloadedMb = state.downloadedBytes / (1024f * 1024f)
                        val totalMb = state.totalBytes / (1024f * 1024f)
                        val statusLabel = if (state.totalBytes > 0L) {
                            "${state.progressPercent}%  •  ${"%.1f".format(downloadedMb)} / ${"%.1f".format(totalMb)} MB"
                        } else {
                            "Downloading ${"%.1f".format(downloadedMb)} MB..."
                        }
                        Text(
                            text = statusLabel,
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                    }

                    is UpdateModalState.Error -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = state.message,
                            color = Color(0xFFF87171),
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    else -> Unit
                }

                Spacer(modifier = Modifier.height(20.dp))

                val (buttonText, buttonEnabled, buttonAction) = when (state) {
                    is UpdateModalState.Available -> Triple("Update Now", true, onUpdateNow)
                    is UpdateModalState.Downloading -> Triple("Downloading ${state.progressPercent}%", false, {})
                    is UpdateModalState.ReadyToInstall -> Triple(
                        if (state.needsInstallPermission) "Allow & Install" else "Install Now",
                        true,
                        onInstallNow,
                    )
                    is UpdateModalState.Error -> Triple("Retry Download", true, onUpdateNow)
                    UpdateModalState.Hidden -> Triple("", false, {})
                }

                Button(
                    onClick = buttonAction,
                    enabled = buttonEnabled,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black,
                        disabledContainerColor = Color(0xFF262626),
                        disabledContentColor = Color(0xFF9CA3AF),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
