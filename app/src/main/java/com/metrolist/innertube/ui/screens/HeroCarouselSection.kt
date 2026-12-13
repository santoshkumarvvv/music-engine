package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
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
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.stableKey
import com.metrolist.innertube.ui.component.CarouselPageIndicator
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioShelfHeader
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.IBMPlexMonoBoldFontFamily
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary

private val HeroScrimColor = Color(0xFF101014)

/**
 * StarSound HeroCarouselSection ported directly from Fhox-dev/StarSound
 * (ui/screens/HeroCarouselSection.kt) using Coil 2 + Mikasa Pure Black & Crimson Red.
 */
@Composable
fun HeroCarouselSection(
    items: List<HeroCarouselItem.ArtistRadio>,
    onArtistClick: (ArtistProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val cardShape = FolioShape(14.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        IrideFolioShelfHeader(
            title = "Artists for you",
            showNavigationArrow = false,
        )
        HorizontalPager(
            state = pagerState,
            key = { page -> items.getOrNull(page)?.stableKey() ?: "hero_page_$page" },
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            pageSpacing = IrideFolio.ShelfItemSpacing,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val item = items.getOrNull(page) ?: return@HorizontalPager
            val profile = item.sourceProfile
                ?: ArtistProfile(item.artistName, item.coverUrl, browseId = item.artistId)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .clip(cardShape)
                    .background(MikasaColors.SurfaceCard)
                    .clickable { onArtistClick(profile) }
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard), cardShape),
            ) {
                if (!item.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.coverUrl,
                        contentDescription = item.artistName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF2D0A0E), MikasaColors.SurfaceCard, MikasaColors.PureBlack)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MikasaColors.RedSoft.copy(alpha = 0.7f),
                            modifier = Modifier.size(56.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.50f to Color.Transparent,
                                1f to HeroScrimColor.copy(alpha = 0.85f),
                            )
                        ),
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = item.artistName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = IBMPlexMonoBoldFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MikasaColors.RedPrimary),
                        )
                        Text(
                            text = "Explore artist",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontSize = 12.5.sp,
                            ),
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        CarouselPageIndicator(
            pageCount = items.size,
            currentPage = pagerState.currentPage,
        )
    }
}
