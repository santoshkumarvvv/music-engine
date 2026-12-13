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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.component.IrideFolioCollectionControlPanel
import com.metrolist.innertube.ui.component.IrideFolioRankedSongRow
import com.metrolist.innertube.ui.component.SharedHomeSectionTitle
import com.metrolist.innertube.ui.component.StarSoundAlbumTile
import com.metrolist.innertube.ui.component.StarSoundArtistCircleTile
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.upgradeThumbnailUrl
import com.metrolist.innertube.viewmodels.ArtistViewModel

/**
 * StarSound-faithful ArtistScreen (full-bleed artist portrait hero, Satoshi Bold title,
 * Crimson Follow pill, Play/Shuffle controls, ranked Top Songs, Albums & Related Artists)
 * wired to @HiltViewModel ArtistViewModel -> InnerTubeEngine.artist().
 */
@Composable
fun ArtistScreen(
    artist: ArtistProfile,
    playerState: PlayerUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTracks: (List<TrackItem>, Int) -> Unit,
    onShuffleTracks: (List<TrackItem>) -> Unit,
    onSongMoreClick: (TrackItem) -> Unit,
    onOpenAlbum: (AlbumCardData) -> Unit,
    onOpenArtist: (ArtistProfile) -> Unit,
    viewModel: ArtistViewModel = hiltViewModel(),
) {
    LaunchedEffect(artist.browseId, artist.name) {
        viewModel.load(artist)
    }

    val artistPage by viewModel.artistPage.collectAsStateWithLifecycle()
    val fallbackTracks by viewModel.fallbackTracks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isStarred by viewModel.isStarred.collectAsStateWithLifecycle()

    val heroImage = upgradeThumbnailUrl(artistPage?.artist?.thumbnail ?: artist.avatarUrl)
    val displayName = artistPage?.artist?.title?.ifBlank { artist.name } ?: artist.name
    val topTracks = artistPage?.topTracks?.takeIf { it.isNotEmpty() } ?: fallbackTracks
    val albums = (artistPage?.albums.orEmpty() + artistPage?.singles.orEmpty()).map { alb ->
        AlbumCardData(
            id = alb.id,
            title = alb.title.ifBlank { "Release" },
            subtitle = displayName,
            artworkUrl = upgradeThumbnailUrl(alb.thumbnail),
            isPlaylist = false,
            year = alb.year,
        )
    }
    val relatedArtists = artistPage?.relatedArtists.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        // Full-bleed Artist Portrait Header
        item(key = "artist_hero_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
            ) {
                if (!heroImage.isNullOrBlank()) {
                    AsyncImage(
                        model = heroImage,
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MikasaColors.SurfaceCard),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MikasaColors.RedSoft,
                            modifier = Modifier.size(68.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0x88000000),
                                0.55f to Color(0x33000000),
                                1f to MikasaColors.PureBlack,
                            )
                        ),
                )

                // Back Button + Follow Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x99000000))
                            .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Surface(
                        onClick = { viewModel.toggleStarArtist() },
                        shape = CircleShape,
                        color = if (isStarred) MaterialTheme.colorScheme.fillSelected else Color(0x99000000),
                        border = BorderStroke(
                            1.dp,
                            if (isStarred) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = if (isStarred) MikasaColors.RedBright else Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isStarred) "Following" else "Follow",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = folioTypewriterFontFamily(),
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = IrideFolio.HorizontalPadding, vertical = 14.dp),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = SatoshiFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    artistPage?.subscriberCountText?.takeIf { it.isNotBlank() }?.let { subs ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subs,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                            ),
                            color = MaterialTheme.colorScheme.textSecondary,
                        )
                    }
                }
            }
        }

        // Play + Shuffle Control Panel
        item(key = "artist_controls") {
            IrideFolioCollectionControlPanel(
                onPlayClick = { if (topTracks.isNotEmpty()) onPlayTracks(topTracks, 0) },
                onShuffleClick = { if (topTracks.isNotEmpty()) onShuffleTracks(topTracks) },
                enabled = topTracks.isNotEmpty(),
            )
        }

        if (isLoading && topTracks.isEmpty()) {
            item(key = "artist_loading") {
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

        // Top Songs
        if (topTracks.isNotEmpty()) {
            item(key = "artist_songs_header") {
                SharedHomeSectionTitle(title = "Top songs")
            }
            itemsIndexed(
                items = topTracks.take(15),
                key = { idx, t -> "artist_track_${idx}_${t.videoId}" },
            ) { idx, track ->
                val isActive = playerState.currentTrack?.videoId == track.videoId
                IrideFolioRankedSongRow(
                    rank = idx + 1,
                    track = track,
                    isActive = isActive,
                    isPlaying = isActive && playerState.isPlaying,
                    modifier = Modifier
                        .clickable { onPlayTracks(topTracks, idx) }
                        .padding(horizontal = IrideFolio.HorizontalPadding),
                    trailingContent = {
                        IconButton(onClick = { onSongMoreClick(track) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.textSecondary)
                        }
                    },
                )
            }
        }

        // Albums & Singles
        if (albums.isNotEmpty()) {
            item(key = "artist_albums") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SharedHomeSectionTitle(title = "Albums & singles")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(IrideFolio.ShelfItemSpacing),
                    ) {
                        itemsIndexed(albums, key = { idx, a -> "artist_alb_${idx}_${a.id}" }) { _, alb ->
                            StarSoundAlbumTile(album = alb, size = 152.dp, onClick = { onOpenAlbum(alb) })
                        }
                    }
                }
            }
        }

        // Related Artists
        if (relatedArtists.isNotEmpty()) {
            item(key = "artist_related") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SharedHomeSectionTitle(title = "Fans might also like")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = IrideFolio.HorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        itemsIndexed(relatedArtists, key = { idx, a -> "artist_rel_${idx}_${a.name}" }) { _, rel ->
                            StarSoundArtistCircleTile(artist = rel, size = 104.dp, onClick = { onOpenArtist(rel) })
                        }
                    }
                }
            }
        }
    }
}
