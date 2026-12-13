package com.metrolist.innertube.db

import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.daos.MusicDao
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.extensions.toSong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * StarSound MusicDatabase facade implementing MusicDao directly over MusicPlayerController.
 */
object MusicDatabase : MusicDao {
    override fun starredSongs(): Flow<List<Song>> =
        MusicPlayerController.starredTracks.map { tracks -> tracks.map { it.toSong() } }

    override fun song(videoId: String): Flow<Song?> =
        MusicPlayerController.starredTracks.map { tracks ->
            tracks.firstOrNull { it.videoId == videoId }?.toSong()
        }

    override fun starredArtistNames(): Flow<Set<String>> = MusicPlayerController.starredArtists

    override fun isTrackStarred(videoId: String): Boolean =
        MusicPlayerController.isTrackStarred(videoId)

    override fun toggleStar(track: TrackItem): Boolean =
        MusicPlayerController.toggleStarTrack(track)
}
