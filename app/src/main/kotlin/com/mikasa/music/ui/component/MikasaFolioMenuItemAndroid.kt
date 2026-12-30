package com.mikasa.music.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.mikasa.music.R

@Composable
internal fun MikasaFolioMenuItem(
    text: @Composable () -> Unit,
    leadingIcon: (@Composable () -> Unit)? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    destructive: Boolean = false,
    itemHeight: androidx.compose.ui.unit.Dp = MikasaFolio.MenuItemHeight,
    onClick: () -> Unit,
) {
    val menuInk = if (destructive) {
        MaterialTheme.colorScheme.error
    } else {
        LocalArtworkContentColor.current ?: Color.White
    }
    IrideSharedFolioMenuItem(
        text = text,
        contentColor = menuInk,
        selectedIcon = { color -> Icon(painterResource(R.drawable.check), null, tint = color) },
        leadingIcon = leadingIcon,
        selected = selected,
        enabled = enabled,
        itemHeight = itemHeight,
        onClick = onClick,
    )
}
