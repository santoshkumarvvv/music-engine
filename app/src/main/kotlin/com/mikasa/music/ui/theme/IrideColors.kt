/** Mikasa Semantic Color Tokens */
package com.mikasa.music.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Semantic color hierarchy for Mikasa's monochrome identity.
 *
 * All tokens resolve against [ColorScheme.onSurface], which is pure white in
 * dark theme and near-black in light theme.
 */
val ColorScheme.textPrimary: Color get() = onSurface
val ColorScheme.textSecondary: Color get() = onSurfaceVariant
val ColorScheme.textTertiary: Color get() = onSurface.copy(alpha = IrideDesignTokens.TextTertiaryAlpha)
val ColorScheme.strokeHairline: Color get() = onSurface.copy(alpha = IrideDesignTokens.StrokeHairlineAlpha)
val ColorScheme.strokeItemSoft: Color get() = onSurface.copy(alpha = IrideDesignTokens.StrokeItemSoftAlpha)
val ColorScheme.strokeCard: Color get() = onSurface.copy(alpha = IrideDesignTokens.StrokeCardAlpha)
val ColorScheme.strokeOverArtwork: Color get() = onSurface.copy(alpha = IrideDesignTokens.StrokeOverArtworkAlpha)
val ColorScheme.fillSubtle: Color get() = onSurface.copy(alpha = IrideDesignTokens.FillSubtleAlpha)
val ColorScheme.fillSelected: Color get() = onSurface.copy(alpha = IrideDesignTokens.FillSelectedAlpha)
