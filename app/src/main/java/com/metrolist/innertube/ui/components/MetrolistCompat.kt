package com.metrolist.innertube.ui.components

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.request.transformations
import coil3.size.Size as Coil3Size
import coil3.transform.Transformation as Coil3Transformation
import com.metrolist.innertube.BlurTransformation
import com.metrolist.innertube.ui.theme.MikasaColors
import kotlin.math.abs

/**
 * Lightweight, crash-proof AndroidX Material 3 + Coil + SharedPreferences compatibility layer
 * replacing Metrolist KMP symbols for Mikasa (Obsidian & Gold theme).
 */
enum class MiniPlayerType {
    MODERN,
    BLURRED_ARTWORK,
    CLASSIC,
}

val MiniPlayerHeight: Dp = 64.dp
val modernMiniPlayerHeight: Dp = 64.dp
val ModernMiniPlayerHorizontalPadding: Dp = 12.dp
val artistArtworkShape: Shape = CircleShape

object MetrolistIcons {
    val Play: ImageVector = Icons.Rounded.PlayArrow
    val Pause: ImageVector = Icons.Rounded.Pause
    val SkipNext: ImageVector = Icons.Rounded.SkipNext
    val SkipPrevious: ImageVector = Icons.Rounded.SkipPrevious
    val Shuffle: ImageVector = Icons.Rounded.Shuffle
    val ChevronRight: ImageVector = Icons.Rounded.ChevronRight
    val Star: ImageVector = Icons.Rounded.Star
    val StarOutline: ImageVector = Icons.Rounded.StarBorder
    val MusicNote: ImageVector = Icons.Rounded.MusicNote
    val MoreVert: ImageVector = Icons.Rounded.MoreVert
    val Refresh: ImageVector = Icons.Rounded.Refresh
    val Settings: ImageVector = Icons.Rounded.Settings
    val Album: ImageVector = Icons.Rounded.Album
    val Person: ImageVector = Icons.Rounded.Person
    val GraphicEq: ImageVector = Icons.Rounded.GraphicEq
}

class MikasaSharedSettings {
    @Volatile
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    var miniPlayerType: MiniPlayerType
        get() {
            val raw = prefs?.getString(KEY_MINI_PLAYER_TYPE, MiniPlayerType.BLURRED_ARTWORK.name)
            return runCatching { MiniPlayerType.valueOf(raw ?: MiniPlayerType.BLURRED_ARTWORK.name) }
                .getOrDefault(MiniPlayerType.BLURRED_ARTWORK)
        }
        set(value) {
            prefs?.edit()?.putString(KEY_MINI_PLAYER_TYPE, value.name)?.apply()
        }

    var swipeMiniPlayer: Boolean
        get() = prefs?.getBoolean(KEY_SWIPE_MINI_PLAYER, true) ?: true
        set(value) {
            prefs?.edit()?.putBoolean(KEY_SWIPE_MINI_PLAYER, value)?.apply()
        }

    var marqueeEnabled: Boolean
        get() = prefs?.getBoolean(KEY_MARQUEE_ENABLED, true) ?: true
        set(value) {
            prefs?.edit()?.putBoolean(KEY_MARQUEE_ENABLED, value)?.apply()
        }

    companion object {
        private const val PREFS_NAME = "mikasa_ui_settings"
        private const val KEY_MINI_PLAYER_TYPE = "mini_player_type"
        private const val KEY_SWIPE_MINI_PLAYER = "swipe_mini_player"
        private const val KEY_MARQUEE_ENABLED = "marquee_enabled"
    }
}

object Settings {
    val shared: MikasaSharedSettings = MikasaSharedSettings()
}

@Stable
class MetrolistHaptics(private val haptic: HapticFeedback) {
    fun click() {
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }

    fun confirm() {
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    }
}

@Composable
fun rememberMetrolistHaptics(): MetrolistHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { MetrolistHaptics(feedback) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberTrackMarquee(enabled: Boolean = Settings.shared.marqueeEnabled): Modifier {
    return remember(enabled) {
        if (enabled) {
            Modifier.basicMarquee(initialDelayMillis = 2_400)
        } else {
            Modifier
        }
    }
}

fun Modifier.artworkBlur(@Suppress("UNUSED_PARAMETER") radius: Dp = 18.dp): Modifier = this

fun Modifier.carouselScroll(scrollState: ScrollState): Modifier = this.horizontalScroll(scrollState)

fun Modifier.tvFocusHighlight(@Suppress("UNUSED_PARAMETER") shape: Shape = RoundedCornerShape(12.dp)): Modifier = this

@Composable
fun rememberArtworkSeedColor(
    artworkUrl: String?,
    fallback: Color = MikasaColors.GoldPrimary,
): Color {
    return remember(artworkUrl, fallback) {
        if (artworkUrl.isNullOrBlank()) {
            fallback
        } else {
            val palette = listOf(
                Color(0xFFE50914),
                Color(0xFFC80711),
                Color(0xFFFF2A35),
                Color(0xFFA8050E),
                Color(0xFFDC143C),
            )
            palette[abs(artworkUrl.hashCode()) % palette.size]
        }
    }
}

fun getGradientColors(seedColor: Color = MikasaColors.GoldPrimary): List<Color> = listOf(
    Color(0xC209090B),
    seedColor.copy(alpha = 0.16f),
    Color(0xC809090B),
)

private class Coil3BlurAdapter(
    private val radius: Int = 18,
    private val downscale: Int = 5,
) : Coil3Transformation() {
    private val delegate = BlurTransformation(radius = radius, downscale = downscale)
    override val cacheKey: String = "Coil3Blur-$radius-$downscale"

    override suspend fun transform(input: android.graphics.Bitmap, size: Coil3Size): android.graphics.Bitmap =
        delegate.transform(input, coil.size.Size.ORIGINAL)
}

@Composable
fun BlurredArtworkBackground(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    seedColor: Color = rememberArtworkSeedColor(artworkUrl),
) {
    val context = LocalContext.current
    val request = remember(artworkUrl) {
        artworkUrl?.takeIf { it.isNotBlank() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .crossfade(true)
                .transformations(Coil3BlurAdapter(radius = 18, downscale = 5))
                .build()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (request != null) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(getGradientColors(seedColor))),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF21080B),
                                MikasaColors.SurfaceCard,
                                MikasaColors.Obsidian,
                            ),
                        ),
                    ),
            )
        }
    }
}

@Composable
fun PlayerSheetSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    color: Color = MikasaColors.Obsidian,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = MikasaColors.TextPrimary,
        border = BorderStroke(0.8.dp, MikasaColors.GoldSubtleBorder),
        content = content,
    )
}

@Composable
fun ExpressiveMiniPlayer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = modernMiniPlayerHeight,
    horizontalPadding: Dp = ModernMiniPlayerHorizontalPadding,
    content: @Composable BoxScope.() -> Unit,
) {
    val pillShape = RoundedCornerShape(height / 2)
    Surface(
        onClick = onClick,
        shape = pillShape,
        color = MikasaColors.SurfaceCard,
        contentColor = MikasaColors.TextPrimary,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MikasaColors.GoldSubtleBorder),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .height(height),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            content = content,
        )
    }
}

@Composable
fun ExpressiveFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = label,
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MikasaColors.SurfaceCard,
            labelColor = MikasaColors.TextPrimary,
            selectedContainerColor = MikasaColors.GoldPrimary,
            selectedLabelColor = Color.White,
            disabledContainerColor = MikasaColors.SurfaceCard.copy(alpha = 0.5f),
            disabledLabelColor = MikasaColors.TextMuted,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MikasaColors.BorderSubtle,
            selectedBorderColor = MikasaColors.GoldBright,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp,
        ),
        modifier = modifier
            .height(36.dp)
            .semantics { this.selected = selected },
    )
}
