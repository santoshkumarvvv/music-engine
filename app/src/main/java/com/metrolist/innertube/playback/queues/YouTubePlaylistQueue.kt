package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem

data class YouTubePlaylistQueue(
    val playlistId: String,
    override val title: String?,
    override val tracks: List<TrackItem> = emptyList(),
    override val startIndex: Int = 0,
) : Queue {
    suspend fun loadFullTracks(): YouTubePlaylistQueue {
        val loaded = runCatching { InnerTubeEngine.playlistTracks(playlistId) }.getOrDefault(emptyList())
        return if (loaded.isNotEmpty()) copy(tracks = loaded) else this
    }
}
