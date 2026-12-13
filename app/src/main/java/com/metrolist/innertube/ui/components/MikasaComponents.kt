package com.metrolist.innertube.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeItemSoft
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.ui.theme.textTertiary

/**
 * Horizontal chip shelf inspired by Metrolist's ChipShelf (48dp height, 8dp spacing, gold active pill).
 */
@Composable
fun <T> MikasaChipShelf(
    options: List<T>,
    selectedOption: T?,
    onSelectionChange: (T?) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    allLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (allLabel != null) {
            MikasaFilterPill(
                text = allLabel,
                selected = selectedOption == null,
                onClick = { onSelectionChange(null) },
            )
        }
        options.forEach { option ->
            val selected = selectedOption == option
            MikasaFilterPill(
                text = label(option),
                selected = selected,
                onClick = { onSelectionChange(if (selected && allLabel == null) null else option) },
            )
        }
    }
}

@Composable
fun MikasaFilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (selected) MikasaColors.GoldPrimary else MikasaColors.SurfaceCard
    val contentColor = if (selected) Color.White else MikasaColors.TextPrimary
    val borderColor = if (selected) MikasaColors.GoldBright else MikasaColors.BorderSubtle

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.height(36.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

/**
 * Section header with optional uppercase category label and optional Shuffle / Play All action pill.
 */
@Composable
fun MikasaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!label.isNullOrBlank()) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MikasaColors.GoldPrimary,
                    letterSpacing = 1.sp,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MikasaColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(50),
                color = MikasaColors.SurfaceActiveGold,
                border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = MikasaColors.GoldPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MikasaColors.GoldChampagne,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Full-bleed rounded Featured spotlight card at top of Home feed.
 */
@Composable
fun MikasaFeaturedCard(
    track: TrackItem,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onPlayClick,
        shape = RoundedCornerShape(22.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(212.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = track.thumbnail,
                contentDescription = track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Rich dark-to-gold gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x28000000),
                                Color(0x8809090B),
                                Color(0xEE09090B),
                            )
                        )
                    )
            )
            // Gold FEATURED pill badge top-start
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCC09090B),
                border = BorderStroke(1.dp, MikasaColors.GoldPrimary),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
            ) {
                Text(
                    text = "FEATURED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MikasaColors.GoldBright,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            // Title, artist, and gold circular Play button bottom row
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = track.title,
                        color = MikasaColors.TextPrimary,
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MikasaColors.GoldChampagne,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    onClick = onPlayClick,
                    shape = CircleShape,
                    color = MikasaColors.GoldPrimary,
                    contentColor = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(50.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play featured",
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Song list row inspired by Metrolist's HomeListItem / SongListItem with rounded 12dp art & gold active highlight.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MikasaSongRow(
    track: TrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    isStarred: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    onStarClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isActive) MikasaColors.SurfaceActiveGold else Color.Transparent
    val thumbShape = FolioShape(6.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FolioShape(10.dp))
            .background(bgColor)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onMoreClick,
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(thumbShape)
                .background(MikasaColors.SurfaceElevated)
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
                    tint = MikasaColors.RedSoft,
                    modifier = Modifier.size(22.dp),
                )
            }
            if (isActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x88000000)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MikasaColors.RedBright,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 14.5.sp,
                ),
                color = if (isActive) MikasaColors.RedBright else MaterialTheme.colorScheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val subtitle = buildString {
                append(track.artist)
                if (track.duration.isNotBlank() && track.duration != "--:--") {
                    append(" • ")
                    append(track.duration)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    fontSize = 12.sp,
                ),
                color = MaterialTheme.colorScheme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (onStarClick != null) {
            IconButton(
                onClick = onStarClick,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Star",
                    tint = if (isStarred) MikasaColors.RedBright else MaterialTheme.colorScheme.textTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Circular Artist carousel card with subtle gold rim.
 */
@Composable
fun MikasaArtistCard(
    artist: ArtistProfile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 96.dp,
) {
    Column(
        modifier = modifier
            .width(avatarSize + 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(MikasaColors.SurfaceElevated)
                .border(1.5.dp, MikasaColors.GoldSubtleBorder, CircleShape),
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
                    tint = MikasaColors.GoldPrimary,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelLarge,
            color = MikasaColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Album / Playlist square rounded card inspired by Metrolist's YTGridItem.
 */
@Composable
fun MikasaAlbumCard(
    album: AlbumCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 148.dp,
) {
    Column(
        modifier = modifier
            .width(cardWidth)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(MikasaColors.SurfaceElevated)
                .border(1.dp, MikasaColors.BorderSubtle, RoundedCornerShape(16.dp)),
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
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = MikasaColors.GoldPrimary,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.titleSmall,
            color = MikasaColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!album.subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = album.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MikasaColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Material 3 ModalBottomSheet song action menu (Play Now, Play Next, Star, Go to Artist).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MikasaSongActionSheet(
    track: TrackItem,
    isStarred: Boolean,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleStar: () -> Unit,
    onOpenArtist: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.textPrimary,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = FolioShape(18.dp),
                color = Color(0xEB0E0D11),
                border = BorderStroke(0.8.dp, MikasaColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = track.thumbnail,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(FolioShape(8.dp))
                            .background(MikasaColors.SurfaceElevated),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                            ),
                            color = MikasaColors.RedSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            ) {
                val actions = listOf(
                    Triple("Play now", Icons.Rounded.PlayArrow) { onPlayNow(); onDismiss() },
                    Triple("Next", Icons.AutoMirrored.Rounded.PlaylistAdd) { onPlayNext(); onDismiss() },
                    Triple(
                        if (isStarred) "Remove star" else "Add star",
                        if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    ) { onToggleStar(); onDismiss() },
                    Triple("Explore artist", Icons.Rounded.Person) { onOpenArtist(); onDismiss() },
                )
                actions.forEachIndexed { idx, (label, icon, onClick) ->
                    if (idx == 2) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.strokeItemSoft,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FolioShape(8.dp))
                            .clickable(onClick = onClick)
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (idx == 2 && isStarred) MikasaColors.RedBright else MaterialTheme.colorScheme.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = folioTypewriterFontFamily(),
                            ),
                            color = if (idx == 2 && isStarred) MikasaColors.RedBright else MaterialTheme.colorScheme.textPrimary,
                        )
                    }
                }
            }
        }
    }
}
