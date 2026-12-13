package com.metrolist.innertube.ui.component

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metrolist.innertube.lyrics.LyricsEntry
import com.metrolist.innertube.models.MediaMetadata
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.theme.textSecondary

enum class LyricsBackgroundStyle {
    SOLID, BLUR, GRADIENT
}

sealed class LyricsListItem {
    data class Line(val index: Int, val entry: LyricsEntry) : LyricsListItem()
    data class Indicator(
        val afterLineIndex: Int,
        val gapMs: Long,
        val gapStartMs: Long,
        val gapEndMs: Long,
        val nextAgent: String?,
    ) : LyricsListItem()
}

class LyricsScrollPause(private val clock: () -> Long = SystemClock::elapsedRealtime) {
    private var touching = false
    private var releasedAt = 0L

    fun touchStarted() {
        touching = true
    }

    fun touchReleased() {
        touching = false
        manualScroll()
    }

    fun manualScroll() {
        releasedAt = clock()
    }

    fun canResume(): Boolean = !touching && clock() - releasedAt >= 1_500L
}

fun Modifier.trackLyricsTouch(@Suppress("UNUSED_PARAMETER") pause: LyricsScrollPause): Modifier = this

@Composable
fun IntervalIndicator(
    @Suppress("UNUSED_PARAMETER") gapStartMs: Long,
    @Suppress("UNUSED_PARAMETER") gapEndMs: Long,
    @Suppress("UNUSED_PARAMETER") currentPositionMs: Long,
    visible: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    Box(
        modifier = modifier.height(48.dp).fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text("• • •", color = color.copy(alpha = 0.6f), fontSize = 18.sp)
    }
}

@Composable
fun IrideFolioActionReveal(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(visible = visible, modifier = modifier) {
        content()
    }
}

@Composable
fun IrideFolioFrostedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") grouped: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = FolioShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xCC18181D),
            contentColor = Color.White,
        ),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
        contentPadding = contentPadding,
        modifier = modifier,
        content = content,
    )
}

@Composable
fun IrideFolioDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(
            shape = FolioShape(20.dp),
            color = MikasaColors.Obsidian,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

@Composable
fun IrideFolioChoiceButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = FolioShape(10.dp),
        color = if (selected) MikasaColors.SurfaceActiveGold else MikasaColors.SurfaceCard,
        border = BorderStroke(1.dp, if (selected) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

@Composable
fun LyricsImageCard(
    lyricText: String,
    mediaMetadata: MediaMetadata,
    darkBackground: Boolean = true,
    backgroundColor: Color? = null,
    @Suppress("UNUSED_PARAMETER") backgroundStyle: LyricsBackgroundStyle = LyricsBackgroundStyle.SOLID,
    textColor: Color? = null,
    secondaryTextColor: Color? = null,
    textAlign: TextAlign = TextAlign.Center,
) {
    val bg = backgroundColor ?: if (darkBackground) Color(0xFF121212) else Color(0xFFF5F5F5)
    val ink = textColor ?: if (darkBackground) Color.White else Color.Black
    val sec = secondaryTextColor ?: ink.copy(alpha = 0.7f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FolioShape(20.dp))
            .background(bg)
            .padding(20.dp),
    ) {
        Text(mediaMetadata.title, color = ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(mediaMetadata.artists.joinToString { it.name }, color = sec, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = lyricText,
            color = ink,
            fontSize = 18.sp,
            fontFamily = folioTypewriterFontFamily(),
            textAlign = textAlign,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
