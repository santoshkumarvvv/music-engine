package com.metrolist.innertube.ui.utils

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * StarSound IrideMotion vocabulary ported directly from Fhox-dev/StarSound
 * (ui/utils/IrideMotion.kt): exact easing curves, section 3D tilt-in depth entrance,
 * reduced-motion detection, tab entrance singleton, and tactile pressScale.
 */
object IrideMotion {
    val EaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val EaseOutQuart = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)

    const val Quick = 160
    const val Short = 240
    const val Medium = 300
    const val Long = 420
    const val Fullscreen = 520

    const val StaggerStep = 40

    const val SectionArtworkBudgetMillis = 400L
    const val SectionEntranceStiffness = 650f
    const val SectionEntranceTilt = -18f
    const val SectionEntranceDepthScale = 0.08f
    const val SectionCameraDistanceFactor = 2.5f

    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh,
    )

    val PlacementSpec = tween<IntOffset>(Medium, easing = EaseOutQuart)
}

object IrideTabEntrance {
    private val revealedTabs = mutableSetOf<String>()
    private val sections = mutableMapOf<String, MutableSet<String>>()

    fun wasRevealed(tab: String): Boolean = tab in revealedTabs
    fun markRevealed(tab: String) {
        revealedTabs += tab
    }
    fun sectionsFor(tab: String): MutableSet<String> = sections.getOrPut(tab) { mutableSetOf() }
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun rememberEnterProgress(
    play: Boolean = true,
    durationMillis: Int = IrideMotion.Short,
    easing: Easing = IrideMotion.EaseOutQuart,
): Float {
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) return 1f
    var target by remember { mutableFloatStateOf(if (play) 0f else 1f) }
    LaunchedEffect(play) {
        if (play) target = 1f
    }
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = durationMillis, easing = easing),
        label = "irideEnterProgress",
    )
    return progress
}

/**
 * StarSound physical Folio entrance: rotates gently out of perspective tilt around the bottom
 * pivot and settles cleanly into the screen plane without Y-translation jitter.
 */
fun Modifier.irideDepthEnter(
    progress: () -> Float,
    intensity: Float = 1f,
): Modifier = graphicsLayer {
    val p = progress().coerceIn(0f, 1f)
    val inv = (1f - p) * intensity
    alpha = p
    val scale = 1f - (IrideMotion.SectionEntranceDepthScale * inv)
    scaleX = scale
    scaleY = scale
    rotationX = IrideMotion.SectionEntranceTilt * inv * 0.35f
    transformOrigin = TransformOrigin(0.5f, 1f)
    cameraDistance = 12f * density * IrideMotion.SectionCameraDistanceFactor
}

@Composable
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = IrideMotion.PressSpring,
        label = "iridePressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.irideArtworkOverlayBorder(
    width: Dp,
    color: Color,
    shape: Shape,
): Modifier = border(width = width, color = color, shape = shape)
