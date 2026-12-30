package com.mikasa.music.ui.component.shimmer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.mikasa.music.ui.theme.FolioShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.mikasa.music.ui.theme.IrideDesignTokens
import com.mikasa.music.ui.component.ArtworkPlaceholder
import com.mikasa.music.ui.component.PlaceholderTextLines

@Composable
fun ListItemPlaceHolder(
    modifier: Modifier = Modifier,
    thumbnailShape: Shape = FolioShape(IrideDesignTokens.ThumbnailCornerRadius),
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
        modifier
            .height(IrideDesignTokens.ListItemHeight)
            .padding(horizontal = IrideDesignTokens.ListItemHorizontalPadding),
    ) {
        ArtworkPlaceholder(
            modifier =
            Modifier
                .padding(IrideDesignTokens.ListThumbnailPadding)
                .size(IrideDesignTokens.ListThumbnailSize)
                .clip(thumbnailShape),
        )

        Column(
            modifier =
            Modifier
                .weight(1f)
                .padding(horizontal = IrideDesignTokens.ListItemTextHorizontalPadding),
        ) {
            PlaceholderTextLines()
        }
    }
}
