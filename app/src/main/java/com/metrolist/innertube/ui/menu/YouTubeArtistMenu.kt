/** Metrolist Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package com.metrolist.innertube.ui.menu

import android.content.Intent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.metrolist.innertube.innertube.models.ArtistItem
import com.metrolist.innertube.LocalDatabase
import com.metrolist.innertube.R
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.ui.component.IrideFolioContextMenu
import com.metrolist.innertube.ui.component.folioLibraryAction
import com.metrolist.innertube.ui.component.folioMenuAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeArtistMenu(artist: ArtistItem, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val libraryArtist by database.artist(artist.id).collectAsState(initial = null)

    IrideFolioContextMenu(
        items =
            buildList {
                add(
                    folioLibraryAction(
                        saved = libraryArtist?.artist?.bookmarkedAt != null,
                        onClick = {
                            database.query {
                                val saved = libraryArtist
                                if (saved != null) update(saved.artist.toggleLike())
                                else
                                    insert(
                                        ArtistEntity(
                                                id = artist.id,
                                                name = artist.title,
                                                channelId = artist.channelId,
                                                thumbnailUrl = artist.thumbnail,
                                            )
                                            .toggleLike()
                                    )
                            }
                        },
                    )
                )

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
