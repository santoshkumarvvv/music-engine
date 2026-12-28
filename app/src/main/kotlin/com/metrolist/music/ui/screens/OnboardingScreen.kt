/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import com.metrolist.innertube.R
import com.metrolist.music.constants.AppLanguageKey
import com.metrolist.music.constants.ContentLanguageKey
import com.metrolist.music.constants.GestureSetupRequiredKey
import com.metrolist.music.constants.GestureTutorialCompletedKey
import com.metrolist.music.constants.OnboardingCompletedKey
import com.metrolist.music.utils.dataStore
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    suspend fun completeOnboarding() {
        context.dataStore.edit {
            it[OnboardingCompletedKey] = true
            it[GestureTutorialCompletedKey] = true
            it[GestureSetupRequiredKey] = false
            it[AppLanguageKey] = "en"
            it[ContentLanguageKey] = "en"
        }
        navController.navigate(Screens.Home.route) {
            popUpTo("onboarding") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        CompositionLocalProvider(LocalExperienceVisible provides true) {
            WelcomePage(
                onNext = {
                    coroutineScope.launch { completeOnboarding() }
                },
            )
        }
    }
}

@Composable
private fun WelcomePage(onNext: () -> Unit) {
    ExperiencePage(
        title = stringResource(R.string.experience_intro_title),
        description = stringResource(R.string.experience_intro_body),
        illustration = { NavigationMotionIllustration(NavigationDemo.Welcome) },
        illustrationMaxHeight = 128.dp,
        applyInsets = false,
        actions = { ExperienceButton(stringResource(R.string.onboarding_get_started), onNext) },
    )
}
