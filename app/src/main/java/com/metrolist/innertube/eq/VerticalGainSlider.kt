package com.metrolist.innertube.eq

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import kotlin.math.roundToInt

/**
 * StarSound VerticalGainSlider — tactile rotated dB gain fader for EQ bands.
 */
@Composable
fun VerticalGainSlider(
    band: EqBand,
    onGainChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "${if (band.gainDb >= 0f) "+" else ""}${band.gainDb.roundToInt()}dB",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = if (band.gainDb != 0f) MikasaColors.RedBright else MaterialTheme.colorScheme.textSecondary,
        )
        Slider(
            value = band.gainDb,
            onValueChange = onGainChange,
            valueRange = -12f..12f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = MikasaColors.RedPrimary,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f),
            ),
            modifier = Modifier
                .graphicsLayer {
                    rotationZ = 270f
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(
                        Constraints(
                            minWidth = constraints.minHeight,
                            maxWidth = constraints.maxHeight,
                            minHeight = constraints.minWidth,
                            maxHeight = constraints.maxWidth,
                        )
                    )
                    layout(placeable.height, placeable.width) {
                        placeable.place(-placeable.width, 0)
                    }
                }
                .width(150.dp)
                .height(36.dp),
        )
        Text(
            text = band.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 11.sp,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
        )
    }
}
