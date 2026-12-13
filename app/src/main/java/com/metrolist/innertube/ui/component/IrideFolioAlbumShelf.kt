package com.metrolist.innertube.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.AlbumCardData

/**
 * StarSound IrideFolioAlbumShelf — reusable horizontal Folio album shelf.
 */
@Composable
fun IrideFolioAlbumShelf(
    title: String,
    albums: List<AlbumCardData>,
    onAlbumClick: (AlbumCardData) -> Unit,
    modifier: Modifier = Modifier,
    tileSize: Dp = 152.dp,
) {
    if (albums.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        SharedHomeSectionTitle(title = title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(albums, key = { idx, a -> "folio_alb_${idx}_${a.id}" }) { _, album ->
                YouTubeGridItem(
                    item = album,
                    size = tileSize,
                    modifier = Modifier.clickable { onAlbumClick(album) },
                )
            }
        }
    }
}
