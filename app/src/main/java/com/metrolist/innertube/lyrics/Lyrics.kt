package com.metrolist.innertube.lyrics

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * StarSound Lyrics entry-point composable delegating to ExperimentalLyrics.
 */
@Composable
fun Lyrics(
    lines: List<LyricsEntry>,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExperimentalLyrics(
        lines = lines,
        positionMs = positionMs,
        onSeek = onSeek,
        modifier = modifier,
    )
}
