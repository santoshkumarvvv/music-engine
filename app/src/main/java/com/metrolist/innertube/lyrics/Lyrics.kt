package com.metrolist.innertube.lyrics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textTertiary

@Composable
fun LyricsLineView(
    entry: LyricsEntry,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = LyricsTranslationHelper.formatWithTranslation(entry),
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

@Composable
fun ExperimentalLyrics(
    lines: List<LyricsEntry>,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LyricsView(
        lines = lines,
        positionMs = positionMs,
        onSeek = onSeek,
        modifier = modifier,
    )
}

@Composable
fun LyricsView(
    lines: List<LyricsEntry>,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeIdx = LyricsUtils.findCurrentLineIndex(lines, positionMs)
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (lines.isEmpty()) {
            item(key = "lyrics_empty") {
                Text(
                    text = "No synced lyrics available for this track.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MikasaColors.TextSecondary,
                )
            }
        } else {
            itemsIndexed(lines, key = { idx, e -> "lyric_${idx}_${e.time}" }) { idx, entry ->
                LyricsLineView(
                    entry = entry,
                    isActive = idx == activeIdx,
                    onClick = { if (entry.time >= 0L) onSeek(entry.time) },
                )
            }
        }
    }
}
