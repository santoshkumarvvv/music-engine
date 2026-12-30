package com.mikasa.music.utils.spotify

import com.iride.innertube.YouTube
import com.iride.innertube.models.SongItem

internal suspend fun findSpotifySong(
    source: SpotifyExportTrack,
    album: String? = null,
    titleFirst: Boolean = false,
): SongItem? = SpotifySongSearch.find(
    source, album, titleFirst,
    suggestions = { YouTube.searchSuggestions(it).getOrThrow().recommendedItems.filterIsInstance<SongItem>() },
    songs = { YouTube.search(it, YouTube.SearchFilter.FILTER_SONG).getOrThrow().items.filterIsInstance<SongItem>() },
    summary = { query ->
        YouTube.searchSummary(query).getOrThrow().summaries.flatMap { it.items }.filterIsInstance<SongItem>()
    },
)
