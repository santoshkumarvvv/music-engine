package com.mikasa.music.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.mikasa.music.R

/** Android resource adapter for the shared settings section renderer. */
@Composable
fun ExpandableSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    defaultExpanded: Boolean = false,
    icon: Painter? = null,
    iconTint: Color? = null,
    description: String = "",
    content: @Composable () -> Unit,
) {
    SharedExpandableSettingsSection(
        title = title,
        expandedIndicator = painterResource(R.drawable.expand_less),
        collapsedIndicator = painterResource(R.drawable.expand_more),
        modifier = modifier,
        defaultExpanded = defaultExpanded,
        icon = icon,
        description = description,
        content = content,
    )
}
