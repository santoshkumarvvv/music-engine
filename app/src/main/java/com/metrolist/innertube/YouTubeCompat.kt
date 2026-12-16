package com.metrolist.innertube

import com.iride.innertube.YouTube as IrideYouTube
import com.iride.innertube.models.SongItem as IrideSongItem

var YouTube.cookie: String?
    get() = IrideYouTube.cookie
    set(value) {
        IrideYouTube.cookie = value
    }

var YouTube.visitorData: String?
    get() = IrideYouTube.visitorData
    set(value) {
        IrideYouTube.visitorData = value
    }

var YouTube.dataSyncId: String?
    get() = IrideYouTube.dataSyncId
    set(value) {
        IrideYouTube.dataSyncId = value
    }

suspend fun YouTube.queue(
    videoIds: List<String>? = null,
    playlistId: String? = null,
): Result<List<IrideSongItem>> = IrideYouTube.queue(videoIds, playlistId)
