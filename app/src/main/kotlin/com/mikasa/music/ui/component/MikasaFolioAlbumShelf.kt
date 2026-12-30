package com.mikasa.music.ui.component

import com.mikasa.music.ui.component.mikasaFolioCombinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iride.innertube.models.AlbumItem
import com.mikasa.music.R
import com.mikasa.music.ui.utils.resize
import kotlinx.coroutines.CoroutineScope

@Composable
fun MikasaFolioAlbumShelf(
    albums: List<AlbumItem>,
    loading: Boolean,
    activeAlbumId: String?,
    isPlaying: Boolean,
    coroutineScope: CoroutineScope,
    onClick: (AlbumItem) -> Unit,
    onLongClick: (AlbumItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    MaterialTheme(typography = mikasaFolioShelfTypography()) {
        if (albums.isEmpty()) {
            Box(
                modifier = modifier.fillMaxWidth().padding(horizontal = MikasaFolio.HorizontalPadding, vertical = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (loading) {
                    IrideLoadingIndicator()
                } else {
                    Text(stringResource(R.string.no_results_found))
                }
            }
        } else {
            CompositionLocalProvider(LocalItemHorizontalPadding provides false) {
                SharedYouTubePlaylistRow(
                    albums,
                    key = { it.id },
                    contentPadding = MikasaFolio.HorizontalPadding,
                    modifier = modifier,
                    prefetchArtwork = { it.thumbnail.resize(448, 448) },
                ) { album ->
                    YouTubeGridItem(
                        item = album,
                        isActive = activeAlbumId == album.id,
                        isPlaying = isPlaying,
                        coroutineScope = coroutineScope,
                        size = currentGridThumbnailHeight(),
                        modifier = Modifier.mikasaFolioCombinedClickable(onClick = { onClick(album) }, onLongClick = { onLongClick(album) }),
                    )
                }
            }
        }
    }
}
