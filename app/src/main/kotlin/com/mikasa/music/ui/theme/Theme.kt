/** Mikasa Theme */
package com.mikasa.music.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val DefaultThemeColor = IrideDesignTokens.DefaultAccent

const val ForceDarkTheme = true

@Composable
fun IrideTheme(
    darkTheme: Boolean = true,
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val resolvedDarkTheme = ForceDarkTheme || darkTheme
    val useSystemDynamicColor = (themeColor == DefaultThemeColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
    val baseColorScheme = if (useSystemDynamicColor) {
        dynamicDarkColorScheme(context)
    } else {
        rememberDynamicColorScheme(
            seedColor = themeColor,
            isDark = resolvedDarkTheme,
            specVersion = ColorSpec.SpecVersion.SPEC_2025,
            style = PaletteStyle.TonalSpot,
        )
    }

    val colorScheme = remember(baseColorScheme, resolvedDarkTheme, pureBlack) {
        baseColorScheme.withIrideNeutralSurfaces(resolvedDarkTheme).pureBlack(pureBlack)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = IrideShapes.Folio,
        typography = AppTypography,
        content = content,
    )
}

suspend fun Bitmap.extractThemeColor(): Color = withContext(Dispatchers.Default) {
    val colorsToPopulation = Palette.from(this@extractThemeColor)
        .maximumColorCount(8)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    if (colorsToPopulation.isEmpty()) return@withContext DefaultThemeColor
    val rankedColors = Score.score(colorsToPopulation)
    rankedColors.firstOrNull()?.let(::Color) ?: DefaultThemeColor
}

suspend fun Bitmap.extractGradientColors(): List<Color> = withContext(Dispatchers.Default) {
    val extractedColors = Palette.from(this@extractGradientColors)
        .maximumColorCount(64)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    val orderedColors = Score.score(extractedColors, 2, 0xff4285f4.toInt(), true)
        .sortedByDescending { Color(it).luminance() }
    if (orderedColors.size >= 2) {
        listOf(Color(orderedColors[0]), Color(orderedColors[1]))
    } else {
        listOf(Color(0xFF595959), Color(0xFF0D0D0D))
    }
}

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black,
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
