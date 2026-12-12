package com.metrolist.innertube.db

import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.extensions.toSong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

/**
 * StarSound LocalDatabase bridge backed by Mikasa's MusicPlayerController persistence layer
 * (SharedPreferences-backed starred tracks & starred artists) with zero Room dependency overhead.
 */
object MikasaLocalDatabase {
    val starredTracks: StateFlow<List<TrackItem>>
        get() = MusicPlayerController.starredTracks

    val starredArtists: StateFlow<Set<String>>
        get() = MusicPlayerController.starredArtists

    fun song(videoId: String): Flow<Song?> =
        MusicPlayerController.starredTracks.map { list ->
            list.firstOrNull { it.videoId == videoId }?.toSong()
        }

    fun isStarred(videoId: String): Boolean = MusicPlayerController.isTrackStarred(videoId)

    fun toggleStar(track: TrackItem): Boolean = MusicPlayerController.toggleStarTrack(track)
}

val LocalDatabase = staticCompositionLocalOf { MikasaLocalDatabase }
