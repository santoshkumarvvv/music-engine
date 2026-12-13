package com.metrolist.innertube.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.ItemThumbnail
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

enum class StatPeriodFilter(val label: String) {
    WEEK("1W"), MONTH("1M"), YEAR("1Y"), ALL("ALL")
}

@Composable
fun StatPeriodSelector(
    selected: StatPeriodFilter,
    onSelect: (StatPeriodFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatPeriodFilter.entries.forEach { period ->
            val active = period == selected
            Surface(
                onClick = { onSelect(period) },
                shape = FolioShape(10.dp),
                color = if (active) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
                border = BorderStroke(1.dp, if (active) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = period.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = folioTypewriterFontFamily(),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                )
            }
        }
    }
}

@Composable
fun StatSummaryCard(
    label: String,
    value: String,
    caption: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = FolioShape(14.dp),
        color = MikasaColors.SurfaceCard,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = folioTypewriterFontFamily(),
                    letterSpacing = 1.sp,
                ),
                color = MikasaColors.RedSoft,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SatoshiFontFamily,
                    fontWeight = FontWeight.Black,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
            )
            if (!caption.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()),
                    color = MaterialTheme.colorScheme.textSecondary,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    SharedHomeSectionTitle(title = title)
}

@Composable
fun <T> TopItemsCarousel(
    items: List<T>,
    itemContent: @Composable (Int, T) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(items) { index, item ->
            itemContent(index, item)
        }
    }
}

@Composable
fun TopArtistCard(
    rank: Int,
    artist: ArtistEntity,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.width(120.dp).clickable(onClick = onClick)) {
        ItemThumbnail(
            thumbnailUrl = artist.thumbnailUrl,
            isActive = false,
            isPlaying = false,
            shape = CircleShape,
            artistArtwork = true,
            modifier = Modifier.size(120.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "#$rank ${artist.name}",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TopAlbumCard(
    rank: Int,
    album: AlbumEntity,
    @Suppress("UNUSED_PARAMETER") artists: List<ArtistEntity>,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.width(136.dp).clickable(onClick = onClick)) {
        ItemThumbnail(
            thumbnailUrl = album.thumbnailUrl,
            isActive = false,
            isPlaying = false,
            shape = FolioShape(8.dp),
            modifier = Modifier.size(136.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "#$rank ${album.title}",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TopSongCard(
    rank: Int,
    song: SongEntity,
    @Suppress("UNUSED_PARAMETER") artists: List<ArtistEntity>,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.width(136.dp).clickable(onClick = onClick)) {
        ItemThumbnail(
            thumbnailUrl = song.thumbnailUrl,
            isActive = false,
            isPlaying = false,
            shape = FolioShape(8.dp),
            modifier = Modifier.size(136.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "#$rank ${song.title}",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StatsDataBox(
    totalMinutes: Long,
    totalSongs: Int,
    totalArtists: Int,
    totalAlbums: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = IrideFolio.HorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StatSummaryCard("Minutes", totalMinutes.toString(), null, Modifier.weight(1f))
        StatSummaryCard("Songs", totalSongs.toString(), "$totalArtists artists · $totalAlbums albums", Modifier.weight(1f))
    }
}
