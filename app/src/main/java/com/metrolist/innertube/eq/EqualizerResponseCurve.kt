package com.metrolist.innertube.eq

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.strokeCard
import kotlin.math.exp
import kotlin.math.ln

/**
 * StarSound EqualizerResponseCurve — live crimson frequency-response Canvas curve.
 */
@Composable
fun EqualizerResponseCurve(
    bands: List<EqBand>,
    modifier: Modifier = Modifier,
) {
    val shape = FolioShape(14.dp)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(shape)
            .background(Color(0xFF0A0A0D))
            .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, shape),
    ) {
        val midY = size.height / 2f
        val padX = 18.dp.toPx()
        val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
        val maxDb = 12f

        // Grid hairlines
        listOf(-6f, 0f, 6f).forEach { db ->
            val y = midY - (db / maxDb) * (size.height * 0.42f)
            drawLine(
                color = Color.White.copy(alpha = if (db == 0f) 0.18f else 0.07f),
                start = Offset(padX, y),
                end = Offset(size.width - padX, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        val minLog = ln(30.0)
        val maxLog = ln(18000.0)
        val samples = 72
        val linePath = Path()
        val fillPath = Path()

        for (i in 0..samples) {
            val frac = i / samples.toFloat()
            val freq = exp(minLog + (maxLog - minLog) * frac).toFloat()
            val db = EqCurve.evaluateDb(freq, bands)
            val x = padX + usableW * frac
            val y = midY - (db / maxDb) * (size.height * 0.42f)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, midY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width - padX, midY)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(MikasaColors.RedPrimary.copy(alpha = 0.32f), Color.Transparent)
            ),
        )
        drawPath(
            path = linePath,
            color = MikasaColors.RedBright,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}
