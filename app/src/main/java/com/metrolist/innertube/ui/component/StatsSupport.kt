package com.metrolist.innertube.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun IrideIconTile(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(FolioShape(12.dp))
            .background(color),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun IridePageBackButton(navController: NavController) {
    IconButton(onClick = { navController.popBackStack() }) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
    }
}

@Composable
fun IridePageLayout(
    @StringRes titleRes: Int,
    state: LazyListState,
    @Suppress("UNUSED_PARAMETER") showTopBar: Boolean = true,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 0.dp,
    @Suppress("UNUSED_PARAMETER") navigationIcon: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    IridePageLayout(
        title = stringResource(titleRes),
        state = state,
        bottomPadding = bottomPadding,
        modifier = modifier,
        content = content,
    )
}

@Composable
fun ReverieMonthSelector(
    months: List<YearMonth>,
    selectedMonth: YearMonth,
    onSelect: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        months.forEach { month ->
            val selected = month == selectedMonth
            Surface(
                onClick = { onSelect(month) },
                shape = FolioShape(10.dp),
                color = if (selected) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
                border = BorderStroke(1.dp, if (selected) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
            ) {
                Text(
                    text = month.format(formatter),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }
    }
}

@Composable
fun ReverieArchiveDialog(
    months: List<YearMonth>,
    preferredMonth: YearMonth,
    onDismiss: () -> Unit,
    onPlay: (YearMonth) -> Unit,
) {
    IrideFolioDialog(
        title = "Reverie Archive",
        message = "Open monthly recap for ${preferredMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${preferredMonth.year} (${months.size} months available).",
        confirmLabel = "Watch",
        dismissLabel = "Close",
        onConfirm = { onPlay(preferredMonth) },
        onDismiss = onDismiss,
    )
}

@Composable
fun ReverieAvailabilityCard(
    selectedMonth: YearMonth,
    firstFullMonth: YearMonth?,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Reverie · ${selectedMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${selectedMonth.year}",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
            )
            Text(
                text = firstFullMonth?.let { "Full monthly recap unlocks after $it." }
                    ?: "Keep listening to unlock your monthly Reverie recap.",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = folioTypewriterFontFamily()),
                color = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
