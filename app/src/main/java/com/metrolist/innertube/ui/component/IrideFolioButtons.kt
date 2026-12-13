package com.metrolist.innertube.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary
import com.metrolist.innertube.ui.utils.pressScale

/**
 * StarSound IrideFolioPrimaryButton & IrideFolioSecondaryButton ported with tactile pressScale
 * and continuous Squircle FolioShape corners.
 */
@Composable
fun IrideFolioPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = FolioShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MikasaColors.RedPrimary,
            contentColor = Color.White,
            disabledContainerColor = MikasaColors.SurfaceCard,
            disabledContentColor = MaterialTheme.colorScheme.textPrimary.copy(alpha = 0.38f),
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 44.dp)
            .pressScale(interactionSource),
        content = content,
    )
}

@Composable
fun IrideFolioSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = FolioShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.strokeCard),
        colors = ButtonDefaults.buttonColors(
            containerColor = MikasaColors.SurfaceCard,
            contentColor = MaterialTheme.colorScheme.textPrimary,
            disabledContainerColor = MikasaColors.SurfaceCard.copy(alpha = 0.5f),
            disabledContentColor = MaterialTheme.colorScheme.textPrimary.copy(alpha = 0.38f),
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 44.dp)
            .pressScale(interactionSource),
        content = content,
    )
}
