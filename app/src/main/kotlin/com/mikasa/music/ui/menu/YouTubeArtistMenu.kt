package com.mikasa.music.ui.menu

import android.content.Intent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.iride.innertube.models.ArtistItem
import com.mikasa.music.R
import com.mikasa.music.ui.component.MikasaFolioContextMenu
import com.mikasa.music.ui.component.folioMenuAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeArtistMenu(artist: ArtistItem, onDismiss: () -> Unit) {
    val context = LocalContext.current

    MikasaFolioContextMenu(
        items =
            buildList {
                add(
                    folioMenuAction(
                        R.string.share,
                        R.drawable.share,
                        onClick = {
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, artist.shareLink)
                                    },
                                    null,
                                )
                            )
                        },
                    )
                )
            },
        visible = true,
        onDismiss = onDismiss,
        retainOpenActions = emptySet(),
    )
}
