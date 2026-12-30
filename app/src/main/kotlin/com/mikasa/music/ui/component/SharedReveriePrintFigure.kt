package com.mikasa.music.ui.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.mikasa.music.discovery.writeMoodRosettePoints
import com.mikasa.music.models.REVERIE_RING_COUNT

/** Large, cropped rosette with the original nested hairline contours. */
fun DrawScope.drawSharedReveriePrintFigure(primary: Int, variant: Int) {
    val points = FloatArray(480)
    val path = Path()
    val center = Offset(size.width * (.62f + variant % 3 * .06f), size.height * .58f)
    val radius = size.width * .69f
    for (ring in 1..REVERIE_RING_COUNT) {
        path.reset()
        val count = writeMoodRosettePoints(
            center.x,
            center.y,
            radius * ring / REVERIE_RING_COUNT,
            petals = 6 + variant % 4 * 2,
            sharpness = .35f,
            rotation = variant * .17f,
            result = points,
        )
        repeat(count) { point ->
            val x = points[point * 2]
            val y = points[point * 2 + 1]
            if (point == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, Color(primary), style = Stroke(.8.dp.toPx()))
    }
}
