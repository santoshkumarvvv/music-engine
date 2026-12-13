package com.metrolist.innertube.lyrics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textTertiary

/**
 * StarSound LyricsComponents — word-highlighted karaoke lyric line & provider selector chip.
 */
@Composable
fun LyricsProviderChip(
    providerName: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, if (active) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
        modifier = modifier,
    ) {
        Text(
            text = providerName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun SyncedLyricsLine(
    entry: LyricsEntry,
    isActive: Boolean,
    positionMs: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val words = entry.words
    if (isActive && !words.isNullOrEmpty()) {
        val posSec = positionMs / 1000.0
        val activeWordIdx = words.indexOfLast { posSec >= it.startTime }
        val styled = buildAnnotatedString {
            words.forEachIndexed { i, w ->
                val color = when {
                    i < activeWordIdx -> Color.White
                    i == activeWordIdx -> MikasaColors.RedBright
                    else -> Color.White.copy(alpha = 0.45f)
                }
                withStyle(SpanStyle(color = color, fontWeight = FontWeight.Black)) {
                    append(w.text)
                }
            }
        }
        Text(
            text = styled,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = SatoshiFontFamily,
                fontSize = 26.sp,
                lineHeight = 34.sp,
            ),
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
        )
    } else {
        val translated = entry.translatedTextFlow.value
        val display = if (translated.isNullOrBlank()) entry.text else "${entry.text}\n$translated"
        Text(
            text = display,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = SatoshiFontFamily,
                fontSize = if (isActive) 26.sp else 21.sp,
                lineHeight = if (isActive) 34.sp else 28.sp,
                fontWeight = if (isActive) FontWeight.Black else FontWeight.SemiBold,
            ),
            color = if (isActive) MaterialTheme.colorScheme.textPrimary else MaterialTheme.colorScheme.textTertiary,
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
        )
    }
}
