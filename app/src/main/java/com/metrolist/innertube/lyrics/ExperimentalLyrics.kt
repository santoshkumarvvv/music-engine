package com.metrolist.innertube.lyrics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * StarSound ExperimentalLyrics — auto-scrolling word/line-synced karaoke lyrics viewport.
 */
@Composable
fun ExperimentalLyrics(
    lines: List<LyricsEntry>,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val activeIdx = LyricsUtils.findCurrentLineIndex(lines, positionMs)

    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0 && activeIdx < lines.size) {
            listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (lines.isEmpty()) {
            item(key = "exp_lyrics_empty") {
                Text(
                    text = "No synced lyrics available for this track.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MikasaColors.TextSecondary,
                )
            }
        } else {
            itemsIndexed(lines, key = { idx, e -> "exp_lyric_${idx}_${e.time}" }) { idx, entry ->
                SyncedLyricsLine(
                    entry = entry,
                    isActive = idx == activeIdx,
                    positionMs = positionMs,
                    onClick = { if (entry.time >= 0L) onSeek(entry.time) },
                )
            }
        }
    }
}
