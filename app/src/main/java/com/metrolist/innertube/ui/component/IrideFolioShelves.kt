package com.metrolist.innertube.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.components.MetrolistIcons
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary
import com.metrolist.innertube.ui.utils.IrideMotion

/**
 * StarSound SharedHomeSectionTitle, IrideFolioShelfHeader, HomeSimilarityTitle (48dp),
 * SharedQuickPicksCarousel, CarouselPageIndicator, and Folio Shelf Tiles ported from Fhox-dev/StarSound.
 */
@Composable
fun SharedHomeSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    showNavigationArrow: Boolean = false,
) {
    IrideFolioShelfHeader(
        title = title,
        onClick = onClick,
        showNavigationArrow = showNavigationArrow,
        modifier = modifier,
    )
}

@Composable
fun IrideFolioShelfHeader(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    thumbnail: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showNavigationArrow: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = IrideFolio.HorizontalPadding)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (thumbnail != null) {
            thumbnail()
        }
        Column(modifier = Modifier.weight(1f)) {
            if (!label.isNullOrBlank()) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        letterSpacing = 0.8.sp,
                    ),
                    color = MikasaColors.RedSoft,
                    maxLines = 1,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = SatoshiFontFamily,
                    fontSize = IrideFolio.SectionTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showNavigationArrow && onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * StarSound HomeSimilarityTitle — exact 48dp circular artist / FolioShape(5dp) album thumbnail
 * with uppercase monospace "SIMILAR TO" label and Satoshi Bold display title.
 */
@Composable
fun HomeSimilarityTitle(
    name: String,
    thumbnailUrl: String?,
    isArtist: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = if (isArtist) CircleShape else FolioShape(5.dp)
    IrideFolioShelfHeader(
        label = "Similar to",
        title = name,
        thumbnail = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(shape)
                    .background(MikasaColors.SurfaceCard)
                    .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, shape),
                contentAlignment = Alignment.Center,
            ) {
                if (!thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = thumbnailUrl,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
        onClick = onClick,
        showNavigationArrow = false,
        modifier = modifier,
    )
}

@Composable
fun SharedQuickPicksCarousel(
    items: List<TrackItem>,
    playerState: PlayerUiState,
    onTrackClick: (Int) -> Unit,
    onMoreClick: (TrackItem) -> Unit,
    modifier: Modifier = Modifier,
    rowsPerPage: Int = 4,
) {
    if (items.isEmpty()) return
    val pages = remember(items, rowsPerPage) { items.chunked(rowsPerPage) }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            key = { page -> "qp_page_$page" },
            contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { pageIdx ->
            val pageTracks = pages[pageIdx]
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pageTracks.forEachIndexed { rowIdx, track ->
                    val globalIndex = pageIdx * rowsPerPage + rowIdx
                    val isActive = playerState.currentTrack?.videoId == track.videoId
                    StarSoundQuickPickRow(
                        track = track,
                        isActive = isActive,
                        isPlaying = isActive && playerState.isPlaying,
                        onClick = { onTrackClick(globalIndex) },
                        onMoreClick = { onMoreClick(track) },
                    )
                }
            }
        }
        if (pages.size > 1) {
            Spacer(modifier = Modifier.height(12.dp))
            CarouselPageIndicator(
                pageCount = pages.size,
                currentPage = pagerState.currentPage,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StarSoundQuickPickRow(
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
) {
    val thumbShape = FolioShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FolioShape(8.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onMoreClick,
            )
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(thumbShape)
                .background(MikasaColors.SurfaceCard)
                .border(
                    width = if (isActive) 1.dp else 0.6.dp,
                    color = if (isActive) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeItemSoft,
                    shape = thumbShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (!track.thumbnail.isNullOrBlank()) {
                AsyncImage(
                    model = track.thumbnail,
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (isActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.GraphicEq else MetrolistIcons.Play,
                        contentDescription = null,
                        tint = MikasaColors.RedBright,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = IrideFolio.ShelfItemFontSize,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isActive) MikasaColors.RedBright else MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 12.5.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.textPrimary.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun CarouselPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    val visibleCount = pageCount.coerceAtMost(7)
    if (visibleCount <= 1) return
    val clampedCurrent = currentPage.coerceIn(0, visibleCount - 1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IrideFolio.ShelfPagerFooterHeight),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(visibleCount) { idx ->
            val isSelected = idx == clampedCurrent
            val width by animateDpAsState(
                targetValue = if (isSelected) 16.dp else 5.dp,
                animationSpec = tween(IrideMotion.Short, easing = IrideMotion.EaseOutQuart),
                label = "dotWidth_$idx",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MikasaColors.RedPrimary
                        else Color.White.copy(alpha = 0.28f)
                    ),
            )
        }
    }
}

@Composable
fun StarSoundAlbumTile(
    album: AlbumCardData,
    size: Dp,
    onClick: () -> Unit,
) {
    val cardShape = FolioShape(8.dp)
    Column(
        modifier = Modifier
            .width(size)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(cardShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, cardShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!album.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = album.artworkUrl,
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.textTertiary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val caption = listOfNotNull(album.subtitle?.takeIf { it.isNotBlank() }, album.year?.toString())
            .joinToString(" • ")
        if (caption.isNotBlank()) {
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 11.5.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StarSoundArtistCircleTile(
    artist: ArtistProfile,
    size: Dp,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(size)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MikasaColors.SurfaceCard)
                .border(0.8.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!artist.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artist.avatarUrl,
                    contentDescription = artist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.textSecondary,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = folioTypewriterFontFamily(),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
