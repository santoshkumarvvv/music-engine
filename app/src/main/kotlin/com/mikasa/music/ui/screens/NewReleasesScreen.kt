package com.mikasa.music.ui.screens

import com.mikasa.music.navigation.AppRoutes
import android.text.format.DateFormat
import androidx.compose.ui.platform.LocalConfiguration
import com.mikasa.music.ui.component.mikasaFolioCombinedClickable
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.YTItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.WatchEndpoint
import com.mikasa.music.LocalListenTogetherManager
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.R
import com.mikasa.music.discovery.NewRelease
import com.mikasa.music.discovery.NewReleaseKind
import com.mikasa.music.discovery.NewReleaseSection
import com.mikasa.music.discovery.NewReleaseSectionLabelKind
import com.mikasa.music.discovery.NewReleaseSectionLabelPolicy
import com.mikasa.music.models.toMediaMetadata
import com.mikasa.music.playback.queues.YouTubeQueue
import com.mikasa.music.ui.component.MikasaFolio
import com.mikasa.music.ui.component.MikasaFolioReleaseShelf
import com.mikasa.music.ui.component.MikasaFolioReleaseSpotlight
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.LocalMenuState
import com.mikasa.music.ui.component.LocalLibraryTextColor
import com.mikasa.music.ui.component.SharedHomeSectionTitle
import com.mikasa.music.ui.component.SharedYouTubePlaylistRow
import com.mikasa.music.ui.component.EntrancePart
import com.mikasa.music.ui.component.detailItemEntrance
import com.mikasa.music.ui.component.YouTubeGridItem
import com.mikasa.music.ui.screens.releases.SharedReleaseFeedHeading
import com.mikasa.music.ui.screens.releases.SharedReleaseFeedPlan
import com.mikasa.music.ui.screens.releases.sharedReleaseFeed
import com.mikasa.music.ui.menu.YouTubeAlbumMenu
import com.mikasa.music.ui.menu.YouTubeArtistMenu
import com.mikasa.music.ui.menu.YouTubePlaylistMenu
import com.mikasa.music.ui.menu.YouTubeSongMenu
import com.mikasa.music.ui.screens.playlist.NewReleaseChartsShelf
import com.mikasa.music.ui.utils.rememberReducedMotion
import com.mikasa.music.viewmodels.NewReleasesViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun NewReleasesScreen(navController: NavController, viewModel: NewReleasesViewModel = hiltViewModel()) {
    val textColor = MaterialTheme.colorScheme.onSurface
    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(
        onSurfaceVariant = textColor.copy(alpha = .7f),
        secondary = textColor.copy(alpha = .7f),
    )) {
        CompositionLocalProvider(LocalContentColor provides textColor, LocalLibraryTextColor provides textColor.copy(alpha = .7f)) {
            NewReleasesContent(navController, viewModel)
        }
    }
}

@Composable
private fun NewReleasesContent(navController: NavController, viewModel: NewReleasesViewModel) {
    val page by viewModel.page.collectAsStateWithLifecycle()
    val loading by viewModel.isLoading.collectAsStateWithLifecycle()
    val resolvingId by viewModel.resolvingId.collectAsStateWithLifecycle()
    val resolvedSongIds by viewModel.resolvedSongIds.collectAsStateWithLifecycle()
    val player = LocalPlayerConnection.current
    val listenTogether = LocalListenTogetherManager.current
    val isGuest = listenTogether?.isInRoom == true && !listenTogether.isHost
    val menuState = LocalMenuState.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val listState = rememberLazyListState()
    val backStackEntry = LocalViewModelStoreOwner.current as? NavBackStackEntry
    val reducedMotion = rememberReducedMotion()
    val scrollToTop = backStackEntry?.savedStateHandle
        ?.getStateFlow("scrollToTop", false)?.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var openJob by remember { mutableStateOf<Job?>(null) }
    val unavailable = stringResource(R.string.new_releases_unavailable)
    val connectionError = stringResource(R.string.new_releases_connection_error)
    val bottomPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()

    val resolveRelease: (NewRelease, Boolean) -> Unit = { release, showMenu ->
        val previousJob = openJob
        previousJob?.cancel()
        openJob = scope.launch {
            previousJob?.join()
            try {
                when (val item = viewModel.openRelease(release)) {
                    is AlbumItem -> if (showMenu) {
                        menuState.show(anchored = true) {
                            YouTubeAlbumMenu(item, navController, menuState::dismiss)
                        }
                    } else navController.navigate(AppRoutes.album(item.id))
                    is SongItem -> if (showMenu) {
                        menuState.show(anchored = true) {
                            YouTubeSongMenu(item, navController, menuState::dismiss)
                        }
                    } else if (!isGuest) {
                        if (player != null) {
                            if (player.mediaMetadata.value?.id == item.id) {
                                player.togglePlayPause()
                            } else {
                                player.playQueue(YouTubeQueue(
                                    endpoint = WatchEndpoint(videoId = item.id),
                                    preloadItem = item.toMediaMetadata(),
                                ))
                            }
                        } else snackbar.showSnackbar(connectionError)
                    }
                    else -> snackbar.showSnackbar(unavailable)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                snackbar.showSnackbar(connectionError)
            }
        }
    }
    val openRelease: (NewRelease) -> Unit = { resolveRelease(it, false) }
    val openMenu: (NewRelease) -> Unit = { resolveRelease(it, true) }

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            if (reducedMotion) listState.scrollToItem(0) else listState.animateScrollToItem(0)
            backStackEntry.savedStateHandle.set("scrollToTop", false)
        }
    }

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.onPageOpened()
            while (true) {
                delay(com.mikasa.music.discovery.NewReleaseSchedule.nextCheckDelayMillis())
                viewModel.onPageOpened()
            }
        }
    }

    IridePageLayout(
        title = stringResource(R.string.new_releases_title),
        state = listState,
        modifier = Modifier.fillMaxSize(),
        bottomPadding = bottomPadding + 24.dp,
        overlay = {
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = bottomPadding))
        },
    ) {
        sharedReleaseFeed(
            rows = SharedReleaseFeedPlan.rows(page, loading),
            heading = { kind, section ->
                when (kind) {
                    SharedReleaseFeedHeading.FOLLOWED_ALBUMS -> stringResource(R.string.new_releases_followed_albums)
                    SharedReleaseFeedHeading.FOLLOWED_SINGLES -> stringResource(R.string.new_releases_followed_singles)
                    SharedReleaseFeedHeading.FOR_YOU -> stringResource(R.string.new_releases_for_you)
                    SharedReleaseFeedHeading.YOUTUBE_ALBUMS -> stringResource(R.string.new_releases_youtube_albums)
                    SharedReleaseFeedHeading.PLAYLISTS -> stringResource(R.string.new_releases_playlists)
                    SharedReleaseFeedHeading.MAKING_WAVES -> stringResource(R.string.new_releases_making_waves)
                    SharedReleaseFeedHeading.ARTISTS -> stringResource(R.string.new_releases_artists)
                    SharedReleaseFeedHeading.CHARTS -> stringResource(R.string.new_charts_title)
                    SharedReleaseFeedHeading.SECTION -> releaseSectionTitle(checkNotNull(section))
                }
            },
            spotlight = { releases ->
                MikasaFolioReleaseSpotlight(
                    releases = releases,
                    resolvingId = resolvingId,
                    artworkEpoch = page.checkedAt / (12 * 60 * 60_000L),
                    artwork = viewModel::heroArtwork,
                    details = { releaseDetails(it) },
                    onClick = openRelease,
                )
            },
            releaseShelf = { title, releases ->
                ReleaseHeading(title)
                MikasaFolioReleaseShelf(releases, resolvingId, openRelease, openMenu, resolvedSongIds)
            },
            discoveryShelf = { title, items ->
                ReleaseHeading(title)
                ReleaseDiscoveryShelf(items, navController)
            },
            charts = { NewReleaseChartsShelf(navController) },
        )
    }
}

@Composable
private fun ReleaseDiscoveryShelf(items: List<YTItem>, navController: NavController) {
    val menuState = LocalMenuState.current
    val scope = rememberCoroutineScope()
    SharedYouTubePlaylistRow(items, key = { it.id }, contentPadding = MikasaFolio.HorizontalPadding - 4.dp) { item ->
        YouTubeGridItem(
            item = item,
            size = when (item) { is ArtistItem -> 120.dp; is AlbumItem -> 156.dp; else -> 172.dp },
            modifier = (if (item is ArtistItem) Modifier.detailItemEntrance(EntrancePart.Card) else Modifier)
                .mikasaFolioCombinedClickable(
                onClick = {
                    when (item) {
                        is ArtistItem -> navController.navigate(AppRoutes.artist(item.id))
                        is PlaylistItem -> navController.navigate(AppRoutes.onlinePlaylist(item.id))
                        is AlbumItem -> navController.navigate(AppRoutes.album(item.id))
                        else -> Unit
                    }
                },
                onLongClick = {
                    menuState.show(anchored = true) {
                        when (item) {
                            is ArtistItem -> YouTubeArtistMenu(item, menuState::dismiss)
                            is PlaylistItem -> YouTubePlaylistMenu(item, coroutineScope = scope, onDismiss = menuState::dismiss)
                            is AlbumItem -> YouTubeAlbumMenu(item, navController, menuState::dismiss)
                            else -> Unit
                        }
                    }
                },
            ),
        )
    }
}

@Composable
internal fun ReleaseHeading(title: String, onClick: (() -> Unit)? = null) {
    SharedHomeSectionTitle(title, onClick = onClick, showNavigationArrow = onClick != null, titleMaxLines = 2)
}

@Composable
private fun releaseSectionTitle(section: NewReleaseSection): String {
    val label = NewReleaseSectionLabelPolicy.label(section)
    return when (label.kind) {
        NewReleaseSectionLabelKind.COUNTRY -> stringResource(R.string.new_releases_country, label.subject)
        NewReleaseSectionLabelKind.WORLD -> stringResource(R.string.new_releases_world)
        NewReleaseSectionLabelKind.LATEST_EPS -> stringResource(R.string.new_releases_latest_eps)
        NewReleaseSectionLabelKind.NEXT_DISCOVERY -> stringResource(R.string.new_releases_next_discovery)
        NewReleaseSectionLabelKind.GENRE_ALBUMS, NewReleaseSectionLabelKind.GENRE_TRACKS -> {
            val genreResource = when (label.genreFamily) {
                "rap" -> R.string.new_releases_genre_rap
                "soul" -> R.string.new_releases_genre_soul
                "electronic" -> R.string.new_releases_genre_electronic
                "rock" -> R.string.new_releases_genre_rock
                "ambient" -> R.string.new_releases_genre_ambient
                "classical" -> R.string.new_releases_genre_classical
                "folk" -> R.string.new_releases_genre_folk
                "pop" -> R.string.new_releases_genre_pop
                "jazz" -> R.string.new_releases_genre_jazz
                "latin" -> R.string.new_releases_genre_latin
                else -> 0
            }
            val genre = if (genreResource == 0) label.subject else stringResource(genreResource)
            val titleResource = if (label.kind == NewReleaseSectionLabelKind.GENRE_TRACKS) {
                R.string.new_releases_genre_tracks
            } else R.string.new_releases_genre_albums
            stringResource(titleResource, genre)
        }
    }
}

@Composable
private fun releaseDetails(release: NewRelease): String {
    val kind = stringResource(when (release.kind) {
        NewReleaseKind.ALBUM -> R.string.new_releases_album
        NewReleaseKind.EP -> R.string.new_releases_ep
        NewReleaseKind.SINGLE -> R.string.new_releases_single
    })
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(release.releaseDate, locale) {
        runCatching { LocalDate.parse(release.releaseDate).format(DateTimeFormatter.ofPattern(
            DateFormat.getBestDateTimePattern(locale, "MMMd"), locale,
        )) }
            .getOrDefault(release.releaseDate)
    }
    return stringResource(R.string.new_releases_details, kind, date)
}
