package com.metrolist.innertube.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.models.ReverieEdition
import com.metrolist.innertube.ui.theme.AntonFontFamily
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound ReverieHomeCard ported from Fhox-dev/StarSound (ui/component/ReverieComponents.kt)
 * using StarSound's bundled Anton display font + Pure Black & Crimson Red editorial print geometry.
 */
@Composable
fun ReverieHomeCard(
    edition: ReverieEdition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = FolioShape(6.dp),
        color = Color(0xFF100A0C),
        contentColor = MaterialTheme.colorScheme.textPrimary,
        border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp)) {
                Text(
                    text = "EDITION ${edition.editionCode}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                    ),
                    color = MikasaColors.RedSoft,
                )
                Text(
                    text = "REVERIE",
                    fontFamily = AntonFontFamily,
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    color = MaterialTheme.colorScheme.textPrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clipToBounds(),
            ) {
                val center = Offset(size.width * 0.72f, size.height * 0.54f)
                val maxRadius = size.minDimension * 0.88f
                val rings = 6
                for (r in 1..rings) {
                    val radius = maxRadius * (r / rings.toFloat())
                    drawCircle(
                        color = if (r == 2) MikasaColors.RedPrimary.copy(alpha = 0.88f)
                        else Color.White.copy(alpha = 0.14f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = if (r == 2) 3.dp.toPx() else 1.dp.toPx()),
                    )
                }
                drawCircle(
                    color = MikasaColors.RedPrimary,
                    radius = 12.dp.toPx(),
                    center = center,
                )
                drawLine(
                    color = MikasaColors.RedBright.copy(alpha = 0.55f),
                    start = Offset(20.dp.toPx(), size.height * 0.54f),
                    end = Offset(center.x - maxRadius * 0.35f, size.height * 0.54f),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text(
                    text = edition.monthLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (edition.starredCount > 0) {
                            "${edition.starredCount} starred · ${edition.trackCount} in rotation"
                        } else {
                            "Play monthly mix · ${edition.trackCount} tracks"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 11.sp,
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MikasaColors.RedPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Reverie",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
