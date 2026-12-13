package com.metrolist.innertube.ui.menu

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.runtime.Composable
import com.metrolist.innertube.ui.component.IrideFolioContextAction
import com.metrolist.innertube.ui.component.IrideFolioContextMenu

@Composable
fun AlbumMenu(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onDismiss: () -> Unit,
) {
    IrideFolioContextMenu(
        actions = listOf(
            IrideFolioContextAction("Play album", Icons.Rounded.PlayArrow) { onPlayAll(); onDismiss() },
            IrideFolioContextAction("Shuffle", Icons.Rounded.Shuffle) { onShuffle(); onDismiss() },
        )
    )
}

@Composable
fun ArtistMenu(
    isStarred: Boolean,
    onPlayRadio: () -> Unit,
    onToggleStar: () -> Unit,
    onDismiss: () -> Unit,
) {
    IrideFolioContextMenu(
        actions = listOf(
            IrideFolioContextAction("Play top tracks", Icons.Rounded.PlayArrow) { onPlayRadio(); onDismiss() },
            IrideFolioContextAction(
                label = if (isStarred) "Unfollow artist" else "Follow artist",
                icon = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                highlighted = isStarred,
                dividerBefore = true,
            ) { onToggleStar(); onDismiss() },
        )
    )
}

@Composable
fun PlaylistMenu(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onDismiss: () -> Unit,
) {
    IrideFolioContextMenu(
        actions = listOf(
            IrideFolioContextAction("Play playlist", Icons.Rounded.PlayArrow) { onPlayAll(); onDismiss() },
            IrideFolioContextAction("Shuffle", Icons.Rounded.Shuffle) { onShuffle(); onDismiss() },
        )
    )
}

@Composable
fun PlayerMenu(
    isStarred: Boolean,
    onToggleStar: () -> Unit,
    onOpenArtist: () -> Unit,
    onDismiss: () -> Unit,
) {
    IrideFolioContextMenu(
        actions = listOf(
            IrideFolioContextAction(
                label = if (isStarred) "Remove star" else "Add star",
                icon = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                highlighted = isStarred,
            ) { onToggleStar(); onDismiss() },
            IrideFolioContextAction("Explore artist", Icons.Rounded.Person, dividerBefore = true) {
                onOpenArtist(); onDismiss()
            },
        )
    )
}
