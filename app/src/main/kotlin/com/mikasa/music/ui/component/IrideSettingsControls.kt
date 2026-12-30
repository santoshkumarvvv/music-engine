package com.mikasa.music.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mikasa.music.shared.ui.component.IrideSharedSlider
import com.mikasa.music.shared.ui.component.IrideSharedSwitch
import com.mikasa.music.ui.theme.IrideDesignTokens
import com.mikasa.music.ui.theme.FolioShape
import com.mikasa.music.ui.theme.textPrimary
import com.mikasa.music.ui.utils.LocalReducedMotion

/** Shared theme and motion-preference adapter for the switch control. */
@Composable
fun IrideSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") thumbContent: (@Composable () -> Unit)? = null,
) {
    val textPrimary = MaterialTheme.colorScheme.textPrimary
    IrideSharedSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        activeTrackColor = textPrimary,
        inactiveTrackBorderColor = textPrimary.copy(
            alpha = IrideDesignTokens.SettingsSwitchInactiveTrackBorderAlpha
        ),
        checkedThumbColor = MaterialTheme.colorScheme.background,
        uncheckedThumbColor = textPrimary.copy(
            alpha = IrideDesignTokens.SettingsSwitchUncheckedThumbAlpha
        ),
        modifier = modifier,
    )
}

/** Shared theme, shape and motion-preference adapter for the slider. */
@Composable
fun IrideSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    animateInteraction: Boolean = false,
    controlColor: Color = MaterialTheme.colorScheme.textPrimary,
) {
    IrideSharedSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        animateInteraction = animateInteraction,
        reducedMotion = LocalReducedMotion.current,
        textPrimaryColor = controlColor,
        thumbShape = FolioShape(IrideDesignTokens.SettingsSliderThumbCorner),
        trackShape = FolioShape(IrideDesignTokens.SettingsSliderTrackCorner),
    )
}
