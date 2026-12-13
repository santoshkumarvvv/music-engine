package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem
import com.metrolist.innertubex.pages.SearchFilter

object AlbumRadioContinuation {
    suspend fun nextTracks(seedTrack: TrackItem, excludeIds: Set<String>): List<TrackItem> {
        val related = runCatching {
            InnerTubeEngine.search("${seedTrack.artist} similar songs", filter = SearchFilter.SONGS).tracks
        }.getOrDefault(emptyList())
        return related.filterNot { it.videoId in excludeIds }.distinctBy { it.videoId }.take(12)
    }
}
