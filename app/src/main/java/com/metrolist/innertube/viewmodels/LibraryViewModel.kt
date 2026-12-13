package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.ui.screens.MikasaLibraryFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Full @HiltViewModel LibraryViewModel backed by real Room MusicDatabase SQL Flows
 * and MusicPlayerController.starredTracks.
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

    val dbTracks: StateFlow<List<TrackItem>> = allSongs
        .map { list ->
            list.map { e ->
                TrackItem(
                    videoId = e.id,
                    title = e.title,
                    artist = e.artist.ifBlank { "YouTube Music" },
                    thumbnail = e.thumbnailUrl,
                    duration = e.duration,
                    albumName = e.albumName,
                    year = e.year?.toString(),
                    artistBrowseId = e.artistBrowseId,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val dbArtists: StateFlow<List<ArtistProfile>> = allArtists
        .map { list ->
            list.map { e ->
                ArtistProfile(
                    name = e.name,
                    avatarUrl = e.thumbnailUrl,
                    browseId = e.channelId ?: e.id.takeIf { it.startsWith("UC") },
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val dbAlbums: StateFlow<List<AlbumCardData>> = allAlbums
        .map { list ->
            list.map { e ->
                AlbumCardData(
                    id = e.id,
                    title = e.title,
                    subtitle = e.subtitle,
                    artworkUrl = e.thumbnailUrl,
                    isPlaylist = e.isPlaylist,
                    year = e.year,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val starredTracks: StateFlow<List<TrackItem>> = MusicPlayerController.starredTracks

    private val _selectedFilter = MutableStateFlow(MikasaLibraryFilter.STARRED)
    val selectedFilter: StateFlow<MikasaLibraryFilter> = _selectedFilter.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun selectFilter(filter: MikasaLibraryFilter) {
        _selectedFilter.value = filter
    }

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
    }
}
