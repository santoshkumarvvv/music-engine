package com.metrolist.innertube.discovery

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * StarSound MixPosterRenderer ornament renderer using the byte-for-byte moodRosettePath geometry
 * from MoodRosetteGeometry.kt — renders the iconic starburst rosette on Mood Mix posters.
 */
@Composable
fun MoodRosetteBadge(
    petals: Int = 10,
    sharpness: Float = 0.85f,
    tint: Color = MikasaColors.RedPrimary,
    modifier: Modifier = Modifier,
) {
    val androidPath = remember { android.graphics.Path() }
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.48f
        moodRosettePath(
            x = size.width / 2f,
            y = size.height / 2f,
            radius = radius,
            petals = petals,
            sharpness = sharpness,
            rotation = 0.15f,
            result = androidPath,
        )
        drawPath(
            path = androidPath.asComposePath(),
            color = tint,
        )
    }
}
