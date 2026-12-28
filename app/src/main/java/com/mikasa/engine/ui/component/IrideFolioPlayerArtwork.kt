package com.mikasa.engine.ui.component

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mikasa.engine.ui.theme.FolioShape

/**
 * Mikasa IrideFolioPlayerArtwork — 1:1 squircle hero player artwork frame.
 */
@Composable
fun IrideFolioPlayerArtwork(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
) {
    ItemThumbnail(
        thumbnailUrl = artworkUrl,
        isActive = false,
        isPlaying = false,
        shape = FolioShape(cornerRadius),
        hairlineBorder = true,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}
