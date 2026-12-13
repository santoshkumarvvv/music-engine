package com.metrolist.innertube.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ui.theme.MikasaColors

/**
 * Clean Material 3 mood/genre tile adapted from Metrolist's HomeComponents.GenreCard.
 */
@Composable
fun GenreCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    shape: Shape = RoundedCornerShape(14.dp),
) {
    val containerColor = if (selected) MikasaColors.GoldPrimary else MikasaColors.SurfaceCard
    val contentColor = if (selected) androidx.compose.ui.graphics.Color.White else MikasaColors.TextPrimary
    val borderColor = if (selected) MikasaColors.GoldBright else MikasaColors.GoldSubtleBorder

    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(50.dp)
            .tvFocusHighlight(shape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Clean Material 3 section header adapted from Metrolist's HomeComponents.SectionTitle.
 */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    thumbnailUrl: String? = null,
    isArtistEndpoint: Boolean = false,
    seeAllLabel: String? = null,
    showSeeAllLabel: Boolean = true,
    shuffleLabel: String? = null,
    playAllLabel: String? = null,
    onClick: (() -> Unit)? = null,
    onPlayAllClick: (() -> Unit)? = null,
    onShuffleClick: (() -> Unit)? = null,
    isWide: Boolean = false,
) {
    val titleStyle = if (isWide) {
        MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
    } else {
        MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = seeAllLabel ?: "See all",
                            onClick = onClick,
                        )
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            val thumbShape = if (isArtistEndpoint) artistArtworkShape else RoundedCornerShape(10.dp)
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(thumbShape)
                    .background(MikasaColors.SurfaceElevated)
                    .border(1.dp, MikasaColors.GoldSubtleBorder, thumbShape),
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            if (!label.isNullOrBlank()) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MikasaColors.GoldPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            Text(
                text = title,
                style = titleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MikasaColors.TextPrimary,
            )
        }

        when {
            onClick != null -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showSeeAllLabel && !seeAllLabel.isNullOrBlank()) {
                        Text(
                            text = seeAllLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MikasaColors.GoldChampagne,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                    SectionActionButton(
                        icon = MetrolistIcons.ChevronRight,
                        contentDescription = seeAllLabel ?: "See all",
                    )
                }
            }

            onShuffleClick != null -> {
                SectionActionButton(
                    icon = MetrolistIcons.Shuffle,
                    contentDescription = shuffleLabel ?: "Shuffle",
                    onClick = onShuffleClick,
                )
            }

            onPlayAllClick != null -> {
                SectionActionButton(
                    icon = MetrolistIcons.Play,
                    contentDescription = playAllLabel ?: "Play all",
                    onClick = onPlayAllClick,
                )
            }
        }
    }
}

@Composable
private fun SectionActionButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: (() -> Unit)? = null,
) {
    val pillShape = RoundedCornerShape(100.dp)
    val content: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MikasaColors.GoldChampagne,
                modifier = Modifier.size(18.dp),
            )
        }
    }

    if (onClick != null) {
        Surface(
            modifier = Modifier.size(38.dp, 30.dp),
            shape = pillShape,
            color = MikasaColors.SurfaceActiveGold,
            border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
            onClick = onClick,
            content = content,
        )
    } else {
        Surface(
            modifier = Modifier.size(38.dp, 30.dp),
            shape = pillShape,
            color = MikasaColors.SurfaceActiveGold,
            border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
            content = content,
        )
    }
}

/**
 * Clean 2-column Material 3 Album / Playlist Grid Card for Home ALBUM_GRID section.
 */
@Composable
fun MikasaAlbumGridCard(
    album: AlbumCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, MikasaColors.BorderSubtle),
        modifier = modifier.tvFocusHighlight(RoundedCornerShape(16.dp)),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MikasaColors.SurfaceElevated),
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
                        imageVector = MetrolistIcons.Album,
                        contentDescription = null,
                        tint = MikasaColors.GoldPrimary,
                        modifier = Modifier.size(34.dp),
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
}
