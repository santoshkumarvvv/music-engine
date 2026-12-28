package com.mikasa.engine.ui.player

import androidx.compose.runtime.Composable
import com.mikasa.engine.PlayerUiState
import com.mikasa.engine.ui.screens.MikasaPlayerScreen

/**
 * Mikasa canonical IrideMp3Player entry-point (ui/player/IrideMp3Player.kt)
 * wired to Mikasa's Mikasa MP3 bezel + circular click wheel player.
 */
@Composable
fun IrideMp3Player(
    state: PlayerUiState,
    isStarred: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleStar: () -> Unit,
    onOpenArtist: () -> Unit,
) {
    MikasaPlayerScreen(
        state = state,
        isStarred = isStarred,
        onDismiss = onDismiss,
        onTogglePlayPause = onTogglePlayPause,
        onSkipNext = onSkipNext,
        onSkipPrevious = onSkipPrevious,
        onSeekTo = onSeekTo,
        onToggleStar = onToggleStar,
        onOpenArtist = onOpenArtist,
    )
}
