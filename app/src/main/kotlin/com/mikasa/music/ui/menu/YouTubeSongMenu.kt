package com.mikasa.music.ui.menu

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import com.iride.innertube.models.SongItem
import com.mikasa.music.LocalDatabase
import com.mikasa.music.db.entities.ArtistEntity
import com.mikasa.music.db.entities.Song
import com.mikasa.music.models.toMediaMetadata

@SuppressLint("MutableCollectionMutableState")
@Composable
fun YouTubeSongMenu(
    song: SongItem,
    navController: NavController,
    onDismiss: () -> Unit,
    onHistoryRemoved: () -> Unit = {},
    onOpenAlbum: ((String, String?) -> Unit)? = null,
    popupFocusable: Boolean = true,
) {
    val database = LocalDatabase.current
    val librarySong by database.song(song.id).collectAsState(initial = null)
    val metadata = remember(song) { song.toMediaMetadata() }

    val songForMenu = librarySong ?: remember(song, metadata) {
        Song(
            song = metadata.toSongEntity(),
            artists = song.artists.mapNotNull { a ->
                a.id?.let { ArtistEntity(id = it, name = a.name) }
            },
            album = null,
        )
    }

    SongMenu(
        originalSong = songForMenu,
        navController = navController,
        onDismiss = onDismiss,
        sourceMetadata = metadata,
        onHistoryRemoved = onHistoryRemoved,
        onOpenAlbum = onOpenAlbum,
        popupFocusable = popupFocusable,
    )
}
