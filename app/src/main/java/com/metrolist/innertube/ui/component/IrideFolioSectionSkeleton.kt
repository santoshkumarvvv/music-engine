package com.metrolist.innertube.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * StarSound IrideFolioSectionSkeleton & IrideFolioShelfSkeleton ported to Mikasa.
 */
@Composable
fun IrideFolioSectionSkeleton(
    thumbnailSize: Dp,
    hero: Boolean = false,
    songs: Boolean = false,
    controls: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "folioSkeleton")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    val baseColor = MikasaColors.SkeletonBase.copy(alpha = pulse)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(164.dp)
                .height(22.dp)
                .clip(FolioShape(6.dp))
                .background(baseColor),
        )
        when {
            hero -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(184.dp)
                        .clip(FolioShape(14.dp))
                        .background(baseColor),
                )
            }
            songs -> {
                repeat(4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(FolioShape(6.dp))
                                .background(baseColor),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(14.dp)
                                    .clip(FolioShape(4.dp))
                                    .background(baseColor),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.42f)
                                    .height(11.dp)
                                    .clip(FolioShape(4.dp))
                                    .background(baseColor),
                            )
                        }
                    }
                }
            }
            controls -> {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(16.dp)
                                .clip(FolioShape(4.dp))
                                .background(baseColor),
                        )
                    }
                }
                IrideFolioShelfSkeleton(thumbnailSize)
            }
            else -> {
                IrideFolioShelfSkeleton(thumbnailSize)
            }
        }
    }
}

@Composable
fun IrideFolioShelfSkeleton(
    boxSize: Dp,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "folioShelfSkeleton")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "shelfSkeletonAlpha",
    )
    val baseColor = MikasaColors.SkeletonBase.copy(alpha = pulse)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .size(boxSize)
                    .clip(FolioShape(8.dp))
                    .background(baseColor),
            )
        }
    }
}
