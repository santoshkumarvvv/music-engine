package com.metrolist.innertube.db.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.Event
import com.metrolist.innertube.db.entities.LyricsEntity
import com.metrolist.innertube.db.entities.PlayCountEntity
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.db.entities.PlaylistSongMap
import com.metrolist.innertube.db.entities.SearchHistory
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.db.entities.SpeedDialItem
import kotlinx.coroutines.flow.Flow

/**
 * Real AndroidX Room @Dao ported from StarSound db/DatabaseDao.kt with reactive SQL Flow queries.
 */
@Dao
interface DatabaseDao {

    @Query("SELECT * FROM song ORDER BY inLibrary DESC, likedDate DESC")
    fun allSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song WHERE liked = 1 ORDER BY likedDate DESC")
    fun likedSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song WHERE id = :videoId LIMIT 1")
    fun song(videoId: String): Flow<SongEntity?>

    @Query("SELECT * FROM song WHERE id = :videoId LIMIT 1")
    suspend fun songSync(videoId: String): SongEntity?

    @Query("SELECT * FROM artist ORDER BY bookmarkedAt DESC, lastUpdateTime DESC")
    fun allArtists(): Flow<List<ArtistEntity>>

    @Query("SELECT * FROM album ORDER BY bookmarkedAt DESC, year DESC")
    fun allAlbums(): Flow<List<AlbumEntity>>

    @Query("SELECT * FROM playlist ORDER BY lastUpdateTime DESC")
    fun allPlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 20")
    fun searchHistory(): Flow<List<SearchHistory>>

    @Query("SELECT COUNT(*) FROM event WHERE timestamp >= :sinceEpochMs")
    fun playEventCountSince(sinceEpochMs: Long): Flow<Int>

    @Query("SELECT * FROM speed_dial_item ORDER BY createDate DESC LIMIT 12")
    fun speedDialItems(): Flow<List<SpeedDialItem>>

    @Query("SELECT * FROM lyrics WHERE id = :songId LIMIT 1")
    fun lyrics(songId: String): Flow<LyricsEntity?>

    @Upsert
    fun upsert(lyrics: LyricsEntity)

    @Delete
    fun delete(lyrics: LyricsEntity)

    @Upsert
    suspend fun upsertSong(song: SongEntity)

    @Upsert
    suspend fun upsertSongs(songs: List<SongEntity>)

    @Upsert
    suspend fun upsertArtist(artist: ArtistEntity)

    @Upsert
    suspend fun upsertArtists(artists: List<ArtistEntity>)

    @Upsert
    suspend fun upsertAlbum(album: AlbumEntity)

    @Upsert
    suspend fun upsertAlbums(albums: List<AlbumEntity>)

    @Upsert
    suspend fun upsertPlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSongMap(map: PlaylistSongMap)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event)

    @Upsert
    suspend fun upsertPlayCount(playCount: PlayCountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(item: SearchHistory)

    @Query("DELETE FROM search_history WHERE `query` = :query")
    suspend fun deleteSearchHistory(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    @Upsert
    suspend fun upsertSpeedDial(item: SpeedDialItem)

    @Delete
    suspend fun deleteSong(song: SongEntity)
}
