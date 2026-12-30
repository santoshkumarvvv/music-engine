package com.mikasa.music.ui.utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.mikasa.music.shared.ui.drawSharedArtworkBorder
import com.mikasa.music.shared.ui.sharedArtworkOverlayBorder

/** Android API adapter to the shared artwork border drawing modifier. */
fun Modifier.irideArtworkOverlayBorder(
    width: Dp,
    color: Color,
    shape: Shape,
): Modifier = sharedArtworkOverlayBorder(width, color, shape)

internal fun DrawScope.drawIrideArtworkBorder(strokePx: Float, color: Color, shape: Shape, bounds: Size) =
    drawSharedArtworkBorder(strokePx, color, shape, bounds)
