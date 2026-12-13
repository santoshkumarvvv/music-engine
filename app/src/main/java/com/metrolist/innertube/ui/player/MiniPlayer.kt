package com.metrolist.innertube.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.metrolist.innertube.PlayerUiState
import com.metrolist.innertube.ui.components.MikasaMiniPlayer

/**
 * StarSound canonical MiniPlayer entry-point (ui/player/MiniPlayer.kt).
 */
@Composable
fun MiniPlayer(
    state: PlayerUiState,
    isStarred: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleStar: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    inUnifiedDock: Boolean = true,
) {
    MikasaMiniPlayer(
        state = state,
        isStarred = isStarred,
        onTogglePlayPause = onTogglePlayPause,
        onSkipNext = onSkipNext,
        onSkipPrevious = onSkipPrevious,
        onToggleStar = onToggleStar,
        onExpand = onExpand,
        modifier = modifier,
        inUnifiedDock = inUnifiedDock,
    )
}
