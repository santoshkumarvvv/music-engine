package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Real @HiltViewModel StatsViewModel powered by Room SQLite play events & song catalog.
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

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
