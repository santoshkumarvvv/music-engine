package com.metrolist.innertube.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.metrolist.innertube.ui.utils.IrideMotion
import com.metrolist.innertube.ui.utils.IrideTabEntrance
import com.metrolist.innertube.ui.utils.irideDepthEnter
import com.metrolist.innertube.ui.utils.rememberReducedMotion

/**
 * StarSound IrideFolioSection — unified section entrance container with one-shot
 * irideDepthEnter 3D tilt-in perspective settle and skeleton fallback.
 */
@Composable
fun IrideFolioSection(
    sectionKey: String,
    modifier: Modifier = Modifier,
    ready: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val reducedMotion = rememberReducedMotion()
    val revealedSet = remember { IrideTabEntrance.sectionsFor("home") }
    var revealed by remember(sectionKey) { mutableStateOf(sectionKey in revealedSet) }

    LaunchedEffect(sectionKey, ready) {
        if (ready && !revealed) {
            revealed = true
            revealedSet += sectionKey
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (reducedMotion || (revealed && ready)) 1f else 0.72f,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else IrideMotion.Short,
            easing = IrideMotion.EaseOutExpo,
        ),
        label = "irideFolioSection_$sectionKey",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (ready && !reducedMotion) {
                    Modifier.irideDepthEnter(progress = { progress }, intensity = 0.55f)
                } else {
                    Modifier
                }
            ),
    ) {
        if (!ready && placeholder != null) {
            placeholder()
        } else {
            content()
        }
    }
}
