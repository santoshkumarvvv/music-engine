/** Mikasa Design System Shapes */
package com.mikasa.music.ui.theme

import androidx.compose.material3.Shapes

object IrideShapes {
    val Controls = FolioShape(IrideDesignTokens.ControlsCornerRadius)
    val CompactButton = FolioShape(IrideDesignTokens.FolioCompactChoiceCornerRadius)
    val Folio = Shapes(
        extraSmall = FolioShape(IrideDesignTokens.FolioExtraSmallCorner),
        small = FolioShape(IrideDesignTokens.FolioSmallCorner),
        medium = FolioShape(IrideDesignTokens.FolioMediumCorner),
        large = FolioShape(IrideDesignTokens.FolioLargeCorner),
        extraLarge = FolioShape(IrideDesignTokens.FolioExtraLargeCorner),
    )
}
