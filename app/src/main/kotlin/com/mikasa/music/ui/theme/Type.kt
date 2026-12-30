package com.mikasa.music.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable

val AppTypography: Typography
    @Composable get() = createIrideTypography(
        displayFontFamily = SatoshiFontFamily,
        bodyFontFamily = IBMPlexMonoFontFamily,
    )
