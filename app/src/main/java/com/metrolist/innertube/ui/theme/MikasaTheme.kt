package com.metrolist.innertube.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Mikasa Pure Black + Crimson Red design tokens (harmonized with the 3D Red Glass app icon
 * and StarSound-adapted HomeScreen visual architecture).
 */
object MikasaColors {
    val PureBlack = Color(0xFF000000)
    val Obsidian = Color(0xFF09090C)
    val SurfaceCard = Color(0xFF131318)
    val SurfaceElevated = Color(0xFF1C1C23)
    val SurfaceGlass = Color(0xF2151114)
    val SurfaceActiveGold = Color(0xFF2B0A0E)
    val NavBarSurface = Color(0xF7070608)

    // Crimson Red primary accent palette (keeping legacy token names for full screen compatibility)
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
    val BorderSubtle = Color(0x24FFFFFF)
    val ErrorRed = Color(0xFFFF5252)
    val SkeletonBase = Color(0xFF1A1A22)
    val SkeletonHighlight = Color(0xFF2A1D22)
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
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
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
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
