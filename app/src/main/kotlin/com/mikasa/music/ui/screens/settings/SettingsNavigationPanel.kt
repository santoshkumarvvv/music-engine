/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.ui.screens.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mikasa.music.navigation.AppRoutes
import com.mikasa.music.ui.component.IrideExpansionMotion
import com.mikasa.music.ui.component.LocalAnimatedVisibilityScope
import com.mikasa.music.ui.component.LocalCollectionExpansionNavigation
import com.mikasa.music.ui.component.LocalPageTitleTransition
import com.mikasa.music.ui.component.LocalSharedTransitionScope
import com.mikasa.music.ui.component.rememberDeviceCornerInfo
import com.mikasa.music.ui.theme.FolioShape
import com.mikasa.music.ui.utils.rememberReducedMotion

internal fun String?.isSettingsRoute(): Boolean = AppRoutes.belongsToSettings(this)

@Composable
internal fun rememberIrideExpansionCornerRadius(): Dp {
    val corners = rememberDeviceCornerInfo()
    val density = LocalDensity.current
    val maxPx = maxOf(
        corners.topLeftRadiusPx,
        corners.topRightRadiusPx,
        corners.bottomLeftRadiusPx,
        corners.bottomRightRadiusPx,
    )
    return if (maxPx > 0f) with(density) { maxPx.toDp() } else 24.dp
}

@Composable
internal fun tileSharedBounds(
    route: String,
    reducedMotion: Boolean,
    title: Boolean = false,
): Modifier {
    if (reducedMotion || LocalCollectionExpansionNavigation.current == null) return Modifier
    val shared = LocalSharedTransitionScope.current ?: return Modifier
    val visibility = LocalAnimatedVisibilityScope.current ?: return Modifier
    return with(shared) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState("settings-tile:$route:$title"),
            animatedVisibilityScope = visibility,
            boundsTransform = { _, _ ->
                tween(
                    durationMillis = IrideExpansionMotion.Duration,
                    easing = IrideExpansionMotion.Easing,
                )
            },
            resizeMode = if (title) {
                SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.CenterStart)
            } else {
                SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Crop, Alignment.Center)
            },
            clipInOverlayDuringTransition = OverlayClip(
                if (title) RectangleShape else FolioShape(18.dp),
            ),
            zIndexInOverlay = if (title) 1f else 0f,
            enter = androidx.compose.animation.fadeIn(
                tween(IrideExpansionMotion.Dissolve, easing = IrideExpansionMotion.Easing),
            ),
            exit = androidx.compose.animation.fadeOut(
                tween(IrideExpansionMotion.Dissolve, easing = IrideExpansionMotion.Easing),
            ),
        )
    }
}

/**
 * Lightweight settings panel host running on Mikasa's existing
 * CollectionExpansionPage + SharedTransitionScope + LocalPageTitleTransition.
 */
@Composable
internal fun AnimatedVisibilityScope.TileNavigationPanel(
    route: String,
    tile: Boolean = route.isSettingsTileRoute(),
    content: @Composable () -> Unit,
) {
    val reducedMotion = rememberReducedMotion()
    val clipping = if (reducedMotion || LocalCollectionExpansionNavigation.current == null) {
        Modifier
    } else {
        val deviceRadius = rememberIrideExpansionCornerRadius()
        val radius by transition.animateDp(
            transitionSpec = {
                tween(
                    durationMillis = IrideExpansionMotion.Dissolve,
                    easing = IrideExpansionMotion.Easing,
                )
            },
            label = "settingsPanelCorners",
        ) { state ->
            if (state == EnterExitState.Visible) 0.dp else deviceRadius
        }
        Modifier.graphicsLayer {
            val corner = radius
            shape = if (corner > 0.dp) FolioShape(corner) else RectangleShape
            clip = corner > 0.dp
        }
    }

    val expansion = if (tile) tileSharedBounds(route, reducedMotion) else Modifier
    val heading = if (tile) tileSharedBounds(route, reducedMotion, title = true) else Modifier
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(expansion)
            .then(clipping)
            .background(MaterialTheme.colorScheme.background),
    ) {
        CompositionLocalProvider(LocalPageTitleTransition provides heading) {
            content()
        }
    }
}
