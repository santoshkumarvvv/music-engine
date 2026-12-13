package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.models.MediaMetadata
import com.metrolist.innertube.models.WatchEndpoint

sealed interface Queue {
    val title: String?
    val tracks: List<TrackItem>
    val startIndex: Int
}

data class YouTubeQueue(
    override val tracks: List<TrackItem>,
    override val startIndex: Int = 0,
    val sectionIndex: Int = 0,
    override val title: String? = null,
) : Queue {
    constructor(endpoint: WatchEndpoint, preloadItem: MediaMetadata? = null) : this(
        tracks = listOfNotNull(
            preloadItem?.let {
                TrackItem(
                    videoId = endpoint.videoId,
                    title = it.title,
                    artist = it.artist,
                    thumbnail = it.thumbnailUrl,
                    duration = it.durationText,
                    albumName = it.albumName,
                    artistBrowseId = it.artistBrowseId,
                )
            }
        ),
        startIndex = 0,
        title = preloadItem?.title,
    )
}

data class ListQueue(
    override val title: String?,
    override val tracks: List<TrackItem>,
    override val startIndex: Int = 0,
) : Queue
