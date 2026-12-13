package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem

data class YouTubeAlbumRadio(
    val albumId: String,
    override val title: String?,
    override val tracks: List<TrackItem> = emptyList(),
    override val startIndex: Int = 0,
) : Queue {
    suspend fun loadFullTracks(): YouTubeAlbumRadio {
        val loaded = runCatching { InnerTubeEngine.albumTracks(albumId) }.getOrDefault(emptyList())
        return if (loaded.isNotEmpty()) copy(tracks = loaded) else this
    }
}
