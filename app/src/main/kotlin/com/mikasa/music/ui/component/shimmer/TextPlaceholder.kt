package com.mikasa.music.ui.component.shimmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import com.mikasa.music.ui.theme.FolioShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import com.mikasa.music.ui.theme.IrideDesignTokens
import com.mikasa.music.ui.component.IrideTitlePlaceholderColor

@Composable
fun TextPlaceholder(
    modifier: Modifier = Modifier,
    height: Dp = IrideDesignTokens.TextPlaceholderHeight,
    shape: CornerBasedShape = FolioShape(IrideDesignTokens.TextPlaceholderCorner)
) {
    Box(
        modifier = modifier
            .padding(vertical = IrideDesignTokens.TextPlaceholderVerticalPadding)
            .height(height)
            .fillMaxWidth(remember {
                IrideDesignTokens.TextPlaceholderMinimumWidthFraction +
                    Random.nextFloat() * IrideDesignTokens.TextPlaceholderWidthVariance
            })
            .clip(shape)
            .background(IrideTitlePlaceholderColor)
    )
}
