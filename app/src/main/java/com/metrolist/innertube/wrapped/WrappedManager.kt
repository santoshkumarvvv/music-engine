package com.metrolist.innertube.wrapped

import android.content.Context
import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.Album
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.SongWithStats
import com.metrolist.innertube.extensions.toArtist
import com.metrolist.innertube.extensions.toSong
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

data class WrappedState(
    val totalMinutes: Long = 0L,
    val uniqueSongCount: Int = 0,
    val topSongs: List<SongWithStats> = emptyList(),
    val totalAlbums: Int = 0,
    val topAlbum: Album? = null,
    val top5Albums: List<Album> = emptyList(),
    val uniqueArtistCount: Int = 0,
    val topArtists: List<Artist> = emptyList(),
    val isDataReady: Boolean = false,
    val trackMap: Map<WrappedScreenType, String?> = emptyMap(),
)

class WrappedAudioService(@Suppress("UNUSED_PARAMETER") private val context: Context) {
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    fun playTrack(@Suppress("UNUSED_PARAMETER") videoId: String?) = Unit
    fun pause() = Unit
    fun resume() = Unit
    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }
    fun release() = Unit
}

@Singleton
class WrappedManager @Inject constructor(
    private val database: MusicDatabase,
) {
    private val _state = MutableStateFlow(WrappedState())
    val state: StateFlow<WrappedState> = _state.asStateFlow()

    suspend fun prepare() {
        val plays = runCatching { database.playEventCountSince(0L).first() }.getOrDefault(0)
        val starred = MusicPlayerController.starredTracks.value
        val dbAlbums = runCatching { database.allAlbums().first() }.getOrDefault(emptyList())
        val songsWithStats = starred.mapIndexed { idx, t ->
            SongWithStats(song = t.toSong().song, playCount = (starred.size - idx).coerceAtLeast(1))
        }
        val artists = starred
            .distinctBy { it.artist.substringBefore("•").trim().lowercase() }
            .map { t ->
                com.metrolist.innertube.ArtistProfile(
                    name = t.artist.substringBefore("•").trim(),
                    avatarUrl = t.thumbnail,
                    browseId = t.artistBrowseId,
                ).toArtist()
            }
        val albums = dbAlbums.map { Album(it) }
        _state.value = WrappedState(
            totalMinutes = (plays * 3L).coerceAtLeast(starred.size * 3L),
            uniqueSongCount = starred.size,
            topSongs = songsWithStats,
            totalAlbums = albums.size,
            topAlbum = albums.firstOrNull(),
            top5Albums = albums.take(5),
            uniqueArtistCount = artists.size,
            topArtists = artists,
            isDataReady = true,
            trackMap = emptyMap(),
        )
    }

    fun observeSummary() = _state
}
