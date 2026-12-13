package com.metrolist.innertube.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

/**
 * StarSound StatsComponents — Folio period selector chips & metric cards.
 */
@Composable
fun StatPeriodSelector(
    selected: StatPeriod,
    onSelect: (StatPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatPeriod.entries.forEach { period ->
            val active = period == selected
            Surface(
                onClick = { onSelect(period) },
                shape = FolioShape(10.dp),
                color = if (active) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
                border = BorderStroke(1.dp, if (active) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = period.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                )
            }
        }
    }
}

@Composable
fun StatSummaryCard(
    label: String,
    value: String,
    caption: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    letterSpacing = 1.sp,
                ),
                color = MikasaColors.RedSoft,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SatoshiFontFamily,
                    fontWeight = FontWeight.Black,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
            )
            if (!caption.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()),
                    color = MaterialTheme.colorScheme.textSecondary,
                )
            }
        }
    }
}
