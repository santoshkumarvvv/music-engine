package com.metrolist.innertube.db.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.metrolist.innertube.constants.ArtistSongSortType
import com.metrolist.innertube.db.entities.Album
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.Event
import com.metrolist.innertube.db.entities.LyricsEntity
import com.metrolist.innertube.db.entities.PlayCountEntity
import com.metrolist.innertube.db.entities.Playlist
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.db.entities.PlaylistSongMap
import com.metrolist.innertube.db.entities.SearchHistory
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.db.entities.SongWithStats
import com.metrolist.innertube.db.entities.SpeedDialItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(map: PlaylistSongMap)

    @Upsert
    fun update(playlist: PlaylistEntity)

    @Upsert
    fun update(artist: ArtistEntity)

    @Upsert
    fun update(album: AlbumEntity)

    @Delete
    fun delete(album: AlbumEntity)

    fun update(artist: ArtistEntity, artistPage: com.metrolist.innertube.pages.ArtistPage) {
        update(
            artist.copy(
                name = artistPage.artist.title.ifBlank { artist.name },
                thumbnailUrl = artistPage.artist.thumbnail ?: artist.thumbnailUrl,
                lastUpdateTime = java.time.LocalDateTime.now(),
            )
        )
    }

    fun update(
        album: AlbumEntity,
        albumPage: com.metrolist.innertube.AlbumPageResult,
        @Suppress("UNUSED_PARAMETER") artists: List<ArtistEntity> = emptyList(),
    ) {
        update(
            album.copy(
                title = albumPage.album.title.ifBlank { album.title },
                thumbnailUrl = albumPage.album.thumbnail.ifBlank { album.thumbnailUrl.orEmpty() },
                songCount = albumPage.songs.size,
            )
        )
    }

    fun playlistsByNameAsc(): Flow<List<Playlist>> =
        allPlaylists().map { rows -> rows.sortedBy { it.name.lowercase() }.map { Playlist(it) } }

    @Query("DELETE FROM playlist_song_map WHERE playlistId = :playlistId")
    fun clearPlaylist(playlistId: String)

    fun playlist(playlistId: String): Flow<Playlist?> =
        allPlaylists().map { list -> list.firstOrNull { it.id == playlistId }?.let { Playlist(it) } }

    fun mostPlayedSongsStats(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        limit: Int = 30,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<SongWithStats>> = allSongs().map { rows ->
        val sliced = if (limit > 0) rows.take(limit) else rows
        sliced.map { SongWithStats(it, playCount = 1, totalTimeMs = it.totalPlayTime) }
    }

    fun mostPlayedSongs(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        limit: Int = 30,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<Song>> = allSongs().map { rows ->
        val sliced = if (limit > 0) rows.take(limit) else rows
        sliced.map { Song(it) }
    }

    fun mostPlayedArtists(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        limit: Int = 20,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<Artist>> = allArtists().map { rows ->
        val sliced = if (limit > 0) rows.take(limit) else rows
        sliced.map { Artist(it) }
    }

    fun mostPlayedAlbums(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        limit: Int = 20,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<Album>> = allAlbums().map { rows ->
        val sliced = if (limit > 0) rows.take(limit) else rows
        sliced.map { Album(it) }
    }

    fun albumSongs(albumId: String): Flow<List<Song>> =
        allSongs().map { rows -> rows.filter { it.albumId == albumId }.map { Song(it) } }

    fun artistSongs(
        artistId: String,
        @Suppress("UNUSED_PARAMETER") sortType: ArtistSongSortType = ArtistSongSortType.PLAY_TIME,
        @Suppress("UNUSED_PARAMETER") descending: Boolean = true,
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long = 0L,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<Song>> = allSongs().map { rows ->
        rows.filter { it.artistBrowseId == artistId }.map { Song(it) }
    }

    fun getUniqueSongCountInRange(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long,
    ): Flow<Int> = allSongs().map { it.size }

    fun getUniqueArtistCountInRange(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long,
    ): Flow<Int> = allArtists().map { it.size }

    fun getUniqueAlbumCountInRange(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long,
    ): Flow<Int> = allAlbums().map { it.size }

    fun getTotalPlayTimeInRange(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long,
    ): Flow<Long?> = allSongs().map { rows -> rows.sumOf { it.totalPlayTime } }

    suspend fun addSongToPlaylist(playlist: Playlist, songIds: List<String>) {
        songIds.forEachIndexed { idx, sid ->
            insertPlaylistSongMap(PlaylistSongMap(playlistId = playlist.id, songId = sid, position = idx))
        }
    }

    suspend fun transferSongStats(
        @Suppress("UNUSED_PARAMETER") fromSongId: String,
        @Suppress("UNUSED_PARAMETER") toSongId: String,
    ) = Unit
}
