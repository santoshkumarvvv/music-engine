package com.metrolist.innertube.ui.screens.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioSection
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard

/**
 * StarSound NewReleaseChartsShelf ported into its exact ui/screens/playlist/ package
 * from Fhox-dev/StarSound (ui/screens/playlist/NewReleaseCharts.kt).
 */
@Composable
fun NewReleaseChartsShelf(
    charts: List<DailyChart>,
    onChartClick: (List<TrackItem>) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (charts.isEmpty()) return
    IrideFolioSection(
        sectionKey = "home_charts",
        modifier = modifier,
    ) {
        SharedHomeSectionTitle(title = "New release charts")
        val chartsState = rememberLazyListState()
        LazyRow(
            state = chartsState,
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(
                items = charts,
                key = { idx, chart -> "home_chart_${idx}_${chart.market.code}" },
            ) { idx, chart ->
                val cardShape = FolioShape(8.dp)
                val coverThumb = chart.tracks.firstOrNull()?.thumbnail
                Column(
                    modifier = Modifier
                        .width(172.dp)
                        .clickable { onChartClick(chart.tracks) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(cardShape)
                            .background(MikasaColors.SurfaceCard)
                            .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, cardShape),
                    ) {
                        if (!coverThumb.isNullOrBlank()) {
                            AsyncImage(
                                model = coverThumb,
                                contentDescription = chart.market.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color(0x88000000),
                                        0.5f to Color(0x661A0407),
                                        1f to Color(0xE6050507),
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CHART 0${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MikasaColors.RedBright,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(MikasaColors.RedPrimary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Play chart",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = chart.market.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = SatoshiFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = chart.market.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = folioTypewriterFontFamily(),
                                    ),
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
