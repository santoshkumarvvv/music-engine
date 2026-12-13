package com.metrolist.innertube.playback.queues

import com.metrolist.innertube.TrackItem

data class LocalAlbumRadio(
    override val title: String?,
    override val tracks: List<TrackItem>,
    override val startIndex: Int = 0,
) : Queue
