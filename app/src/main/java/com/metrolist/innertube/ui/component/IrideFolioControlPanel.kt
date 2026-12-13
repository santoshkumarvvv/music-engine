package com.metrolist.innertube.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * StarSound IrideFolioControlPanel — pill action capsule (e.g. [Star | More] in MP3 Player).
 */
@Composable
fun IrideFolioControlPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = Color(0xFF3E3E44),
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF131317),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            content = content,
        )
    }
}
