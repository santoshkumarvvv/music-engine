/** Mikasa Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package com.mikasa.music.ui.menu

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import com.mikasa.music.LocalDatabase
import com.mikasa.music.R
import com.mikasa.music.db.entities.Artist
import com.mikasa.music.ui.component.IrideFolioContextMenu
import com.mikasa.music.ui.component.folioLibraryAction
import com.mikasa.music.ui.component.folioMenuAction
import kotlinx.coroutines.CoroutineScope

@Composable
fun ArtistMenu(originalArtist: Artist, coroutineScope: CoroutineScope, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val artistState = database.artist(originalArtist.id).collectAsState(initial = originalArtist)
    val artist = artistState.value ?: originalArtist

    IrideFolioContextMenu(
        items =
            buildList {
                add(
                    folioLibraryAction(
                        saved = artist.artist.bookmarkedAt != null,
                        onClick = { database.transaction { update(artist.artist.toggleLike()) } },
                    )
                )

                if (artist.artist.isYouTubeArtist)
                    add(
                        folioMenuAction(
                            R.string.share,
                            R.drawable.share,
                            onClick = {
                                context.startActivity(
                                    Intent.createChooser(
                                        Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "https://music.youtube.com/channel/${artist.id}",
                                            )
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
