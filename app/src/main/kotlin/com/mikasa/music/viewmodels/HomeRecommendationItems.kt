package com.mikasa.music.viewmodels

import com.iride.innertube.models.BrowseEndpoint
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.YTItem
import com.mikasa.music.db.entities.Song

data class DailyDiscoverItem(
    val seed: Song,
    val recommendation: YTItem,
    val relatedEndpoint: BrowseEndpoint?,
)

data class CommunityPlaylistItem(
    val playlist: PlaylistItem,
    val songs: List<SongItem>,
)
