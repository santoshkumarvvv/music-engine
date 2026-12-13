package com.metrolist.innertube.ui.theme

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette

/**
 * StarSound PlayerColorExtractor ported with androidx.palette.graphics.Palette
 * and constrained to harmonize with Mikasa's Pure Black + Crimson Red theme.
 */
object PlayerColorExtractor {
    fun extractSeedColor(bitmap: Bitmap?, fallback: Color = MikasaColors.RedPrimary): Color {
        if (bitmap == null) return fallback
        val palette = runCatching { Palette.from(bitmap).generate() }.getOrNull() ?: return fallback
        val rgb = palette.vibrantSwatch?.rgb
            ?: palette.darkVibrantSwatch?.rgb
            ?: palette.dominantSwatch?.rgb
            ?: return fallback
        return Color(rgb)
    }

    fun extractGradientColors(
        palette: Palette,
        fallbackColor: Int = 0xFF111114.toInt(),
    ): List<Color> {
        val primary = palette.darkVibrantSwatch?.rgb ?: palette.dominantSwatch?.rgb ?: fallbackColor
        val secondary = palette.darkMutedSwatch?.rgb ?: fallbackColor
        return listOf(Color(primary), Color(secondary), MikasaColors.PureBlack)
    }
}
