package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.ui.screens.MikasaLibraryFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MikasaLibraryViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    val dbTracks: StateFlow<List<TrackItem>> = database.allSongs()
        .map { songs ->
            songs.map { s ->
                val secs = s.song.duration.coerceAtLeast(0)
                val durText = if (secs > 0) "%d:%02d".format(secs / 60, secs % 60) else ""
                TrackItem(
                    videoId = s.song.id,
                    title = s.song.title,
                    artist = s.artists.joinToString(", ") { it.name }.ifBlank { "YouTube Music" },
                    thumbnail = s.song.thumbnailUrl,
                    duration = durText,
                    albumName = s.song.albumName,
                    year = s.song.year?.toString(),
                    artistBrowseId = s.artists.firstOrNull()?.id,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val dbArtists: StateFlow<List<ArtistProfile>> = database.artistsByNameAsc()
        .map { artists ->
            artists.map { a ->
                ArtistProfile(
                    name = a.artist.name,
                    avatarUrl = a.artist.thumbnailUrl,
                    browseId = a.artist.channelId ?: a.artist.id.takeIf { it.startsWith("UC") },
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val dbAlbums: StateFlow<List<AlbumCardData>> = database.albumsByNameAsc()
        .map { albums ->
            albums.map { a ->
                AlbumCardData(
                    id = a.album.id,
                    title = a.album.title,
                    subtitle = a.artists.joinToString(", ") { it.name }.ifBlank { a.album.year?.toString() },
                    artworkUrl = a.album.thumbnailUrl,
                    isPlaylist = false,
                    year = a.album.year,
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
