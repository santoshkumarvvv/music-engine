package com.metrolist.innertube.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.utils.irideDepthEnter

/**
 * StarSound IrideFolio visual protocol metrics & IridePageLayout ported from Fhox-dev/StarSound
 * (ui/component/IrideFolio.kt) and tuned to Mikasa Pure Black + Crimson Red.
 */
object IrideFolio {
    val HorizontalPadding: Dp = 20.dp
    val ShelfItemSpacing: Dp = 12.dp
    val ShelfMosaicGap: Dp = 4.05.dp
    val ShelfPagerFooterHeight: Dp = 22.dp
    val SettingsCornerRadius: Dp = 20.dp
    val SettingsBorderWidth: Dp = 1.dp
    val MiniPlayerDividerStroke: Dp = 0.5.dp
    val DockCornerRadius: Dp = 24.dp

    val TitleFontSize = 34.sp
    val SectionTitleFontSize = 22.sp
    val ShelfItemFontSize = 15.sp
    val ShelfDetailFontSize = 12.5.sp
    val ShelfLabelFontSize = 13.sp
    val DialogTitleFontSize = 20.sp
    val DialogCornerRadius: Dp = 20.dp
    val DialogContentPadding: Dp = 20.dp

    const val TopScrimOpacity = 1f

    fun topScrimBrush(color: Color) = Brush.verticalGradient(
        colorStops = Array(33) { index ->
            val fraction = index / 32f
            val fade = fraction * fraction * fraction * (fraction * (fraction * 6f - 15f) + 10f)
            fraction to color.copy(alpha = TopScrimOpacity * (1f - fade).coerceIn(0f, 1f))
        },
    )

    fun bottomScrimBrush(color: Color, startFraction: Float = 0f, endFraction: Float = 1f) =
        Brush.verticalGradient(
            colorStops = Array(33) { index ->
                val fraction = index / 32f
                val fade = fraction * fraction * fraction * (fraction * (fraction * 6f - 15f) + 10f)
                (startFraction + fraction * (endFraction - startFraction)) to
                    color.copy(alpha = color.alpha * fade)
            },
        )
}

/**
 * StarSound IridePageLayout — Pure Black editorial scroll container where the bold Satoshi
 * display title sits at index 0 and scrolls naturally with the content, with zero top bar chrome.
 */
@Composable
fun IridePageLayout(
    title: String,
    state: LazyListState,
    bottomPadding: Dp,
    screenProgress: Float = 1f,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        state = state,
        contentPadding = PaddingValues(top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .irideDepthEnter(progress = { screenProgress }, intensity = 0.4f),
    ) {
        item(key = "iride_page_title_$title") {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SatoshiFontFamily,
                    fontSize = IrideFolio.TitleFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding)
                    .padding(top = 8.dp, bottom = 2.dp),
            )
        }
        content()
    }
}
