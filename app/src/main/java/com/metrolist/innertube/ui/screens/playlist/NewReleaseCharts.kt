package com.metrolist.innertube.ui.screens.playlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
 * Country Chart Grid shelf featuring crisp flag imagery and "Top 100" labels
 * styled with Mikasa's Pure Black + Crimson Red design tokens.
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
        SharedHomeSectionTitle(title = "Charts · Top 100")
        val rows = charts.take(8).chunked(2)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = IrideFolio.HorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { chart ->
                        CountryChartGridCard(
                            chart = chart,
                            onClick = { onChartClick(chart.tracks) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CountryChartGridCard(
    chart: DailyChart,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = FolioShape(14.dp)
    val coverThumb = chart.tracks.firstOrNull()?.thumbnail
    val code = chart.market.code.lowercase()
    val isGlobal = code == "global" || code.length != 2
    val countryName = chart.market.title
        .removePrefix("Top 100 · ")
        .removePrefix("Top 100 - ")
        .ifBlank { code.uppercase() }

    Surface(
        onClick = onClick,
        shape = cardShape,
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier.height(118.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!coverThumb.isNullOrBlank()) {
                AsyncImage(
                    model = coverThumb,
                    contentDescription = countryName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0xA609090B),
                            0.55f to Color(0xCC180609),
                            1f to Color(0xF209090B),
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
                    if (isGlobal) {
                        Box(
                            modifier = Modifier
                                .size(width = 34.dp, height = 24.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF1F0B0E))
                                .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = "Global",
                                tint = MikasaColors.RedSoft,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(width = 34.dp, height = 24.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MikasaColors.Obsidian)
                                .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AsyncImage(
                                model = "https://flagcdn.com/w160/$code.png",
                                contentDescription = "$countryName flag",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MikasaColors.RedPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play $countryName Top 100",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Top 100",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp,
                        ),
                        color = MikasaColors.RedBright,
                        maxLines = 1,
                    )
                    Text(
                        text = countryName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SatoshiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
