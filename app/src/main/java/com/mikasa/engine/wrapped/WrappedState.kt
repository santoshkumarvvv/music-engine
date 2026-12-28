package com.mikasa.engine.wrapped

import android.content.Context
import com.mikasa.engine.db.entities.Album
import com.mikasa.engine.db.entities.Artist
import com.mikasa.engine.db.entities.SongWithStats
import com.mikasa.engine.models.AccountInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WrappedState(
    val accountInfo: AccountInfo? = null,
    val totalMinutes: Long = 0,
    val topSongs: List<SongWithStats> = emptyList(),
    val topArtists: List<Artist> = emptyList(),
    val top5Albums: List<Album> = emptyList(),
    val topAlbum: Album? = null,
    val uniqueSongCount: Int = 0,
    val uniqueArtistCount: Int = 0,
    val totalAlbums: Int = 0,
    val isDataReady: Boolean = false,
    val trackMap: Map<WrappedScreenType, String?> = emptyMap(),
    val playlistCreationState: PlaylistCreationState = PlaylistCreationState.Idle,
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
