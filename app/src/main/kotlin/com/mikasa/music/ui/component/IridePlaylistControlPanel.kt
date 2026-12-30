package com.mikasa.music.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mikasa.music.R

/** Playlist and album actions use Folio's shared collection control panel. */
@Composable
fun IridePlaylistControlPanel(
    onShuffleClick: () -> Unit,
    onPlayClick: () -> Unit,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onSearchClick: (() -> Unit)? = null,
) {
    MikasaFolioCollectionControlPanel(
        leadingAction = MikasaFolioCollectionAction(
            icon = R.drawable.shuffle,
            contentDescription = stringResource(R.string.shuffle),
            onClick = onShuffleClick,
            pressEffect = IridePressEffect.Spin,
        ),
        trailingAction = onSearchClick?.let {
            MikasaFolioCollectionAction(
                icon = R.drawable.search,
                contentDescription = stringResource(R.string.search_in_playlist),
                onClick = it,
            )
        },
        onPlayClick = onPlayClick,
        isPlaying = isPlaying,
        modifier = modifier,
    )
}
