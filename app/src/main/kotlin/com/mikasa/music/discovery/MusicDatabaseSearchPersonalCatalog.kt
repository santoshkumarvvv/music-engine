package com.mikasa.music.discovery

import com.iride.innertube.models.YTItem
import com.mikasa.music.db.MusicDatabase
import kotlinx.coroutines.flow.Flow

/** Android Room adapter for the shared personal-search candidate projection. */
internal fun MusicDatabase.searchPersonalCatalog(): Flow<List<YTItem>> = searchPersonalCatalog(
    playlistDraftSongs(limit = 240),
    quickPicks(),
    artistsBookmarkedByCreateDateAsc(),
)