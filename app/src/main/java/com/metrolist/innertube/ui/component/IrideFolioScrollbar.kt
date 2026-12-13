package com.metrolist.innertube.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * StarSound IrideFolioScrollbar — minimal crimson scroll progress indicator for long LazyColumns.
 */
@Composable
fun IrideFolioScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val isScrolling by remember(listState) {
        derivedStateOf { listState.isScrollInProgress }
    }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 24.dp, horizontal = 3.dp)
            .width(3.dp)
            .alpha(if (isScrolling) 0.7f else 0f)
            .clip(CircleShape)
            .background(MikasaColors.RedPrimary),
    )
}
