package com.metrolist.innertube.lyrics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary

@Composable
fun LyricsProviderChip(
    providerName: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, if (active) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
        modifier = modifier,
    ) {
        Text(
            text = providerName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
