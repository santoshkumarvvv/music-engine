package com.metrolist.innertube.wrapped

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

/**
 * StarSound WrappedScreen in wrapped/ package delegating to the interactive Folio WrappedScreen.
 */
@Composable
fun WrappedScreen(
    bottomContentPadding: Dp,
    onClose: () -> Unit,
) {
    com.metrolist.innertube.ui.screens.wrapped.WrappedScreen(
        bottomContentPadding = bottomContentPadding,
        onClose = onClose,
    )
}
