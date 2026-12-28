package com.mikasa.engine.ui.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.mikasa.engine.TrackItem
import com.mikasa.engine.ui.components.MikasaSongActionSheet

/**
 * Mikasa MenuState & LocalMenuState bridge wired cleanly to Mikasa's context action sheet.
 */
@Stable
class MenuState {
    var isVisible by mutableStateOf(false)
        private set
    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
        private set

    fun show(anchored: Boolean = true, menuContent: @Composable () -> Unit) {
        content = menuContent
        isVisible = true
    }

    fun dismiss() {
        isVisible = false
        content = null
    }
}

val LocalMenuState = staticCompositionLocalOf { MenuState() }

@Composable
fun SongMenu(
    track: TrackItem,
    isStarred: Boolean,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleStar: () -> Unit,
    onOpenArtist: () -> Unit,
) {
    MikasaSongActionSheet(
        track = track,
        isStarred = isStarred,
        onDismiss = onDismiss,
        onPlayNow = onPlayNow,
        onPlayNext = onPlayNext,
        onToggleStar = onToggleStar,
        onOpenArtist = onOpenArtist,
    )
}
