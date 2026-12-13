package com.metrolist.innertube.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary

data class IrideFolioContextAction(
    val label: String,
    val icon: ImageVector,
    val highlighted: Boolean = false,
    val dividerBefore: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * StarSound IrideFolioContextMenu matching StarSound context-menu-detail.webp:
 * translucent obsidian-crimson frosted squircle card, monospace action labels, crisp hairline divider.
 */
@Composable
fun IrideFolioContextMenu(
    actions: List<IrideFolioContextAction>,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = FolioShape(20.dp),
        color = Color(0xEB0E0D11),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        shadowElevation = 14.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0x552B080D), Color(0xCC0D0C10), Color(0xEB070709))
                    )
                )
                .padding(vertical = 8.dp),
        ) {
            actions.forEach { action ->
                if (action.dividerBefore) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.strokeItemSoft,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = action.onClick)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = if (action.highlighted) MikasaColors.RedBright else Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontSize = 15.sp,
                            fontWeight = if (action.highlighted) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (action.highlighted) MikasaColors.RedBright else MaterialTheme.colorScheme.textPrimary,
                    )
                }
            }
        }
    }
}
