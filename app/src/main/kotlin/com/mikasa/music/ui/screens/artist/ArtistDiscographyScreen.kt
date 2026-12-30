package com.mikasa.music.ui.screens.artist

import com.mikasa.music.navigation.AppRoutes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import com.mikasa.music.ui.component.mikasaFolioCombinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mikasa.music.ui.utils.IrideMotion
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.LocalPlayerConnection
import com.mikasa.music.R
import com.mikasa.music.constants.GridItemSize
import com.mikasa.music.constants.GridItemsSizeKey
import com.mikasa.music.constants.GridThumbnailHeight
import com.mikasa.music.ui.component.ChipsRow
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.IrideSegmentedToggle
import com.mikasa.music.ui.component.LocalMenuState
import com.mikasa.music.ui.component.YouTubeGridItem
import com.mikasa.music.ui.component.shimmer.GridItemPlaceHolder
import com.mikasa.music.db.entities.toAlbumEntity
import com.mikasa.music.ui.menu.AlbumMenu
import com.mikasa.music.ui.theme.IBMPlexMonoFontFamily
import com.mikasa.music.utils.rememberEnumPreference
import com.mikasa.music.utils.rememberPreference
import com.mikasa.music.viewmodels.AlbumReleaseType
import com.mikasa.music.viewmodels.ArtistDiscographyViewModel
import com.mikasa.music.viewmodels.DiscographyCategory

private fun DiscographyCategory.labelRes() =
    when (this) {
        DiscographyCategory.FROM_ARTIST -> R.string.discography_from_artist
        DiscographyCategory.APPEARS_ON -> R.string.discography_appears_on
    }

private fun AlbumReleaseType.labelRes() =
    when (this) {
        AlbumReleaseType.SINGLE -> R.string.discography_singles
        AlbumReleaseType.EP -> R.string.discography_eps
        AlbumReleaseType.ALBUM -> R.string.albums
    }

private val TYPE_ORDER =
    listOf(AlbumReleaseType.SINGLE, AlbumReleaseType.EP, AlbumReleaseType.ALBUM)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ArtistDiscographyScreen(
    navController: NavController,
    viewModel: ArtistDiscographyViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val artistName by viewModel.artistName.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val buckets by viewModel.buckets.collectAsState()
    val releaseTypes by viewModel.releaseTypes.collectAsState()
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)
    val keyboardController = LocalSoftwareKeyboardController.current

    val lazyGridState = rememberLazyGridState()

    var selectedCategory by rememberSaveable { mutableStateOf<DiscographyCategory?>(null) }
    val activeCategory =
        selectedCategory?.takeIf { cat -> buckets.any { it.category == cat } }
            ?: buckets.firstOrNull()?.category

    val activeReleases =
        remember(buckets, activeCategory) {
            buckets.firstOrNull { it.category == activeCategory }?.releases.orEmpty()
        }
    val typeGroups =
        remember(activeReleases, releaseTypes) {
            activeReleases.groupBy { releaseTypes[it.id] ?: AlbumReleaseType.ALBUM }
        }
    var selectedType by rememberSaveable(activeCategory) { mutableStateOf<AlbumReleaseType?>(null) }
    val filteredReleases =
        selectedType?.let { type -> typeGroups[type].orEmpty() } ?: activeReleases

    Box(
        Modifier.fillMaxSize()
    ) {
        IridePageLayout(
            title = artistName.orEmpty(),
            state = lazyGridState,
            showTopBar = true,
            navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
            bottomPadding =
                LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
            columns =
                GridCells.Adaptive(
                    minSize =
                        GridThumbnailHeight +
                            if (gridItemSize == GridItemSize.BIG) 24.dp else (-24).dp
                ),
        ) {
            item(key = "artist_page_title", span = { GridItemSpan(maxLineSpan) }) {
                if (buckets.size > 1) {
                    IrideSegmentedToggle(
                        options =
                            buckets.map { it.category to stringResource(it.category.labelRes()) },
                        selected = activeCategory,
                        onSelect = { selectedCategory = it },
                        spacing = 12.dp,
                    )
                }
            }

            if (typeGroups.size > 1) {
                item(key = "type_filter", span = { GridItemSpan(maxLineSpan) }) {
                    ChipsRow(
                        chips =
                            listOf<Pair<AlbumReleaseType?, String>>(
                                null to stringResource(R.string.filter_all)
                            ) +
                                TYPE_ORDER.filter { typeGroups.containsKey(it) }
                                    .map { it to stringResource(it.labelRes()) },
                        currentValue = selectedType,
                        onValueUpdate = { selectedType = it },
                        useIrideStyle = true,
                        modifier = Modifier.padding(top = 18.dp),
                    )
                }
            }

            if (loading) {
                items(6) {
                    GridItemPlaceHolder(fillMaxWidth = true)
                }
            } else if (filteredReleases.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.album),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.discography_empty),
                            style = TextStyle(fontFamily = IBMPlexMonoFontFamily, fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(
                    items = filteredReleases,
                    key = { "discography_${it.id}" },
                ) { album ->
                    YouTubeGridItem(
                        item = album,
                        showAlbumArtistSubtitle = false,
                        isActive = mediaMetadata?.album?.id == album.id,
                        isPlaying = isPlaying,
                        fillMaxWidth = true,
                        coroutineScope = coroutineScope,
                        modifier =
                            Modifier.mikasaFolioCombinedClickable(
                                    onClick = { navController.navigate(AppRoutes.album(album.id)) },
                                    onLongClick = {
                                        menuState.show(anchored = true) {
                                            AlbumMenu(
                                                originalAlbum = album.toAlbumEntity(),
                                                loadOnlineTracks = true,
                                                navController = navController,
                                                onDismiss = menuState::dismiss,
                                            )
                                        }
                                    },
                                )
                                .animateItem(fadeInSpec = null, placementSpec = IrideMotion.PlacementSpec),
                    )
                }
            }
        }
    }
}
