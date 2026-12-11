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

object MikasaColors {
    val PureBlack = Color(0xFF000000)
    val Obsidian = Color(0xFF09090B)
    val SurfaceCard = Color(0xFF131318)
    val SurfaceElevated = Color(0xFF1A1A22)
    val SurfaceGlass = Color(0xF015151C)
    val SurfaceActiveGold = Color(0xFF211C0F)
    val NavBarSurface = Color(0xF5070709)

    val GoldPrimary = Color(0xFFD4AF37)
    val GoldBright = Color(0xFFFFD700)
    val GoldChampagne = Color(0xFFF6DE8A)
    val GoldDim = Color(0xFF8A7020)
    val GoldSubtleBorder = Color(0x45D4AF37)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA2A2AE)
    val TextMuted = Color(0xFF6D6D7A)
    val BorderSubtle = Color(0x24FFFFFF)
    val ErrorRed = Color(0xFFFF6B6B)
}

private val MikasaDarkColorScheme = darkColorScheme(
    primary = MikasaColors.GoldPrimary,
    onPrimary = MikasaColors.Obsidian,
    primaryContainer = Color(0xFF2B220B),
    onPrimaryContainer = MikasaColors.GoldChampagne,
    secondary = MikasaColors.GoldBright,
    onSecondary = MikasaColors.Obsidian,
    secondaryContainer = Color(0xFF231E12),
    onSecondaryContainer = MikasaColors.GoldChampagne,
    tertiary = MikasaColors.GoldChampagne,
    onTertiary = MikasaColors.Obsidian,
    background = MikasaColors.PureBlack,
    onBackground = MikasaColors.TextPrimary,
    surface = MikasaColors.Obsidian,
    onSurface = MikasaColors.TextPrimary,
    surfaceVariant = MikasaColors.SurfaceCard,
    onSurfaceVariant = MikasaColors.TextSecondary,
    surfaceContainerLowest = MikasaColors.PureBlack,
    surfaceContainerLow = Color(0xFF0F0F13),
    surfaceContainer = MikasaColors.SurfaceCard,
    surfaceContainerHigh = MikasaColors.SurfaceElevated,
    surfaceContainerHighest = Color(0xFF24242E),
    outline = Color(0xFF3A3A46),
    outlineVariant = Color(0xFF22222B),
    error = MikasaColors.ErrorRed,
    onError = MikasaColors.Obsidian,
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
