package com.metrolist.innertube.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioCollectionControlPanel
import com.metrolist.innertube.ui.component.IrideFolioRankedSongRow
import com.metrolist.innertube.ui.component.ItemThumbnail
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.viewmodels.AlbumViewModel

/**
 * StarSound-faithful AlbumScreen (centered squircle artwork, Satoshi Bold title,
 * Play/Shuffle controls, numbered tracklist) wired to @HiltViewModel AlbumViewModel.
 */
@Composable
fun AlbumScreen(
    album: AlbumCardData,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    viewModel: AlbumViewModel = hiltViewModel(),
) {
    LaunchedEffect(album.id) {
        viewModel.load(album)
    }

    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        item(key = "album_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MikasaColors.SurfaceCard)
                        .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
        }

        item(key = "album_artwork_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ItemThumbnail(
                    thumbnailUrl = album.artworkUrl,
                    isActive = false,
                    isPlaying = false,
                    shape = FolioShape(14.dp),
                    modifier = Modifier.size(224.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = album.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SatoshiFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = listOfNotNull(album.subtitle?.takeIf { it.isNotBlank() }, album.year?.toString())
                    .joinToString(" • ")
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = folioTypewriterFontFamily(),
                        ),
                        color = MaterialTheme.colorScheme.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        item(key = "album_controls") {
            IrideFolioCollectionControlPanel(
                onPlayClick = { if (tracks.isNotEmpty()) onPlayTracks(tracks, 0) },
                onShuffleClick = { if (tracks.isNotEmpty()) onShuffleTracks(tracks) },
                enabled = tracks.isNotEmpty(),
            )
        }

        if (isLoading && tracks.isEmpty()) {
            item(key = "album_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MikasaColors.RedPrimary)
                }
            }
        }

        itemsIndexed(
            items = tracks,
            key = { idx, t -> "album_track_${idx}_${t.videoId}" },
        ) { idx, track ->
            val isActive = playerState.currentTrack?.videoId == track.videoId
            IrideFolioRankedSongRow(
                rank = idx + 1,
                track = track,
                isActive = isActive,
                isPlaying = isActive && playerState.isPlaying,
                modifier = Modifier
                    .clickable { onPlayTracks(tracks, idx) }
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                trailingContent = {
                    IconButton(onClick = { onSongMoreClick(track) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.textSecondary)
                    }
                },
            )
        }
    }
}
