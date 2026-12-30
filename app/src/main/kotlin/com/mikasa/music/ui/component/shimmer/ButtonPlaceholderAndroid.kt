package com.mikasa.music.ui.component.shimmer

import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mikasa.music.ui.component.IrideSubtitlePlaceholderColor
import com.mikasa.music.ui.component.shimmer.ButtonPlaceholder as SharedButtonPlaceholder

@Composable
fun ButtonPlaceholder(modifier: Modifier = Modifier) {
    SharedButtonPlaceholder(
        modifier = modifier,
        height = ButtonDefaults.MinHeight,
        color = IrideSubtitlePlaceholderColor,
    )
}
