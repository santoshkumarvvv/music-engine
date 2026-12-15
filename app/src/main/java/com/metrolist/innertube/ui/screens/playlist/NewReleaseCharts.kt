package com.metrolist.innertube.ui.screens.playlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * Freshly built two-column Country Chart Grid with offline-safe Canvas vector flags
 * and crisp "Top 100" typography in Mikasa's Pure Black + Crimson Red design system.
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
        SharedHomeSectionTitle(title = "Top 100 Charts")
        val rows = charts.chunked(2)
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
    val shape = FolioShape(14.dp)
    val cover = chart.tracks.firstOrNull()?.thumbnail
    val code = chart.market.code.lowercase()
    val countryName = chart.market.title
        .removePrefix("Top 100 · ")
        .removePrefix("Top 100 - ")
        .ifBlank { code.uppercase() }

    Surface(
        onClick = onClick,
        shape = shape,
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier.height(114.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!cover.isNullOrBlank()) {
                AsyncImage(
                    model = cover,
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
                            0f to Color(0xB809090B),
                            0.55f to Color(0xD414070A),
                            1f to Color(0xF509090B),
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
                    MikasaCountryFlagBadge(code = code)
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MikasaColors.RedPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play $countryName Top 100",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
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

@Composable
private fun MikasaCountryFlagBadge(code: String) {
    val badgeShape = RoundedCornerShape(5.dp)
    Box(
        modifier = Modifier
            .size(width = 36.dp, height = 24.dp)
            .clip(badgeShape)
            .background(Color(0xFF18181D))
            .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, badgeShape),
        contentAlignment = Alignment.Center,
    ) {
        if (code == "global") {
            Icon(
                imageVector = Icons.Rounded.Public,
                contentDescription = "Global",
                tint = MikasaColors.RedSoft,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                when (code) {
                    "in" -> {
                        drawRect(Color(0xFFFF9933), Offset(0f, 0f), Size(w, h / 3f))
                        drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                        drawRect(Color(0xFF138808), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                        drawCircle(Color(0xFF000080), radius = h * 0.13f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 1.5f))
                    }
                    "fr" -> {
                        drawRect(Color(0xFF002395), Offset(0f, 0f), Size(w / 3f, h))
                        drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                        drawRect(Color(0xFFED2939), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                    }
                    "jp" -> {
                        drawRect(Color.White)
                        drawCircle(Color(0xFFBC002D), radius = h * 0.28f, center = Offset(w / 2f, h / 2f))
                    }
                    "mx" -> {
                        drawRect(Color(0xFF006847), Offset(0f, 0f), Size(w / 3f, h))
                        drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                        drawRect(Color(0xFFCE1126), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                        drawCircle(Color(0xFF8C5A2B), radius = h * 0.14f, center = Offset(w / 2f, h / 2f))
                    }
                    "gb" -> {
                        drawRect(Color(0xFF012169))
                        drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.16f)
                        drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.16f)
                        drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.08f)
                        drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.08f)
                        drawRect(Color.White, Offset(w * 0.40f, 0f), Size(w * 0.20f, h))
                        drawRect(Color.White, Offset(0f, h * 0.36f), Size(w, h * 0.28f))
                        drawRect(Color(0xFFC8102E), Offset(w * 0.44f, 0f), Size(w * 0.12f, h))
                        drawRect(Color(0xFFC8102E), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                    }
                    "us" -> {
                        drawRect(Color.White)
                        val stripeH = h / 7f
                        for (i in 0 until 7 step 2) {
                            drawRect(Color(0xFFB22234), Offset(0f, i * stripeH), Size(w, stripeH))
                        }
                        drawRect(Color(0xFF3C3B6E), Offset(0f, 0f), Size(w * 0.44f, h * 0.56f))
                    }
                    "ar" -> {
                        drawRect(Color(0xFF74ACDF), Offset(0f, 0f), Size(w, h / 3f))
                        drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                        drawRect(Color(0xFF74ACDF), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                        drawCircle(Color(0xFFF6B40E), radius = h * 0.12f, center = Offset(w / 2f, h / 2f))
                    }
                    "au" -> {
                        drawRect(Color(0xFF00008B))
                        drawRect(Color.White, Offset(w * 0.16f, 0f), Size(w * 0.08f, h * 0.5f))
                        drawRect(Color.White, Offset(0f, h * 0.20f), Size(w * 0.44f, h * 0.10f))
                        drawRect(Color(0xFFFF0000), Offset(w * 0.18f, 0f), Size(w * 0.04f, h * 0.5f))
                        drawRect(Color(0xFFFF0000), Offset(0f, h * 0.225f), Size(w * 0.44f, h * 0.05f))
                        drawCircle(Color.White, radius = h * 0.08f, center = Offset(w * 0.22f, h * 0.74f))
                        drawCircle(Color.White, radius = h * 0.055f, center = Offset(w * 0.75f, h * 0.30f))
                        drawCircle(Color.White, radius = h * 0.055f, center = Offset(w * 0.68f, h * 0.55f))
                        drawCircle(Color.White, radius = h * 0.055f, center = Offset(w * 0.80f, h * 0.72f))
                    }
                    "by" -> {
                        drawRect(Color(0xFFD22730), Offset(0f, 0f), Size(w, h * 0.67f))
                        drawRect(Color(0xFF009739), Offset(0f, h * 0.67f), Size(w, h * 0.33f))
                        drawRect(Color.White, Offset(0f, 0f), Size(w * 0.16f, h))
                        drawRect(Color(0xFFD22730), Offset(w * 0.04f, h * 0.15f), Size(w * 0.08f, h * 0.70f))
                    }
                    "be" -> {
                        drawRect(Color(0xFF141414), Offset(0f, 0f), Size(w / 3f, h))
                        drawRect(Color(0xFFFDDA24), Offset(w / 3f, 0f), Size(w / 3f, h))
                        drawRect(Color(0xFFEF3340), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                    }
                    "br" -> {
                        drawRect(Color(0xFF009B3A))
                        val diamond = Path().apply {
                            moveTo(w / 2f, h * 0.14f)
                            lineTo(w * 0.86f, h / 2f)
                            lineTo(w / 2f, h * 0.86f)
                            lineTo(w * 0.14f, h / 2f)
                            close()
                        }
                        drawPath(diamond, Color(0xFFFEDF00))
                        drawCircle(Color(0xFF002776), radius = h * 0.21f, center = Offset(w / 2f, h / 2f))
                    }
                    "de" -> {
                        drawRect(Color(0xFF141414), Offset(0f, 0f), Size(w, h / 3f))
                        drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                        drawRect(Color(0xFFFFCE00), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                    }
                    else -> {
                        drawRect(Color(0xFF2B0A0E))
                        drawCircle(MikasaColors.RedPrimary, radius = h * 0.24f, center = Offset(w / 2f, h / 2f))
                    }
                }
            }
        }
    }
}
