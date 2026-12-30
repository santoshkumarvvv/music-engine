package com.mikasa.music.ui.screens

import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.mikasa.music.LocalPlayerAwareWindowInsets
import com.mikasa.music.R
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.gestureNavigationEnabled
import com.mikasa.music.ui.component.IridePageBackButton
import com.mikasa.music.ui.component.IridePageLayout
import com.mikasa.music.ui.component.EntrancePart
import com.mikasa.music.ui.component.detailItemEntrance
import com.mikasa.music.ui.component.rememberFrostBackdrop
import com.mikasa.music.ui.theme.IrideDesignTokens
import com.mikasa.music.ui.screens.mood.SharedMoodAndGenresButton
import com.mikasa.music.ui.screens.mood.SharedMoodAndGenresPlaceholder
import com.mikasa.music.ui.screens.mood.sharedMoodAndGenresSections
import com.mikasa.music.viewmodels.MoodAndGenresViewModel

@Composable
fun MoodAndGenresScreen(
    navController: NavController,
    viewModel: MoodAndGenresViewModel = hiltViewModel(),
) {
    val localConfiguration = LocalConfiguration.current
    val itemsPerRow = if (localConfiguration.orientation == ORIENTATION_LANDSCAPE) 3 else 2

    val moodAndGenresList by viewModel.moodAndGenres.collectAsState()

    val lazyListState = rememberLazyListState()
    val frostBackdrop = rememberFrostBackdrop()

    Box(modifier = Modifier.fillMaxSize()) {
        IridePageLayout(
            state = lazyListState,
            title = stringResource(R.string.mood_and_genres),
            showTopBar = true,
            navigationIcon = if (gestureNavigationEnabled()) null else ({ IridePageBackButton(navController) }),
            bottomPadding =
                LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
        ) {
            sharedMoodAndGenresSections(
                sections = moodAndGenresList,
                itemsPerRow = itemsPerRow,
                rowModifier = { Modifier.detailItemEntrance(EntrancePart.Controls) },
                sectionTitle = { title ->
                    com.mikasa.music.ui.component.NavigationTitle(title = title)
                },
                onItemClick = { item ->
                    navController.navigate(AppRoutes.youTubeBrowse(item.endpoint.browseId, item.endpoint.params))
                },
            )
        }
    }
}

@Composable
fun MoodAndGenresButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SharedMoodAndGenresButton(title = title, onClick = onClick, modifier = modifier)
}

val MoodAndGenresButtonHeight = IrideDesignTokens.MoodGenreButtonHeight

@Composable
fun MoodAndGenresPlaceholder(modifier: Modifier = Modifier) {
    SharedMoodAndGenresPlaceholder(modifier)
}
