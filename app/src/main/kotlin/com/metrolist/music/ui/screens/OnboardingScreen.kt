/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.screens

import android.os.PowerManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import com.metrolist.music.constants.AppLanguageKey
import com.metrolist.music.constants.ContentLanguageKey
import com.metrolist.music.constants.GestureSetupRequiredKey
import com.metrolist.music.constants.GestureTutorialCompletedKey
import com.metrolist.music.constants.OnboardingCompletedKey
import com.metrolist.music.ui.theme.InterFontFamily
import com.metrolist.music.ui.utils.rememberReducedMotion
import com.metrolist.music.utils.dataStore
import kotlin.math.sin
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

    val timeline = remember { Animatable(0f) }

    LaunchedEffect(skipAnimation) {
        if (skipAnimation) {
            finishOnboarding()
            return@LaunchedEffect
        }
        withTimeoutOrNull(3100L) {
            timeline.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2850, easing = LinearEasing),
            )
        }
        finishOnboarding()
    }

    val t = timeline.value
    val overallAlpha = when {
        skipAnimation -> 0f
        t >= 0.86f -> ((1f - t) / 0.14f).coerceIn(0f, 1f)
        else -> 1f
    }
    val titleProgress = ((t - 0.56f) / 0.18f).coerceIn(0f, 1f).let(FastOutSlowInEasing::transform)
    val subtitleProgress = ((t - 0.68f) / 0.16f).coerceIn(0f, 1f).let(FastOutSlowInEasing::transform)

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
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = overallAlpha },
        ) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val lineThickness = 2.dp.toPx()

            // Phase 1 & 2: Thin white horizontal line sweeps in and pauses at center (0.00 -> 0.26)
            if (t < 0.56f) {
                val sweep = (t / 0.19f).coerceIn(0f, 1f).let(FastOutSlowInEasing::transform)
                val halfSpan = size.width * 0.22f
                val shrinkOnBeat3 = ((t - 0.50f) / 0.06f).coerceIn(0f, 1f)
                val currentStart = if (t < 0.19f) {
                    size.width * -0.15f + (cx - halfSpan * 0.55f - size.width * -0.15f) * sweep
                } else {
                    cx - halfSpan * 0.55f * (1f - shrinkOnBeat3)
                }
                val currentEnd = if (t < 0.19f) {
                    currentStart + halfSpan * (0.45f + 0.65f * sweep)
                } else {
                    cx + halfSpan * 0.55f * (1f - shrinkOnBeat3)
                }

                // Phase 3: Two slow heartbeats (0.26..0.385, 0.385..0.51)
                val beat1 = ((t - 0.26f) / 0.125f).takeIf { t in 0.26f..0.385f } ?: 0f
                val beat2 = ((t - 0.385f) / 0.125f).takeIf { t in 0.385f..0.51f } ?: 0f
                val pulseWave = when {
                    beat1 > 0f -> sin(beat1 * Math.PI).toFloat()
                    beat2 > 0f -> sin(beat2 * Math.PI).toFloat()
                    else -> 0f
                }

                val beamAlpha = (1f - shrinkOnBeat3).coerceIn(0f, 1f)
                if (beamAlpha > 0.01f) {
                    drawLine(
                        color = Color.White.copy(alpha = (0.85f + 0.15f * pulseWave) * beamAlpha),
                        start = Offset(currentStart, cy),
                        end = Offset(currentEnd, cy),
                        strokeWidth = lineThickness * (1f + 0.9f * pulseWave),
                        cap = StrokeCap.Round,
                    )
                }

                if (pulseWave > 0.01f) {
                    val activeBeat = if (beat1 > 0f) beat1 else beat2
                    val ringRadius = (18.dp + 36.dp * activeBeat).toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.42f * (1f - activeBeat)),
                        radius = ringRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }

            // Phase 4: On third beat (0.50 -> 0.72), four white lines converge inward to form Mikasa
            if (t in 0.50f..0.72f) {
                val p = ((t - 0.50f) / 0.22f).coerceIn(0f, 1f).let(FastOutSlowInEasing::transform)
                val lineFade = (1f - ((p - 0.68f) / 0.32f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                val reachX = size.width * 0.46f
                val reachY = size.height * 0.28f
                val targetX = 56.dp.toPx()
                val targetY = 18.dp.toPx()
                val segLen = 28.dp.toPx() * (1f - 0.65f * p)

                val lx = cx - reachX + (reachX - targetX) * p
                val rx = cx + reachX - (reachX - targetX) * p
                val ty = cy - reachY + (reachY - targetY) * p
                val by = cy + reachY - (reachY - targetY) * p

                val c = Color.White.copy(alpha = 0.92f * lineFade)
                drawLine(c, Offset(lx - segLen, cy), Offset(lx, cy), lineThickness, StrokeCap.Round)
                drawLine(c, Offset(rx + segLen, cy), Offset(rx, cy), lineThickness, StrokeCap.Round)
                drawLine(c, Offset(cx, ty - segLen), Offset(cx, ty), lineThickness, StrokeCap.Round)
                drawLine(c, Offset(cx, by + segLen), Offset(cx, by), lineThickness, StrokeCap.Round)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .graphicsLayer { alpha = overallAlpha },
        ) {
            Text(
                text = "Mikasa",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = (-1.1).sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.graphicsLayer {
                    alpha = titleProgress
                    val scale = 0.92f + 0.08f * titleProgress
                    scaleX = scale
                    scaleY = scale
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your music, connected.",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer {
                    alpha = subtitleProgress
                    translationY = (1f - subtitleProgress) * 10.dp.toPx()
                },
            )
        }
    }
}
