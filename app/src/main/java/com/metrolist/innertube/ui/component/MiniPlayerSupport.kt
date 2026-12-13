package com.metrolist.innertube.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors

class BottomSheetState(
    var isCollapsed: Boolean = true,
) {
    fun expandSoft() {
        isCollapsed = false
    }

    fun collapseSoft() {
        isCollapsed = true
    }
}

@Composable
fun PillShimmerSkeleton(
    @Suppress("UNUSED_PARAMETER") isTopLevelRoute: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(FolioShape(20.dp))
            .background(MikasaColors.SkeletonBase),
    )
}

object Icon {
    @Composable
    fun Explicit(modifier: Modifier = Modifier) {
        Text(
            text = "E",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = modifier.padding(end = 4.dp),
        )
    }
}
