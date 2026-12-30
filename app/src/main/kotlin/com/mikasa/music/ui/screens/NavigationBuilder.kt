package com.mikasa.music.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.CompositionLocalProvider
import com.mikasa.music.ui.component.LocalAnimatedVisibilityScope
import com.mikasa.music.ui.component.CollectionExpansionPage
import com.mikasa.music.ui.component.LocalCollectionSourceEntry
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.navArgument
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.mikasa.music.constants.PureBlackKey
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.repository.ChartPlaylistIdentity
import com.mikasa.music.ui.component.IrideArtistPageSurface
import com.mikasa.music.ui.screens.artist.ArtistAlbumsScreen
import com.mikasa.music.ui.screens.artist.ArtistDiscographyScreen
import com.mikasa.music.ui.screens.artist.ArtistGameScreen
import com.mikasa.music.ui.screens.artist.ArtistItemsScreen
import com.mikasa.music.ui.screens.artist.ArtistScreen
import com.mikasa.music.ui.screens.artist.ArtistSongsScreen
import com.mikasa.music.ui.screens.equalizer.EqEditorScreen
import com.mikasa.music.ui.screens.library.LibraryCategory
import com.mikasa.music.ui.screens.library.LibraryScreen
import com.mikasa.music.ui.screens.playlist.AutoPlaylistScreen
import com.mikasa.music.ui.screens.playlist.DailyChartScreen
import com.mikasa.music.ui.screens.playlist.DailyChartsWorldScreen
import com.mikasa.music.ui.screens.playlist.LocalPlaylistScreen
import com.mikasa.music.ui.screens.playlist.OnlinePlaylistScreen
import com.mikasa.music.ui.screens.playlist.TopPlaylistScreen
import com.mikasa.music.ui.screens.podcast.OnlinePodcastScreen
import com.mikasa.music.ui.screens.recognition.RecognitionHistoryScreen
import com.mikasa.music.ui.screens.recognition.RecognitionScreen
import com.mikasa.music.ui.screens.search.OnlineSearchResult
import com.mikasa.music.ui.screens.search.SearchScreen
import com.mikasa.music.ui.screens.search.RockModuleScreen
import com.mikasa.music.ui.screens.settings.AboutScreen
import com.mikasa.music.ui.screens.settings.AiSettings
import com.mikasa.music.ui.screens.settings.AndroidAutoSettings
import com.mikasa.music.ui.screens.settings.BackupAndRestore
import com.mikasa.music.ui.screens.settings.ContentSettings
import com.mikasa.music.ui.screens.settings.DesignTestScreen
import com.mikasa.music.ui.screens.settings.DiscordLoginScreen
import com.mikasa.music.ui.screens.settings.InterfaceSettings
import com.mikasa.music.ui.screens.settings.PlayerSettings
import com.mikasa.music.ui.screens.settings.MyAccountScreen
import com.mikasa.music.ui.screens.settings.NotesScreen
import com.mikasa.music.ui.screens.settings.PrivacySettings
import com.mikasa.music.ui.screens.settings.ProfilePhotoScreen
import com.mikasa.music.ui.screens.settings.RomanizationSettings
import com.mikasa.music.ui.screens.settings.SettingsScreen
import com.mikasa.music.ui.screens.settings.TileNavigationPanel
import com.mikasa.music.ui.screens.settings.isSettingsRoute
import com.mikasa.music.ui.screens.settings.UnifiedSettingsHubScreen
import com.mikasa.music.ui.screens.settings.StorageSettings
import com.mikasa.music.ui.screens.settings.UpdaterScreen
import com.mikasa.music.ui.screens.SpotifyImportScreen
import com.mikasa.music.ui.screens.settings.integrations.DiscordSettings
import com.mikasa.music.ui.screens.settings.integrations.IntegrationScreen
import com.mikasa.music.ui.screens.settings.integrations.LastFMSettings
import com.mikasa.music.ui.screens.settings.integrations.ListenTogetherSettings
import com.mikasa.music.ui.screens.wrapped.WrappedScreen
import com.mikasa.music.ui.screens.GenresScreen
import com.mikasa.music.ui.screens.IrideScreen
import com.mikasa.music.utils.rememberPreference
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.NavigationBuilder(
    navController: NavHostController,
    scrollBehavior: TopAppBarScrollBehavior,
    latestVersionName: String,
    activity: Activity,
    snackbarHostState: SnackbarHostState,
) {
    portraitComposable(AppRoutes.ONBOARDING) {
        OnboardingScreen(navController = navController)
    }

    portraitComposable(Screens.Home.route) {
        CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
            HomeScreen(navController = navController, snackbarHostState = snackbarHostState)
        }
    }

    portraitComposable(
        route = Screens.Search.route,
    ) { backStackEntry ->
        val pureBlackEnabled by rememberPreference(PureBlackKey, defaultValue = false)
        val useDarkTheme = true
        val pureBlack = remember(pureBlackEnabled, useDarkTheme) {
            pureBlackEnabled && useDarkTheme
        }

        SearchScreen(
            navController = navController,
            pureBlack = pureBlack,
            savedStateHandle = backStackEntry.savedStateHandle
        )
    }

    portraitComposable(Screens.Library.route) {
        LibraryScreen(navController)
    }

    portraitComposable(Screens.ListenTogether.route) {
        ListenTogetherScreen(navController, showTopBar = false)
    }

    portraitComposable(route = AppRoutes.LISTEN_TOGETHER_FROM_TOPBAR) {
        ListenTogetherScreen(navController, showTopBar = true)
    }

    portraitComposable(AppRoutes.HISTORY) { HistoryScreen(navController) }
    // Redirect restored navigation state from the retired News tab.
    portraitComposable("new_releases") {
        LaunchedEffect(Unit) {
            navController.navigate(Screens.Home.route) {
                popUpTo("new_releases") { inclusive = true }
                launchSingleTop = true
            }
        }
    }
    portraitComposable("all_charts") { com.mikasa.music.ui.screens.playlist.AllChartsScreen(navController) }
    portraitComposable("stats") { StatsScreen(navController) }
    dialog(
        route = "reverie/{month}",
        arguments = listOf(navArgument("month") { type = NavType.StringType }),
        dialogProperties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = false,
        ),
    ) { entry ->
        val month = entry.arguments?.getString("month")?.let { value ->
            runCatching { java.time.YearMonth.parse(value) }.getOrNull()
        }
        if (month != null) {
            ReverieScreen(navController, month)
        } else {
            LaunchedEffect(Unit) { navController.navigateUp() }
        }
    }
    portraitComposable("notes") { NotesScreen(navController) }
    portraitComposable("iride") {
        var readyToAnimate by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { delay(320); readyToAnimate = true }
        IrideScreen(navController, readyToAnimate = readyToAnimate)
    }
    portraitComposable(
        route = "video_player/{videoId}?title={title}",
        arguments = listOf(
            navArgument("videoId") { type = NavType.StringType },
            navArgument("title") { type = NavType.StringType; nullable = true },
        )
    ) {
        VideoPlayerScreen(
            navController = navController,
            videoId = it.arguments?.getString("videoId").orEmpty(),
            initialTitle = it.arguments?.getString("title"),
        )
    }
    portraitComposable("mood_and_genres") { MoodAndGenresScreen(navController) }
    portraitComposable("genres_screen") { GenresScreen(navController = navController) }
    portraitComposable("rock_module") { RockModuleScreen(navController = navController) }
    portraitComposable(AppRoutes.ACCOUNT) { AccountScreen(navController) }

    portraitComposable(
        route = "browse/{browseId}",
        arguments = listOf(navArgument("browseId") { type = NavType.StringType })
    ) {
        BrowseScreen(
            navController,
            it.arguments?.getString("browseId")
        )
    }

    portraitComposable(
        route = "search/{query}",
        arguments = listOf(navArgument("query") { type = NavType.StringType }),
    ) { backStackEntry ->
        OnlineSearchResult(
            navController = navController,
            savedStateHandle = backStackEntry.savedStateHandle
        )
    }

    portraitComposable(
        route = "album/{albumId}",
        arguments = listOf(navArgument("albumId") { type = NavType.StringType })
    ) {
        AlbumScreen(navController)
    }

    portraitComposable(
        route = "artist/{artistId}?isPodcastChannel={isPodcastChannel}&portraitSource={portraitSource}",
        arguments = listOf(
            navArgument("artistId") { type = NavType.StringType },
            navArgument("isPodcastChannel") { type = NavType.BoolType; defaultValue = false },
            navArgument("portraitSource") { type = NavType.StringType; nullable = true; defaultValue = null },
        )
    ) {
        CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
            ArtistScreen(navController, portraitSourceKey = it.arguments?.getString("portraitSource"))
        }
    }

    portraitComposable(
        route = "artist/{artistId}/songs",
        arguments = listOf(navArgument("artistId") { type = NavType.StringType })
    ) { entry ->
        IrideArtistPageSurface(requireNotNull(entry.arguments?.getString("artistId"))) {
            ArtistSongsScreen(navController)
        }
    }

    portraitComposable(
        route = "artist/{artistId}/game",
        arguments = listOf(navArgument("artistId") { type = NavType.StringType })
    ) { entry ->
        IrideArtistPageSurface(requireNotNull(entry.arguments?.getString("artistId"))) {
            ArtistGameScreen(navController)
        }
    }

    portraitComposable(
        route = "artist/{artistId}/albums",
        arguments = listOf(navArgument("artistId") { type = NavType.StringType })
    ) { entry ->
        IrideArtistPageSurface(requireNotNull(entry.arguments?.getString("artistId"))) {
            ArtistAlbumsScreen(navController, scrollBehavior)
        }
    }

    portraitComposable(
        route = "artist/{artistId}/discography",
        arguments = listOf(navArgument("artistId") { type = NavType.StringType })
    ) { entry ->
        IrideArtistPageSurface(requireNotNull(entry.arguments?.getString("artistId"))) {
            ArtistDiscographyScreen(navController)
        }
    }

    portraitComposable(
        route = "artist/{artistId}/items?browseId={browseId}?params={params}",
        arguments = listOf(
            navArgument("artistId") { type = NavType.StringType },
            navArgument("browseId") { type = NavType.StringType; nullable = true },
            navArgument("params") { type = NavType.StringType; nullable = true }
        )
    ) { entry ->
        IrideArtistPageSurface(requireNotNull(entry.arguments?.getString("artistId"))) {
            ArtistItemsScreen(navController)
        }
    }

    portraitComposable(AppRoutes.DAILY_CHARTS) {
        DailyChartsWorldScreen(navController)
    }

    portraitComposable(
        route = "new_releases_chart/{market}",
        arguments = listOf(navArgument("market") { type = NavType.StringType }),
    ) {
        DailyChartScreen(navController, englishTitle = true)
    }

    portraitComposable(
        route = "daily_chart/{market}",
        arguments = listOf(navArgument("market") { type = NavType.StringType }),
    ) {
        DailyChartScreen(navController)
    }

    portraitComposable(
        route = "online_playlist/{playlistId}",
        arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
    ) {
        OnlinePlaylistScreen(navController)
    }

    portraitComposable(
        route = "online_podcast/{podcastId}",
        arguments = listOf(navArgument("podcastId") { type = NavType.StringType })
    ) {
        OnlinePodcastScreen(navController, scrollBehavior)
    }

    portraitComposable(
        route = "local_playlist/{playlistId}",
        arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
    ) { backStackEntry ->
        val market = ChartPlaylistIdentity.market(backStackEntry.arguments?.getString("playlistId").orEmpty())
        if (market == null) {
            LocalPlaylistScreen(navController)
        } else {
            LaunchedEffect(backStackEntry.id) {
                if (navController.currentBackStackEntry == backStackEntry) {
                    navController.navigate("new_releases_chart/${market.code}") {
                        popUpTo(backStackEntry.destination.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    portraitComposable(
        route = "auto_playlist/{playlist}",
        arguments = listOf(navArgument("playlist") { type = NavType.StringType })
    ) {
        AutoPlaylistScreen(navController)
    }

    portraitComposable(
        route = "cache_playlist/{playlist}",
        arguments = listOf(navArgument("playlist") { type = NavType.StringType })
    ) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.CACHE, initialCache = true)
    }

    portraitComposable(
        route = "top_playlist/{top}",
        arguments = listOf(navArgument("top") { type = NavType.StringType })
    ) {
        TopPlaylistScreen(navController)
    }

    portraitComposable(
        route = "youtube_browse/{browseId}?params={params}",
        arguments = listOf(
            navArgument("browseId") { type = NavType.StringType; nullable = true },
            navArgument("params") { type = NavType.StringType; nullable = true }
        )
    ) {
        YouTubeBrowseScreen(navController)
    }

    portraitComposable(
        route = "settings_hub?section={section}",
        arguments = listOf(
            navArgument("section") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        ),
    ) { entry ->
        UnifiedSettingsHubScreen(
            navController = navController,
            initialSection = entry.arguments?.getString("section"),
        )
    }

    portraitComposable(AppRoutes.SETTINGS) {
        SettingsScreen(navController, latestVersionName, activity, snackbarHostState)
    }

    portraitComposable(AppRoutes.SETTINGS_MY_ACCOUNT) {
        MyAccountScreen(navController)
    }

    portraitComposable(AppRoutes.MUSIC_IMPORT) {
        MusicImportScreen(navController)
    }

    portraitComposable(AppRoutes.APPLE_MUSIC_IMPORT) {
        AppleMusicImportScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_INTERFACE) {
        InterfaceSettings(navController, activity)
    }

    portraitComposable(AppRoutes.SETTINGS_CONTENT) {
        ContentSettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_CONTENT_DESIGN_TEST) {
        DesignTestScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_CONTENT_ROMANIZATION) {
        RomanizationSettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_AI) {
        AiSettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_PLAYER) {
        PlayerSettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_STORAGE) {
        StorageSettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_PRIVACY) {
        PrivacySettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_BACKUP_RESTORE) {
        BackupAndRestore(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_INTEGRATIONS) {
        IntegrationScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_INTEGRATIONS_DISCORD) {
        DiscordSettings(navController, snackbarHostState)
    }

    portraitComposable(AppRoutes.SETTINGS_INTEGRATIONS_LASTFM) {
        LastFMSettings(navController)
    }

    portraitComposable(route = AppRoutes.SETTINGS_INTEGRATIONS_LISTEN_TOGETHER) {
        ListenTogetherSettings(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_DISCORD_LOGIN) {
        DiscordLoginScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_UPDATER) {
        UpdaterScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_ABOUT) {
        AboutScreen(navController)
    }
    portraitComposable(AppRoutes.SETTINGS_PROFILE_PHOTO) {
        ProfilePhotoScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_EQUALIZER) {
        EqEditorScreen(navController)
    }

    portraitComposable(AppRoutes.LOGIN) {
        LoginScreen(navController)
    }

    portraitComposable(AppRoutes.WRAPPED) {
        WrappedScreen(navController)
    }

    portraitComposable(
        route = "recognition?autoStart={autoStart}",
        arguments = listOf(navArgument("autoStart") { type = NavType.BoolType; defaultValue = false })
    ) {
        RecognitionScreen(navController, it.arguments?.getBoolean("autoStart") ?: false)
    }

    portraitComposable(AppRoutes.RECOGNITION_HISTORY) {
        RecognitionHistoryScreen(navController)
    }

    portraitComposable(AppRoutes.SETTINGS_ANDROID_AUTO) {
        AndroidAutoSettings(navController, scrollBehavior)
    }

    portraitComposable(AppRoutes.SPOTIFY_IMPORT) {
        SpotifyImportScreen(navController = navController)
    }

    portraitComposable(AppRoutes.LIBRARY_PLAYLISTS) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.PLAYLISTS)
    }
    portraitComposable(AppRoutes.LIBRARY_SONGS) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.SONGS)
    }
    portraitComposable(AppRoutes.LIBRARY_SONGS_LOCAL) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.LOCAL_SONGS)
    }
    portraitComposable(AppRoutes.LIBRARY_ALBUMS) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.ALBUMS)
    }
    portraitComposable(AppRoutes.LIBRARY_ARTISTS) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.ARTISTS)
    }
    portraitComposable(AppRoutes.LIBRARY_PLAYLISTS_OFFLINE) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.PLAYLISTS, initialOffline = true)
    }
    portraitComposable(AppRoutes.LIBRARY_SONGS_OFFLINE) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.SONGS, initialOffline = true)
    }
    portraitComposable(AppRoutes.LIBRARY_ALBUMS_OFFLINE) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.ALBUMS, initialOffline = true)
    }
    portraitComposable(AppRoutes.LIBRARY_ARTISTS_OFFLINE) {
        LibraryScreen(navController = navController, initialCategory = LibraryCategory.ARTISTS, initialOffline = true)
    }
    registerEngineRoutes(navController = navController)
}

private fun NavGraphBuilder.portraitComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedVisibilityScope.(NavBackStackEntry) -> Unit,
) {
    composable(route = route, arguments = arguments) { entry ->
        val animatedScope = this
        CompositionLocalProvider(LocalAnimatedVisibilityScope provides animatedScope, LocalCollectionSourceEntry provides entry.id) {
            CollectionExpansionPage(entry) {
                if (entry.destination.route.isSettingsRoute()) {
                    animatedScope.TileNavigationPanel(route = route) {
                        content(animatedScope, entry)
                    }
                } else {
                    content(animatedScope, entry)
                }
            }
        }
    }
}

