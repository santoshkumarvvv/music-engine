package com.mikasa.music.shared.logic

import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.EpisodeItem
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.PodcastItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.YTItem
import com.mikasa.music.db.DatabaseDao
import com.mikasa.music.db.entities.SearchHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SearchHistoryRepository(
    private val dao: DatabaseDao,
) {
    fun observe(query: String = ""): Flow<List<SearchHistory>> = dao.searchHistory(query)

    suspend fun deleteForItem(itemId: String, itemType: String) =
        withContext(Dispatchers.IO + NonCancellable) {
            dao.deleteSearchHistoryForItem(itemId, itemType)
        }

    suspend fun clear() = withContext(Dispatchers.IO + NonCancellable) { dao.clearSearchHistory() }

    suspend fun delete(item: SearchHistory) = withContext(Dispatchers.IO + NonCancellable) { dao.delete(item) }

    suspend fun recordSearchOpen(searchQuery: String, item: YTItem) =
        withContext(Dispatchers.IO + NonCancellable) {
            if (item is ArtistItem) {
                recordArtistOpen(item.id, item.title, item.thumbnail)
                return@withContext
            }
            if (searchQuery.isBlank()) return@withContext

            val type =
                when (item) {
                    is SongItem, is EpisodeItem -> "song"
                    is AlbumItem -> "album"
                    is ArtistItem -> "artist"
                    is PlaylistItem, is PodcastItem -> "playlist"
                }
            dao.insert(
                SearchHistory(
                    query = searchQuery,
                    itemId = item.id,
                    itemType = type,
                    title = item.title,
                    thumbnailUrl = item.thumbnail,
                ),
            )
        }

    suspend fun recordArtistOpen(artistId: String, artistName: String, thumbnailUrl: String?) =
        withContext(Dispatchers.IO + NonCancellable) {
            val canonicalName = artistName.trim()
            if (canonicalName.isBlank()) return@withContext
            dao.deleteSearchHistoryForItem(artistId, "artist")
            dao.insert(
                SearchHistory(
                    query = canonicalName,
                    itemId = artistId,
                    itemType = "artist",
                    title = canonicalName,
                    thumbnailUrl = thumbnailUrl,
                ),
            )
        }
}
