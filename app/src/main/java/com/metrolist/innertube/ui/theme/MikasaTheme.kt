package com.metrolist.innertube.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Mikasa Pure Black + Crimson Red design tokens (harmonized with StarSound's Folio visual
 * protocol: pure black canvas, hairline card borders, crimson red active accents, bold display
 * headings paired with monospace editorial body text).
 */
object MikasaColors {
    val PureBlack = Color(0xFF000000)
    val Obsidian = Color(0xFF080809)
    val SurfaceCard = Color(0xFF111114)
    val SurfaceElevated = Color(0xFF19191E)
    val SurfaceGlass = Color(0xEE111013)
    val SurfaceActiveGold = Color(0xFF2B0A0E)
    val NavBarSurface = Color(0xF50E0D10)

    // Crimson Red primary accent palette (legacy Gold aliases preserved for cross-screen compat)
    val RedPrimary = Color(0xFFE50914)
    val RedBright = Color(0xFFFF2A35)
    val RedSoft = Color(0xFFFF7A82)
    val RedDim = Color(0xFF9A070F)
    val RedSubtleBorder = Color(0x52E50914)

    val GoldPrimary = RedPrimary
    val GoldBright = RedBright
    val GoldChampagne = RedSoft
    val GoldDim = RedDim
    val GoldSubtleBorder = RedSubtleBorder

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA6A6B2)
    val TextMuted = Color(0xFF6E6E7B)
    val BorderSubtle = Color(0x28FFFFFF)
    val BorderItemSoft = Color(0x1CFFFFFF)
    val ErrorRed = Color(0xFFFF5252)
    val SkeletonBase = Color(0xFF16161B)
    val SkeletonHighlight = Color(0xFF26171A)
}

/**
 * StarSound Folio continuous rounded corner factory adapted for Mikasa.
 * Keeps the original FolioShape name and call signature used throughout StarSound.
 */
fun FolioShape(size: Dp): Shape = RoundedCornerShape(size)

fun FolioShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): Shape = RoundedCornerShape(
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
)

/**
 * StarSound semantic MaterialTheme.colorScheme tokens mapped onto Mikasa Pure Black + Crimson Red.
 */
val ColorScheme.textPrimary: Color
    get() = MikasaColors.TextPrimary

val ColorScheme.textSecondary: Color
    get() = MikasaColors.TextSecondary

val ColorScheme.textTertiary: Color
    get() = MikasaColors.TextMuted

val ColorScheme.strokeCard: Color
    get() = MikasaColors.BorderSubtle

val ColorScheme.strokeItemSoft: Color
    get() = MikasaColors.BorderItemSoft

val ColorScheme.fillSelected: Color
    get() = MikasaColors.SurfaceActiveGold

/**
 * StarSound editorial typewriter font role used for song rows, artist subtitles, mood chips,
 * timestamps, album captions, and MP3 click-wheel labels.
 */
fun folioTypewriterFontFamily(): FontFamily = FontFamily.Monospace

/**
 * Exact StarSound IrideFolio layout protocol metrics.
 */
object IrideFolio {
    val HorizontalPadding: Dp = 20.dp
    val ShelfItemSpacing: Dp = 12.dp
    val ShelfMosaicGap: Dp = 4.dp
    val ShelfPagerFooterHeight: Dp = 22.dp
    val TitleFontSize = 34.sp
    val SectionTitleFontSize = 22.sp
    val ShelfItemFontSize = 15.sp
    val MiniPlayerDividerStroke: Dp = 0.5.dp
    val DockCornerRadius: Dp = 24.dp
}

/**
 * StarSound IrideMotion timing & spring specs.
 */
object IrideMotion {
    const val Short: Int = 260
    val EaseOutQuart = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)
    val PlacementSpec = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}

private val MikasaDarkColorScheme = darkColorScheme(
    primary = MikasaColors.RedPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2B0A0E),
    onPrimaryContainer = MikasaColors.RedSoft,
    secondary = MikasaColors.RedBright,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF231014),
    onSecondaryContainer = MikasaColors.RedSoft,
    tertiary = MikasaColors.RedSoft,
    onTertiary = MikasaColors.Obsidian,
    background = MikasaColors.PureBlack,
    onBackground = MikasaColors.TextPrimary,
    surface = MikasaColors.Obsidian,
    onSurface = MikasaColors.TextPrimary,
    surfaceVariant = MikasaColors.SurfaceCard,
    onSurfaceVariant = MikasaColors.TextSecondary,
    surfaceContainerLowest = MikasaColors.PureBlack,
    surfaceContainerLow = Color(0xFF0E0D11),
    surfaceContainer = MikasaColors.SurfaceCard,
    surfaceContainerHigh = MikasaColors.SurfaceElevated,
    surfaceContainerHighest = Color(0xFF242129),
    outline = Color(0xFF3E3539),
    outlineVariant = Color(0xFF251F23),
    error = MikasaColors.ErrorRed,
    onError = Color.White,
)

private val MikasaTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

private val MikasaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun MikasaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MikasaDarkColorScheme,
        typography = MikasaTypography,
        shapes = MikasaShapes,
        content = content,
    )
}
