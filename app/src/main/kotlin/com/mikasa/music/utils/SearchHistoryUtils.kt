package com.mikasa.music.utils

import com.iride.innertube.models.YTItem
import com.mikasa.music.db.MusicDatabase

suspend fun MusicDatabase.recordSearchHistoryOpen(searchQuery: String, item: YTItem) =
    searchHistoryRepository.recordSearchOpen(searchQuery, item)

suspend fun MusicDatabase.recordArtistSearchHistoryOpen(artistId: String, artistName: String, thumbnailUrl: String?) =
    searchHistoryRepository.recordArtistOpen(artistId, artistName, thumbnailUrl)
