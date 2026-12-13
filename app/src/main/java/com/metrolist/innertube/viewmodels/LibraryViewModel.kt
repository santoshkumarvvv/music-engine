package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.db.entities.SongEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Real @HiltViewModel LibraryViewModel observing Room MusicDatabase reactive SQL Flows.
 */
@HiltViewModel
class LibraryViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    val likedSongs: StateFlow<List<SongEntity>> = database.likedSongs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allSongs: StateFlow<List<SongEntity>> = database.allSongs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allArtists: StateFlow<List<ArtistEntity>> = database.allArtists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allAlbums: StateFlow<List<AlbumEntity>> = database.allAlbums()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allPlaylists: StateFlow<List<PlaylistEntity>> = database.allPlaylists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
