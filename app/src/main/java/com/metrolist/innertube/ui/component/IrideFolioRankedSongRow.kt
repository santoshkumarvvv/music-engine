package com.metrolist.innertube.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound IrideFolioRankedSongRow — numbered editorial track row used on Album, Chart & Artist pages.
 */
@Composable
fun IrideFolioRankedSongRow(
    rank: Int,
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = if (isActive) MikasaColors.RedBright else MaterialTheme.colorScheme.textSecondary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(24.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        SongListItem(
            track = track,
            isActive = isActive,
            isPlaying = isPlaying,
            modifier = Modifier.weight(1f),
            trailingContent = trailingContent,
        )
    }
}
