package com.metrolist.innertube.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.AlbumCardData

/**
 * StarSound IrideFolioReleaseShelves — New Releases & Followed Releases Folio shelf adapter.
 */
@Composable
fun IrideFolioReleaseShelf(
    title: String = "New releases",
    releases: List<AlbumCardData>,
    onReleaseClick: (AlbumCardData) -> Unit,
    modifier: Modifier = Modifier,
    tileSize: Dp = 152.dp,
) {
    IrideFolioAlbumShelf(
        title = title,
        albums = releases,
        onAlbumClick = onReleaseClick,
        modifier = modifier,
        tileSize = tileSize,
    )
}
