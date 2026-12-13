package com.metrolist.innertube.db.daos

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.Song
import kotlinx.coroutines.flow.Flow

/**
 * StarSound MusicDao contract implemented over Mikasa's existing SharedPreferences &
 * MusicPlayerController state layer without replacing Mikasa's storage engine.
 */
interface MusicDao {
    fun starredSongs(): Flow<List<Song>>
    fun song(videoId: String): Flow<Song?>
    fun starredArtistNames(): Flow<Set<String>>
    fun isTrackStarred(videoId: String): Boolean
    fun toggleStar(track: TrackItem): Boolean
}
