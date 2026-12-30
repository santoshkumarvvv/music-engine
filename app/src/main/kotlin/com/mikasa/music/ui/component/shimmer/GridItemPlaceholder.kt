package com.mikasa.music.ui.component.shimmer

import com.mikasa.music.ui.theme.FolioShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.mikasa.music.constants.GridItemSize
import com.mikasa.music.constants.GridItemsSizeKey
import com.mikasa.music.constants.GridThumbnailHeight
import com.mikasa.music.constants.SmallGridThumbnailHeight
import com.mikasa.music.constants.ThumbnailCornerRadius
import com.mikasa.music.utils.rememberEnumPreference

@Composable
fun GridItemPlaceHolder(
    modifier: Modifier = Modifier,
    thumbnailShape: Shape = FolioShape(ThumbnailCornerRadius),
    fillMaxWidth: Boolean = false,
) {
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)
    val gridHeight = if (gridItemSize == GridItemSize.BIG) GridThumbnailHeight else SmallGridThumbnailHeight
    SharedGridItemPlaceholder(
        gridHeight = gridHeight,
        modifier = modifier,
        thumbnailShape = thumbnailShape,
        fillMaxWidth = fillMaxWidth,
    )
}
