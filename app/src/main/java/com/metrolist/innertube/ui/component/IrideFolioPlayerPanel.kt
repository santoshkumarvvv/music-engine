package com.metrolist.innertube.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.FolioShape

/**
 * StarSound IrideFolioPlayerPanel — framed MP3 display bezel container (`FolioShape(18dp)`).
 */
@Composable
fun IrideFolioPlayerPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = Color(0xFF3E3E44),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = FolioShape(18.dp),
        color = Color(0xFF0A0A0D),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            content = content,
        )
    }
}
