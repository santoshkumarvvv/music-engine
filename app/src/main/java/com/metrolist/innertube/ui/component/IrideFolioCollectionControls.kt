package com.metrolist.innertube.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily

/**
 * StarSound IrideFolioCollectionControlPanel — shared Play + Shuffle action bar for
 * Artist, Album, Playlist, Browse & History screens.
 */
@Composable
fun IrideFolioCollectionControlPanel(
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier,
    playLabel: String = "Play",
    shuffleLabel: String = "Shuffle",
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IrideFolioPrimaryButton(
            onClick = onPlayClick,
            enabled = enabled,
            modifier = Modifier.weight(1f),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = playLabel,
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        IrideFolioSecondaryButton(
            onClick = onShuffleClick,
            enabled = enabled,
            modifier = Modifier.weight(1f),
        ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = shuffleLabel,
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
