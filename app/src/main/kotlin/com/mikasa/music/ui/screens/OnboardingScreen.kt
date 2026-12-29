/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.ui.screens

import android.os.PowerManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.mikasa.music.constants.AppLanguageKey
import com.mikasa.music.constants.ContentLanguageKey
import com.mikasa.music.constants.GestureSetupRequiredKey
import com.mikasa.music.constants.GestureTutorialCompletedKey
import com.mikasa.music.constants.OnboardingCompletedKey
import com.mikasa.music.ui.theme.InterFontFamily
import com.mikasa.music.ui.utils.rememberReducedMotion
import com.mikasa.music.shared.logic.SharedLogicBridge
import com.mikasa.music.utils.dataStore
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun OnboardingScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    val powerSaveMode = remember(context) {
        runCatching { context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true }
            .getOrDefault(false)
    }
    val skipAnimation = reducedMotion || powerSaveMode
    var completed by remember { mutableStateOf(false) }

    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.Asset("mikasa_intro.json"),
        cacheKey = "mikasa_intro",
    )
    val lottieAnimatable = rememberLottieAnimatable()

    suspend fun finishOnboarding() {
        if (completed) return
        completed = true
        runCatching {
            context.dataStore.edit {
                it[OnboardingCompletedKey] = true
                it[GestureTutorialCompletedKey] = true
                it[GestureSetupRequiredKey] = false
                it[AppLanguageKey] = "en"
                it[ContentLanguageKey] = "en"
            }
        }
        navController.navigate(Screens.Home.route) {
            popUpTo("onboarding") { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(Unit) {
        SharedLogicBridge.prewarmOnboardingCatalogs(context)
    }

    LaunchedEffect(composition, skipAnimation) {
        if (skipAnimation) {
            finishOnboarding()
            return@LaunchedEffect
        }
        val loadedComposition = composition ?: return@LaunchedEffect
        withTimeoutOrNull(5400L) {
            coroutineScope {
                // Phase 1 & 2: Corner blue droplet + three slow bass heartbeats
                lottieAnimatable.animate(
                    composition = loadedComposition,
                    iterations = 1,
                    clipSpec = LottieClipSpec.Progress(0f, 0.52f),
                    initialProgress = 0f,
                )
                // Phase 3: Glass shatter shards converging into golden Mikasa
                lottieAnimatable.animate(
                    composition = loadedComposition,
                    iterations = 1,
                    clipSpec = LottieClipSpec.Progress(0.52f, 0.75f),
                    initialProgress = 0.52f,
                )
                // Phase 4: Luminous blue under-glow & calm fade-out
                lottieAnimatable.animate(
                    composition = loadedComposition,
                    iterations = 1,
                    clipSpec = LottieClipSpec.Progress(0.75f, 1f),
                    initialProgress = 0.75f,
                )
            }
        }
        finishOnboarding()
    }

    val p = lottieAnimatable.progress
    val subtitleAlpha = when {
        skipAnimation -> 0f
        p < 0.70f -> 0f
        p < 0.80f -> ((p - 0.70f) / 0.10f).coerceIn(0f, 1f)
        p > 0.91f -> ((1f - p) / 0.09f).coerceIn(0f, 1f)
        else -> 1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                coroutineScope.launch { finishOnboarding() }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (!skipAnimation && composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { lottieAnimatable.progress },
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (subtitleAlpha > 0.01f) {
            Text(
                text = "Your music, connected.",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = 0.25.sp,
                color = Color(0xFF7DD3FC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .offset(y = 66.dp)
                    .padding(horizontal = 24.dp)
                    .graphicsLayer {
                        alpha = subtitleAlpha
                        translationY = (1f - subtitleAlpha.coerceIn(0f, 1f)) * 8.dp.toPx()
                    },
            )
        }
    }
}
