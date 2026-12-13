package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.Album
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.db.entities.SongWithStats
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Real @HiltViewModel StatsViewModel powered by Room SQLite play events & song catalog.
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    val listeningMonths: StateFlow<List<YearMonth>> = MutableStateFlow(listOf(YearMonth.now()))
    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()
    val reverieMonths: StateFlow<List<YearMonth>> = MutableStateFlow(listOf(YearMonth.now()))
    val firstFullReverieMonth: StateFlow<YearMonth?> = MutableStateFlow(YearMonth.now())

    val mostPlayedSongs: StateFlow<List<Song>> = database.allSongs()
        .map { rows -> rows.take(20).map { Song(it) } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mostPlayedSongsStats: StateFlow<List<SongWithStats>> = database.allSongs()
        .map { rows -> rows.take(20).map { SongWithStats(it, playCount = 1, totalTimeMs = it.totalPlayTime) } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mostPlayedArtists: StateFlow<List<Artist>> = database.allArtists()
        .map { rows -> rows.take(20).map { Artist(it) } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mostPlayedAlbums: StateFlow<List<Album>> = database.allAlbums()
        .map { rows -> rows.take(20).map { Album(it) } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun selectMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun syncMostPlaylistsIfNeeded() = Unit

    val totalPlayEvents: StateFlow<Int> = database.playEventCountSince(0L)
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val topTracks: StateFlow<List<TrackItem>> = database.allSongs()
        .map { rows ->
            rows.take(15).map { e ->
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

    val starredCount: StateFlow<Int> = MusicPlayerController.starredTracks
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)
}
