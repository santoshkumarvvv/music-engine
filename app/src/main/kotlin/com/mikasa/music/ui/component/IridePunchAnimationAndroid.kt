package com.mikasa.music.ui.component

import androidx.compose.runtime.Composable
import com.mikasa.music.ui.utils.rememberReducedMotion

/** Android adapter keeps the current app and system reduced-motion settings in control. */
@Composable
internal fun rememberIridePunchAnimation(scaleAmount: Float = 0.28f): IridePunchAnimation =
    rememberIridePunchAnimation(
        reducedMotion = rememberReducedMotion(),
        scaleAmount = scaleAmount,
    )
