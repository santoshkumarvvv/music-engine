package com.metrolist.innertube.lyrics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound DraggableLyricsProviderList — displays & orders active lyrics providers.
 */
@Composable
fun DraggableLyricsProviderList(
    providers: List<LyricsProvider> = LyricsProviderRegistry.defaultOrder,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        providers.forEachIndexed { idx, provider ->
            Surface(
                shape = FolioShape(12.dp),
                color = MikasaColors.SurfaceCard,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${idx + 1}. ${provider.name}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                    )
                    Text(
                        text = if (idx == 0) "PRIMARY" else "FALLBACK",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()),
                        color = if (idx == 0) MikasaColors.RedBright else MaterialTheme.colorScheme.textSecondary,
                    )
                }
            }
        }
    }
}
