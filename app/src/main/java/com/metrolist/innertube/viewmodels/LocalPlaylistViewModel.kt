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
 * Real @HiltViewModel LocalPlaylistViewModel backed by Room MusicDatabase likedSongs &
 * MusicPlayerController.starredTracks.
 */
@HiltViewModel
class LocalPlaylistViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    val starredTracks: StateFlow<List<TrackItem>> = MusicPlayerController.starredTracks

    val roomLikedTracks: StateFlow<List<TrackItem>> = database.likedSongs()
        .map { rows ->
            rows.map { e ->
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
}
