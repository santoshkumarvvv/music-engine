package com.metrolist.innertube.lyrics

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * StarSound Lyrics entry-point delegating to the full 81.5 KB ExperimentalLyrics composable.
 */
@Composable
fun Lyrics(
    sliderPositionProvider: () -> Long?,
    modifier: Modifier = Modifier,
) {
    ExperimentalLyrics(
        sliderPositionProvider = sliderPositionProvider,
        showLyrics = true,
        modifier = modifier,
    )
}
