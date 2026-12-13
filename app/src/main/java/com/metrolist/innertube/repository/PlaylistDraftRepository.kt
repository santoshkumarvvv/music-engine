package com.metrolist.innertube.repository

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.db.entities.PlaylistSongMap
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * StarSound PlaylistDraftRepository backed by Room MusicDatabase.
 */
@Singleton
class PlaylistDraftRepository @Inject constructor(
    private val database: MusicDatabase,
) {
    private val _draftTitle = MutableStateFlow("")
    val draftTitle: StateFlow<String> = _draftTitle.asStateFlow()

    private val _draftTracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val draftTracks: StateFlow<List<TrackItem>> = _draftTracks.asStateFlow()

    fun setTitle(title: String) {
        _draftTitle.value = title
    }

    fun addTrack(track: TrackItem) {
        if (_draftTracks.value.none { it.videoId == track.videoId }) {
            _draftTracks.value = _draftTracks.value + track
        }
    }

    fun removeTrack(videoId: String) {
        _draftTracks.value = _draftTracks.value.filterNot { it.videoId == videoId }
    }

    suspend fun commitDraft(): String = withContext(Dispatchers.IO) {
        val playlistId = "LP_${UUID.randomUUID()}"
        val title = _draftTitle.value.trim().ifBlank { "New Playlist" }
        val tracks = _draftTracks.value
        database.upsertPlaylist(
            PlaylistEntity(
                id = playlistId,
                name = title,
                thumbnailUrl = tracks.firstOrNull()?.thumbnail,
            )
        )
        tracks.forEachIndexed { idx, track ->
            database.insertPlaylistSongMap(
                PlaylistSongMap(
                    playlistId = playlistId,
                    songId = track.videoId,
                    position = idx,
                )
            )
        }
        clear()
        playlistId
    }

    fun clear() {
        _draftTitle.value = ""
        _draftTracks.value = emptyList()
    }
}
