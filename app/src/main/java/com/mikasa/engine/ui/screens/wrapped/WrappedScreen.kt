package com.mikasa.engine.ui.screens.wrapped

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.mikasa.engine.MusicPlayerController
import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.MusicDatabase
import com.mikasa.engine.ui.component.CarouselPageIndicator
import com.mikasa.engine.ui.component.IrideFolioPrimaryButton
import com.mikasa.engine.ui.theme.AntonFontFamily
import com.mikasa.engine.ui.theme.FolioShape
import com.mikasa.engine.ui.theme.MikasaColors
import com.mikasa.engine.ui.theme.folioTypewriterFontFamily
import com.mikasa.engine.ui.theme.textPrimary
import com.mikasa.engine.ui.theme.textSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Mikasa Wrapped suite: WrappedConstants, WrappedData, WrappedState, WrappedManager,
 * WrappedAudioService, WrappedViewModel (@HiltViewModel), and interactive WrappedScreen pager.
 */
object WrappedConstants {
    const val YEAR = 2026
    const val PAGE_COUNT = 4
}

data class WrappedState(
    val totalPlays: Int = 0,
    val starredCount: Int = 0,
    val topTrack: TrackItem? = null,
    val topArtist: String = "Mikasa",
)

object WrappedManager {
    fun summarize(plays: Int, starred: List<TrackItem>): WrappedState {
        val topArtist = starred
            .groupingBy { it.artist.substringBefore("•").trim() }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
            ?: "Mikasa"
        return WrappedState(
            totalPlays = plays,
            starredCount = starred.size,
            topTrack = starred.firstOrNull(),
            topArtist = topArtist,
        )
    }
}

object WrappedAudioService {
    fun previewTrack(track: TrackItem?) {
        if (track != null) MusicPlayerController.playQueue(listOf(track), 0)
    }
}

@HiltViewModel
class WrappedViewModel @Inject constructor(
    database: MusicDatabase,
) : ViewModel() {

    val state: StateFlow<WrappedState> = combine(
        database.playEventCountSince(0L),
        MusicPlayerController.starredTracks,
        database.mostPlayedSongs(0L, limit = 10),
        MusicPlayerController.cachedHomeTracks,
    ) { plays, starred, dbSongs, homeFallback ->
        val pool = when {
            starred.isNotEmpty() -> starred
            dbSongs.isNotEmpty() -> dbSongs.map { it.toTrackItem() }
            else -> homeFallback
        }
        WrappedManager.summarize(plays, pool)
    }.stateIn(viewModelScope, SharingStarted.Lazily, WrappedState())
}

@Composable
fun WrappedScreen(
    bottomContentPadding: Dp,
    onClose: () -> Unit,
    viewModel: WrappedViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { WrappedConstants.PAGE_COUNT })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF28060B), MikasaColors.PureBlack, Color(0xFF140407)))
            )
            .padding(bottom = bottomContentPadding + 20.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                when (page) {
                    0 -> {
                        Text(
                            text = "EDITION ${WrappedConstants.YEAR}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                letterSpacing = 1.6.sp,
                            ),
                            color = MikasaColors.RedBright,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "WRAPPED",
                            fontFamily = AntonFontFamily,
                            fontSize = 62.sp,
                            color = MaterialTheme.colorScheme.textPrimary,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Your Mikasa listening recap · Swipe to explore",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = folioTypewriterFontFamily()),
                            color = MaterialTheme.colorScheme.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                    1 -> {
                        Text(
                            text = "TOP ARTIST",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                letterSpacing = 1.4.sp,
                            ),
                            color = MikasaColors.RedBright,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = state.topArtist,
                            fontFamily = AntonFontFamily,
                            fontSize = 46.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                    2 -> {
                        Text(
                            text = "YOUR NUMBERS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                letterSpacing = 1.4.sp,
                            ),
                            color = MikasaColors.RedBright,
                        )
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            shape = FolioShape(18.dp),
                            color = Color(0xCC0D0A0C),
                            border = BorderStroke(1.dp, MikasaColors.RedSubtleBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(22.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${state.totalPlays}", fontFamily = AntonFontFamily, fontSize = 40.sp, color = Color.White)
                                    Text("PLAYS", style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()), color = MikasaColors.RedSoft)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${state.starredCount}", fontFamily = AntonFontFamily, fontSize = 40.sp, color = Color.White)
                                    Text("STARRED", style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()), color = MikasaColors.RedSoft)
                                }
                            }
                        }
                    }
                    else -> {
                        Text(
                            text = "THAT'S A WRAP",
                            fontFamily = AntonFontFamily,
                            fontSize = 48.sp,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(18.dp))
                        IrideFolioPrimaryButton(onClick = onClose) {
                            Text("Back to Mikasa", fontFamily = folioTypewriterFontFamily(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CarouselPageIndicator(pageCount = WrappedConstants.PAGE_COUNT, currentPage = pagerState.currentPage)
            Spacer(Modifier.height(8.dp))
            Surface(
                onClick = onClose,
                shape = CircleShape,
                color = Color(0x88000000),
                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = folioTypewriterFontFamily()),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                )
            }
        }
    }
}
