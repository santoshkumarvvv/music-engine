package com.metrolist.innertube.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.recognition.MusicRecognitionService
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary
import com.metrolist.shazamkit.models.RecognitionStatus
import kotlinx.coroutines.launch

@Composable
fun RecognitionScreen(
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayTrack: (TrackItem) -> Unit,
) {
    val context = LocalContext.current
    val status by MusicRecognitionService.recognitionStatus.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack)
            .padding(top = 12.dp, bottom = bottomContentPadding + 24.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
            Text(
                text = "Music recognition",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SatoshiFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                ),
                color = MaterialTheme.colorScheme.textPrimary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = IrideFolio.HorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                onClick = { scope.launch { MusicRecognitionService.recognize(context) } },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.fillSelected,
                border = BorderStroke(2.dp, MikasaColors.RedPrimary),
                modifier = Modifier.size(156.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Identify music",
                        tint = MikasaColors.RedBright,
                        modifier = Modifier.size(58.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = when (val s = status) {
                    is RecognitionStatus.Ready -> "Tap to identify a song"
                    is RecognitionStatus.Listening -> "Listening…"
                    is RecognitionStatus.Processing -> "Matching fingerprint…"
                    is RecognitionStatus.Success -> "Match found: ${s.result.title}"
                    is RecognitionStatus.NoMatch -> s.message
                    is RecognitionStatus.Error -> s.message
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = folioTypewriterFontFamily()),
                color = MaterialTheme.colorScheme.textSecondary,
                textAlign = TextAlign.Center,
            )
            val matched = (status as? RecognitionStatus.Success)?.result
            if (matched != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = {
                        onPlayTrack(
                            TrackItem(
                                videoId = matched.trackId,
                                title = matched.title,
                                artist = matched.artist,
                                thumbnail = matched.coverArtUrl,
                                duration = "--:--",
                            )
                        )
                    },
                    shape = CircleShape,
                    color = MikasaColors.RedPrimary,
                ) {
                    Text(
                        text = "Play ${matched.title}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = folioTypewriterFontFamily()),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}
