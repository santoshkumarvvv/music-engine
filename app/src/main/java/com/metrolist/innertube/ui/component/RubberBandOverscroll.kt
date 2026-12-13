package com.metrolist.innertube.ui.component

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import com.metrolist.innertube.ui.utils.rememberReducedMotion

@Stable
class RubberBandPullState {
    var offset by mutableFloatStateOf(0f)
}

@Composable
fun rememberRubberBandPull(): RubberBandPullState = remember { RubberBandPullState() }

/**
 * StarSound rubberBandOverscroll modifier — damped elastic pull feedback along horizontal or
 * vertical carousels with automatic reduced-motion bypass.
 */
fun Modifier.rubberBandOverscroll(
    orientation: Orientation,
    @Suppress("UNUSED_PARAMETER") state: ScrollableState,
    pullState: RubberBandPullState? = null,
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) return@composed this
    val localPull = pullState ?: rememberRubberBandPull()
    val connection = remember(orientation, localPull) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput) {
                    val delta = if (orientation == Orientation.Horizontal) available.x else available.y
                    if (delta != 0f) {
                        localPull.offset = (localPull.offset + delta * 0.18f).coerceIn(-28f, 28f)
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                localPull.offset = 0f
                return Velocity.Zero
            }
        }
    }
    this
        .nestedScroll(connection)
        .graphicsLayer {
            if (orientation == Orientation.Horizontal) translationX = localPull.offset
            else translationY = localPull.offset
        }
}
