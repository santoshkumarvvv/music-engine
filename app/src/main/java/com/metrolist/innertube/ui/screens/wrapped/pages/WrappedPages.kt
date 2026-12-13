package com.metrolist.innertube.ui.screens.wrapped.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.innertube.db.entities.Album
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.SongWithStats
import com.metrolist.innertube.ui.component.IrideFolioPrimaryButton
import com.metrolist.innertube.ui.theme.AntonFontFamily
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.innertube.wrapped.MessagePair

@Composable
private fun WrappedSlideShell(
    eyebrow: String,
    headline: String,
    subtitle: String = "",
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = folioTypewriterFontFamily(),
                letterSpacing = 1.6.sp,
            ),
            color = MikasaColors.RedBright,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = headline,
            fontFamily = AntonFontFamily,
            fontSize = 48.sp,
            lineHeight = 54.sp,
            color = MaterialTheme.colorScheme.textPrimary,
            textAlign = TextAlign.Center,
        )
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = folioTypewriterFontFamily()),
                color = MaterialTheme.colorScheme.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}

@Composable
fun WrappedIntro(onNext: () -> Unit) = WrappedSlideShell(
    eyebrow = "Mikasa Wrapped",
    headline = "YOUR YEAR IN SOUND",
    subtitle = "Swipe up or tap to begin",
    action = {
        IrideFolioPrimaryButton(onClick = onNext) {
            Text("Start", fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold)
        }
    },
)

@Composable
fun WrappedMinutesTease(
    messagePair: MessagePair,
    onNavigateForward: () -> Unit,
    @Suppress("UNUSED_PARAMETER") isDataReady: Boolean,
) = WrappedSlideShell(
    eyebrow = "Listening Time",
    headline = messagePair.tease,
    action = {
        IrideFolioPrimaryButton(onClick = onNavigateForward) {
            Text("Reveal", fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold)
        }
    },
)

@Composable
fun WrappedMinutesScreen(
    messagePair: MessagePair,
    totalMinutes: Long,
    @Suppress("UNUSED_PARAMETER") isVisible: Boolean,
) = WrappedSlideShell("Minutes Listened", "$totalMinutes MIN", messagePair.reveal)

@Composable
fun WrappedTotalSongsScreen(uniqueSongCount: Int, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell("Unique Songs", "$uniqueSongCount SONGS")

@Composable
fun WrappedTopSongScreen(topSong: SongWithStats?, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell("Top Song", topSong?.song?.title ?: "—", topSong?.song?.artist.orEmpty())

@Composable
fun WrappedTop5SongsScreen(topSongs: List<SongWithStats>, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell(
        "Top 5 Songs",
        "ON REPEAT",
        topSongs.mapIndexed { i, s -> "${i + 1}. ${s.song.title}" }.joinToString("\n"),
    )

@Composable
fun WrappedTotalAlbumsScreen(uniqueAlbumCount: Int, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell("Unique Albums", "$uniqueAlbumCount ALBUMS")

@Composable
fun WrappedTopAlbumScreen(topAlbum: Album?, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell("Top Album", topAlbum?.title ?: "—")

@Composable
fun WrappedTop5AlbumsScreen(topAlbums: List<Album>, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell(
        "Top 5 Albums",
        "FAVORITE RECORDS",
        topAlbums.mapIndexed { i, a -> "${i + 1}. ${a.title}" }.joinToString("\n"),
    )

@Composable
fun WrappedTotalArtistsScreen(uniqueArtistCount: Int, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell("Unique Artists", "$uniqueArtistCount ARTISTS")

@Composable
fun WrappedTopArtistScreen(topArtist: Artist?, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell("Top Artist", topArtist?.title ?: "—")

@Composable
fun WrappedTop5ArtistsScreen(topArtists: List<Artist>, @Suppress("UNUSED_PARAMETER") isVisible: Boolean) =
    WrappedSlideShell(
        "Top 5 Artists",
        "MOST PLAYED",
        topArtists.mapIndexed { i, a -> "${i + 1}. ${a.title}" }.joinToString("\n"),
    )

@Composable
fun PlaylistPage() = WrappedSlideShell("Your Recap Mix", "WRAPPED PLAYLIST", "Saved in your Mikasa Library")

@Composable
fun ConclusionPage(onClose: () -> Unit) = WrappedSlideShell(
    eyebrow = "See you next year",
    headline = "THAT'S A WRAP",
    action = {
        IrideFolioPrimaryButton(onClick = onClose) {
            Text("Done", color = Color.White, fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold)
        }
    },
)
