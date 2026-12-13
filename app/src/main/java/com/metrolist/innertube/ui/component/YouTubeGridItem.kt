package com.metrolist.innertube.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound YouTubeGridItem — Folio squircle/circle media grid card with monospace metadata.
 */
@Composable
fun YouTubeGridItem(
    item: AlbumCardData,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    isArtist: Boolean = false,
    size: Dp = 152.dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.width(size)) {
        ItemThumbnail(
            thumbnailUrl = item.artworkUrl,
            isActive = isActive,
            isPlaying = isPlaying,
            shape = if (isArtist) CircleShape else FolioShape(8.dp),
            artistArtwork = isArtist,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (isArtist) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!item.subtitle.isNullOrBlank()) {
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 11.5.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (isArtist) TextAlign.Center else TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
