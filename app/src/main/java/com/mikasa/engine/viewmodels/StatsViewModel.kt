package com.mikasa.engine.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikasa.engine.MusicPlayerController
import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.MusicDatabase
import com.mikasa.engine.db.entities.Album
import com.mikasa.engine.db.entities.Artist
import com.mikasa.engine.db.entities.Song
import com.mikasa.engine.db.entities.SongWithStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth
import javax.inject.Inject

/**
 * Real @HiltViewModel StatsViewModel powered by unified Room SQLite play events & song catalog.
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

    val mostPlayedSongs: StateFlow<List<Song>> = database.mostPlayedSongs(0L, limit = 20)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mostPlayedSongsStats: StateFlow<List<SongWithStats>> = database.mostPlayedSongsStats(0L, limit = 20)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mostPlayedArtists: StateFlow<List<Artist>> = database.mostPlayedArtists(0L, limit = 20)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mostPlayedAlbums: StateFlow<List<Album>> = database.mostPlayedAlbums(0L, limit = 20)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun selectMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun syncMostPlaylistsIfNeeded() = Unit

    val totalPlayEvents: StateFlow<Int> = database.playEventCountSince(0L)
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val topTracks: StateFlow<List<TrackItem>> = combine(
        database.mostPlayedSongsStats(0L, limit = 15),
        database.allSongs(),
        MusicPlayerController.cachedHomeTracks,
    ) { stats, allRows, homeFallback ->
        val fromStats = stats.map { it.song }.ifEmpty { allRows }.take(15).map { e ->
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
        fromStats.ifEmpty { homeFallback.take(15) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val starredCount: StateFlow<Int> = combine(
        MusicPlayerController.starredTracks,
        database.likedSongs(),
    ) { prefsStarred, dbLiked ->
        maxOf(prefsStarred.size, dbLiked.size)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)
}
