package com.metrolist.innertube.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.innertube.db.entities.Playlist
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound PlaylistGridItem — 2x2 collage or single-artwork Folio playlist card.
 */
@Composable
fun PlaylistGridItem(
    playlist: Playlist,
    autoPlaylist: Boolean = false,
    size: Dp = 152.dp,
    modifier: Modifier = Modifier,
) {
    val shape = FolioShape(8.dp)
    val thumbs = playlist.songThumbnails
    Column(modifier = modifier.width(size)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(MikasaColors.SurfaceCard)
                .border(
                    width = if (autoPlaylist) 1.dp else 0.8.dp,
                    color = if (autoPlaylist) MikasaColors.RedSubtleBorder else MaterialTheme.colorScheme.strokeCard,
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                thumbs.size >= 4 -> {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            AsyncImage(model = thumbs[0], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                            AsyncImage(model = thumbs[1], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                        }
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            AsyncImage(model = thumbs[2], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                            AsyncImage(model = thumbs[3], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
                !playlist.thumbnailUrl.isNullOrBlank() -> {
                    AsyncImage(
                        model = playlist.thumbnailUrl,
                        contentDescription = playlist.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    Icon(
                        imageVector = if (autoPlaylist) Icons.Rounded.Star else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (autoPlaylist) MikasaColors.RedBright else MaterialTheme.colorScheme.textSecondary,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = playlist.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (playlist.songCount > 0) {
            Text(
                text = "${playlist.songCount} tracks",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 11.5.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
            )
        }
    }
}
