package com.mikasa.engine.db.daos

import com.mikasa.engine.constants.ArtistSongSortType as EngineArtistSongSortType
import com.mikasa.engine.db.entities.Album
import com.mikasa.engine.db.entities.AlbumEntity
import com.mikasa.engine.db.entities.Artist
import com.mikasa.engine.db.entities.ArtistEntity
import com.mikasa.engine.db.entities.Event
import com.mikasa.engine.db.entities.LyricsEntity
import com.mikasa.engine.db.entities.PlayCountEntity
import com.mikasa.engine.db.entities.Playlist
import com.mikasa.engine.db.entities.PlaylistEntity
import com.mikasa.engine.db.entities.PlaylistSongMap
import com.mikasa.engine.db.entities.SearchHistory
import com.mikasa.engine.db.entities.Song
import com.mikasa.engine.db.entities.SongEntity
import com.mikasa.engine.db.entities.SongWithStats
import com.mikasa.engine.db.entities.SpeedDialItem
import com.mikasa.engine.formatDurationMs
import com.mikasa.music.constants.ArtistSongSortType as PrimaryArtistSongSortType
import com.mikasa.music.db.MusicDatabase as PrimaryMusicDatabase
import com.mikasa.music.db.entities.AlbumEntity as PrimaryAlbumEntity
import com.mikasa.music.db.entities.ArtistEntity as PrimaryArtistEntity
import com.mikasa.music.db.entities.Event as PrimaryEvent
import com.mikasa.music.db.entities.LyricsEntity as PrimaryLyricsEntity
import com.mikasa.music.db.entities.PlaylistEntity as PrimaryPlaylistEntity
import com.mikasa.music.db.entities.PlaylistSongMap as PrimaryPlaylistSongMap
import com.mikasa.music.db.entities.SearchHistory as PrimarySearchHistory
import com.mikasa.music.db.entities.Song as PrimarySong
import com.mikasa.music.db.entities.SongEntity as PrimarySongEntity
import com.mikasa.music.db.entities.SpeedDialItem as PrimarySpeedDialItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Unifies com.mikasa.engine.db onto the single primary Room database ("mikasa.db" v50)
 * owned by com.mikasa.music.db.MusicDatabase so all 14 engine screens and primary screens
 * share live songs, liked tracks, history, artists, albums, playlists, and stats.
 */
class PrimaryDatabaseDaoAdapter(
    private val primaryDb: PrimaryMusicDatabase,
) : DatabaseDao {

    override fun allSongs(): Flow<List<SongEntity>> =
        primaryDb.songsByPlayTimeAsc().map { rows ->
            rows.asReversed().map { it.toEngineSongEntity() }
        }

    override fun likedSongs(): Flow<List<SongEntity>> =
        primaryDb.likedSongsByPlayTimeAsc().map { rows ->
            rows.asReversed().map { it.toEngineSongEntity() }
        }

    override fun song(videoId: String): Flow<SongEntity?> =
        primaryDb.song(videoId).map { it?.toEngineSongEntity() }

    override suspend fun songSync(videoId: String): SongEntity? =
        song(videoId).first()

    override fun allArtists(): Flow<List<ArtistEntity>> =
        primaryDb.artistsByPlayTimeAsc().map { rows ->
            rows.asReversed().map { it.toEngineArtistEntity() }
        }

    override fun allAlbums(): Flow<List<AlbumEntity>> =
        primaryDb.albumsByPlayTimeAsc().map { rows ->
            rows.asReversed().map { it.toEngineAlbumEntity() }
        }

    override fun allPlaylists(): Flow<List<PlaylistEntity>> =
        primaryDb.playlistsByCreateDateAsc().map { rows ->
            rows.asReversed().map { it.toEnginePlaylistEntity() }
        }

    override fun playlist(playlistId: String): Flow<Playlist?> =
        primaryDb.playlist(playlistId).map { pl ->
            pl?.let { Playlist(it.toEnginePlaylistEntity()) }
        }

    override fun mostPlayedSongsStats(
        fromTimeStamp: Long,
        limit: Int,
        toTimeStamp: Long,
    ): Flow<List<SongWithStats>> =
        primaryDb.mostPlayedSongsStats(
            fromTimeStamp = fromTimeStamp,
            limit = limit,
            toTimeStamp = toTimeStamp,
        ).map { rows ->
            rows.map { row ->
                SongWithStats(
                    song = SongEntity(
                        id = row.id,
                        title = row.title,
                        artist = row.artists.joinToString(" • ") { it.name }
                            .ifBlank { row.artistName.orEmpty().ifBlank { "YouTube Music" } },
                        thumbnailUrl = row.thumbnailUrl,
                        duration = "--:--",
                        totalPlayTime = row.timeListened ?: 0L,
                        isVideo = row.isVideo,
                        artistBrowseId = row.artists.firstOrNull()?.id,
                    ),
                    playCount = row.songCountListened,
                    totalTimeMs = row.timeListened ?: 0L,
                )
            }
        }

    override fun mostPlayedSongs(
        fromTimeStamp: Long,
        limit: Int,
        toTimeStamp: Long,
    ): Flow<List<Song>> =
        primaryDb.mostPlayedSongs(
            fromTimeStamp = fromTimeStamp,
            limit = limit,
            toTimeStamp = toTimeStamp,
        ).map { rows ->
            rows.map { it.toEngineSong() }
        }

    override fun mostPlayedArtists(
        fromTimeStamp: Long,
        limit: Int,
        toTimeStamp: Long,
    ): Flow<List<Artist>> =
        primaryDb.mostPlayedArtists(
            fromTimeStamp = fromTimeStamp,
            limit = limit,
            toTimeStamp = toTimeStamp,
        ).map { rows ->
            rows.map { Artist(it.toEngineArtistEntity()) }
        }

    override fun mostPlayedAlbums(
        fromTimeStamp: Long,
        limit: Int,
        toTimeStamp: Long,
    ): Flow<List<Album>> =
        primaryDb.mostPlayedAlbums(
            fromTimeStamp = fromTimeStamp,
            limit = limit,
            toTimeStamp = toTimeStamp,
        ).map { rows ->
            rows.map { album ->
                Album(
                    album = album.toEngineAlbumEntity(),
                    artists = album.artists.map { it.toEngineArtistEntity() },
                )
            }
        }

    override fun albumSongs(albumId: String): Flow<List<Song>> =
        primaryDb.albumSongs(albumId).map { rows ->
            rows.map { it.toEngineSong() }
        }

    override fun artistSongs(
        artistId: String,
        sortType: EngineArtistSongSortType,
        descending: Boolean,
        fromTimeStamp: Long,
        toTimeStamp: Long,
    ): Flow<List<Song>> {
        val mappedSort = when (sortType) {
            EngineArtistSongSortType.CREATE_DATE -> PrimaryArtistSongSortType.CREATE_DATE
            EngineArtistSongSortType.NAME -> PrimaryArtistSongSortType.NAME
            EngineArtistSongSortType.PLAY_TIME -> PrimaryArtistSongSortType.PLAY_TIME
        }
        return primaryDb.artistSongs(
            artistId = artistId,
            sortType = mappedSort,
            descending = descending,
        ).map { rows ->
            rows.map { it.toEngineSong() }
        }
    }

    override fun getUniqueSongCountInRange(fromTimeStamp: Long, toTimeStamp: Long): Flow<Int> =
        primaryDb.getUniqueSongCountInRange(fromTimeStamp, toTimeStamp)

    override fun getUniqueArtistCountInRange(fromTimeStamp: Long, toTimeStamp: Long): Flow<Int> =
        primaryDb.getUniqueArtistCountInRange(fromTimeStamp, toTimeStamp)

    override fun getUniqueAlbumCountInRange(fromTimeStamp: Long, toTimeStamp: Long): Flow<Int> =
        primaryDb.getUniqueAlbumCountInRange(fromTimeStamp, toTimeStamp)

    override fun getTotalPlayTimeInRange(fromTimeStamp: Long, toTimeStamp: Long): Flow<Long?> =
        primaryDb.getTotalPlayTimeInRange(fromTimeStamp, toTimeStamp)

    override fun searchHistory(): Flow<List<SearchHistory>> =
        primaryDb.searchHistory("").map { rows ->
            rows.take(20).map { h ->
                SearchHistory(
                    id = h.id,
                    query = h.query,
                    timestamp = System.currentTimeMillis(),
                )
            }
        }

    override fun playEventCountSince(sinceEpochMs: Long): Flow<Int> =
        primaryDb.events().map { list ->
            list.count { ev ->
                ev.event.timestamp.toInstant(ZoneOffset.UTC).toEpochMilli() >= sinceEpochMs
            }
        }

    override fun speedDialItems(): Flow<List<SpeedDialItem>> =
        primaryDb.speedDialDao.getAll().map { rows ->
            rows.take(12).map { item ->
                SpeedDialItem(
                    id = item.id,
                    title = item.title,
                    subtitle = item.subtitle,
                    thumbnailUrl = item.thumbnailUrl,
                    type = item.type,
                    createDate = item.createDate,
                )
            }
        }

    override fun lyrics(songId: String): Flow<LyricsEntity?> =
        primaryDb.lyrics(songId).map { entity ->
            entity?.let {
                LyricsEntity(
                    id = it.id,
                    lyrics = it.lyrics,
                    provider = it.provider,
                    translatedLyrics = it.translatedLyrics,
                    translationLanguage = it.translationLanguage,
                    translationMode = it.translationMode,
                )
            }
        }

    override fun upsert(lyrics: LyricsEntity) {
        primaryDb.query {
            upsert(
                PrimaryLyricsEntity(
                    id = lyrics.id,
                    lyrics = lyrics.lyrics,
                    provider = lyrics.provider,
                    translatedLyrics = lyrics.translatedLyrics,
                    translationLanguage = lyrics.translationLanguage,
                    translationMode = lyrics.translationMode,
                ),
            )
        }
    }

    override fun delete(lyrics: LyricsEntity) {
        primaryDb.query {
            delete(
                PrimaryLyricsEntity(
                    id = lyrics.id,
                    lyrics = lyrics.lyrics,
                    provider = lyrics.provider,
                    translatedLyrics = lyrics.translatedLyrics,
                    translationLanguage = lyrics.translationLanguage,
                    translationMode = lyrics.translationMode,
                ),
            )
        }
    }

    override suspend fun upsertSong(song: SongEntity) {
        withContext(Dispatchers.IO) {
            primaryDb.query { upsert(song.toPrimary()) }
        }
    }

    override suspend fun upsertSongs(songs: List<SongEntity>) {
        withContext(Dispatchers.IO) {
            primaryDb.query { songs.forEach { upsert(it.toPrimary()) } }
        }
    }

    override suspend fun upsertArtist(artist: ArtistEntity) {
        withContext(Dispatchers.IO) {
            primaryDb.query { insert(artist.toPrimary()) }
        }
    }

    override suspend fun upsertArtists(artists: List<ArtistEntity>) {
        withContext(Dispatchers.IO) {
            primaryDb.query { artists.forEach { insert(it.toPrimary()) } }
        }
    }

    override suspend fun upsertAlbum(album: AlbumEntity) {
        withContext(Dispatchers.IO) {
            primaryDb.query { insert(album.toPrimary()) }
        }
    }

    override suspend fun upsertAlbums(albums: List<AlbumEntity>) {
        withContext(Dispatchers.IO) {
            primaryDb.query { albums.forEach { insert(it.toPrimary()) } }
        }
    }

    override suspend fun upsertPlaylist(playlist: PlaylistEntity) {
        withContext(Dispatchers.IO) {
            primaryDb.query { insert(playlist.toPrimary()) }
        }
    }

    override suspend fun insertPlaylistSongMap(map: PlaylistSongMap) {
        withContext(Dispatchers.IO) {
            primaryDb.query {
                insert(
                    PrimaryPlaylistSongMap(
                        id = map.id,
                        playlistId = map.playlistId,
                        songId = map.songId,
                        position = map.position,
                        setVideoId = map.setVideoId,
                    ),
                )
            }
        }
    }

    override suspend fun insertEvent(event: Event) {
        withContext(Dispatchers.IO) {
            primaryDb.query {
                insert(
                    PrimaryEvent(
                        songId = event.songId,
                        timestamp = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(event.timestamp),
                            ZoneOffset.UTC,
                        ),
                        playTime = event.playTime,
                    ),
                )
            }
        }
    }

    override suspend fun upsertPlayCount(playCount: PlayCountEntity) = Unit

    override suspend fun insertSearchHistory(item: SearchHistory) {
        withContext(Dispatchers.IO) {
            primaryDb.query { insert(PrimarySearchHistory(query = item.query)) }
        }
    }

    override suspend fun deleteSearchHistory(query: String) {
        withContext(Dispatchers.IO) {
            val matching = primaryDb.searchHistory(query).first()
            primaryDb.query {
                matching.filter { it.query == query }.forEach { delete(it) }
            }
        }
    }

    override suspend fun clearSearchHistory() {
        withContext(Dispatchers.IO) {
            primaryDb.query { clearSearchHistory() }
        }
    }

    override suspend fun upsertSpeedDial(item: SpeedDialItem) {
        primaryDb.speedDialDao.insert(
            PrimarySpeedDialItem(
                id = item.id,
                title = item.title,
                subtitle = item.subtitle,
                thumbnailUrl = item.thumbnailUrl,
                type = item.type,
                createDate = item.createDate,
            ),
        )
    }

    override suspend fun deleteSong(song: SongEntity) {
        withContext(Dispatchers.IO) {
            primaryDb.query { delete(song.toPrimary()) }
        }
    }

    override fun insert(playlist: PlaylistEntity) {
        primaryDb.query { insert(playlist.toPrimary()) }
    }

    override fun insert(map: PlaylistSongMap) {
        primaryDb.query {
            insert(
                PrimaryPlaylistSongMap(
                    id = map.id,
                    playlistId = map.playlistId,
                    songId = map.songId,
                    position = map.position,
                    setVideoId = map.setVideoId,
                ),
            )
        }
    }

    override fun update(playlist: PlaylistEntity) {
        primaryDb.query {
            insert(playlist.toPrimary())
            update(playlist.toPrimary())
        }
    }

    override fun update(artist: ArtistEntity) {
        primaryDb.query {
            insert(artist.toPrimary())
            update(artist.toPrimary())
        }
    }

    override fun update(album: AlbumEntity) {
        primaryDb.query {
            insert(album.toPrimary())
            update(album.toPrimary())
        }
    }

    override fun delete(album: AlbumEntity) {
        primaryDb.query { delete(album.toPrimary()) }
    }

    override fun clearPlaylist(playlistId: String) {
        primaryDb.query { clearPlaylist(playlistId) }
    }

    private fun PrimarySong.toEngineSong(): Song =
        Song(
            song = toEngineSongEntity(),
            artists = artists.map { it.toEngineArtistEntity() },
        )

    private fun PrimaryArtistEntity.toEngineArtistEntity(): ArtistEntity =
        ArtistEntity(
            id = id,
            name = name,
            thumbnailUrl = thumbnailUrl,
            channelId = channelId,
            bookmarkedAt = bookmarkedAt?.toInstant(ZoneOffset.UTC)?.toEpochMilli(),
            lastUpdateTime = lastUpdateTime,
        )

    private fun PrimarySong.toEngineSongEntity(): SongEntity =
        SongEntity(
            id = id,
            title = title,
            artist = artists.joinToString(" • ") { it.name }.ifBlank { "YouTube Music" },
            thumbnailUrl = thumbnailUrl,
            duration = song.duration.takeIf { it > 0 }?.let { formatDurationMs(it * 1000L) } ?: "--:--",
            albumId = song.albumId,
            albumName = song.albumName,
            year = song.year,
            liked = song.liked,
            likedDate = song.likedDate?.toInstant(ZoneOffset.UTC)?.toEpochMilli(),
            totalPlayTime = song.totalPlayTime,
            inLibrary = song.inLibrary?.toInstant(ZoneOffset.UTC)?.toEpochMilli(),
            isVideo = song.isVideo,
            isEpisode = song.isEpisode,
            artistBrowseId = artists.firstOrNull()?.id,
        )

    private fun com.mikasa.music.db.entities.Artist.toEngineArtistEntity(): ArtistEntity =
        ArtistEntity(
            id = id,
            name = artist.name,
            thumbnailUrl = artist.thumbnailUrl,
            channelId = artist.channelId,
            bookmarkedAt = artist.bookmarkedAt?.toInstant(ZoneOffset.UTC)?.toEpochMilli(),
            lastUpdateTime = artist.lastUpdateTime,
        )

    private fun com.mikasa.music.db.entities.Album.toEngineAlbumEntity(): AlbumEntity =
        AlbumEntity(
            id = id,
            title = title,
            subtitle = artists.joinToString(", ") { it.name }.ifBlank { null },
            thumbnailUrl = thumbnailUrl,
            year = album.year,
            songCount = album.songCount,
            duration = album.duration,
            bookmarkedAt = album.bookmarkedAt?.toInstant(ZoneOffset.UTC)?.toEpochMilli(),
            isPlaylist = false,
        )

    private fun com.mikasa.music.db.entities.Playlist.toEnginePlaylistEntity(): PlaylistEntity =
        PlaylistEntity(
            id = id,
            name = playlist.name,
            browseId = playlist.browseId,
            thumbnailUrl = thumbnailUrl,
            createdAt = playlist.createdAt ?: LocalDateTime.now(),
            lastUpdateTime = playlist.lastUpdateTime ?: LocalDateTime.now(),
            bookmarkedAt = playlist.bookmarkedAt,
            isEditable = playlist.isEditable,
        )

    private fun SongEntity.toPrimary(): PrimarySongEntity {
        val parts = duration.trim().split(":").mapNotNull { it.toIntOrNull() }
        val durationSec = when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> -1
        }
        return PrimarySongEntity(
            id = id,
            title = title,
            duration = durationSec,
            thumbnailUrl = thumbnailUrl,
            albumId = albumId,
            albumName = albumName,
            year = year,
            liked = liked,
            likedDate = likedDate?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC) },
            totalPlayTime = totalPlayTime,
            inLibrary = inLibrary?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC) },
            isVideo = isVideo,
            isEpisode = isEpisode,
            starred = liked,
        )
    }

    private fun ArtistEntity.toPrimary(): PrimaryArtistEntity = PrimaryArtistEntity(
        id = id,
        name = name,
        thumbnailUrl = thumbnailUrl,
        channelId = channelId,
        lastUpdateTime = lastUpdateTime,
        bookmarkedAt = bookmarkedAt?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC) },
    )

    private fun AlbumEntity.toPrimary(): PrimaryAlbumEntity = PrimaryAlbumEntity(
        id = id,
        title = title,
        year = year,
        thumbnailUrl = thumbnailUrl,
        songCount = songCount,
        duration = duration,
        bookmarkedAt = bookmarkedAt?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC) },
    )

    private fun PlaylistEntity.toPrimary(): PrimaryPlaylistEntity = PrimaryPlaylistEntity(
        id = id,
        name = name,
        browseId = browseId,
        createdAt = createdAt,
        lastUpdateTime = lastUpdateTime,
        isEditable = isEditable,
        bookmarkedAt = bookmarkedAt,
        thumbnailUrl = thumbnailUrl,
    )
}

class PrimarySpeedDialDaoAdapter(
    private val primaryDb: PrimaryMusicDatabase,
) : SpeedDialDao {

    override fun getAll(): Flow<List<SpeedDialItem>> =
        primaryDb.speedDialDao.getAll().map { rows ->
            rows.map { item ->
                SpeedDialItem(
                    id = item.id,
                    title = item.title,
                    subtitle = item.subtitle,
                    thumbnailUrl = item.thumbnailUrl,
                    type = item.type,
                    createDate = item.createDate,
                )
            }
        }

    override suspend fun getById(id: String): SpeedDialItem? =
        getAll().first().firstOrNull { it.id == id }

    override suspend fun insert(item: SpeedDialItem) {
        primaryDb.speedDialDao.insert(
            PrimarySpeedDialItem(
                id = item.id,
                title = item.title,
                subtitle = item.subtitle,
                thumbnailUrl = item.thumbnailUrl,
                type = item.type,
                createDate = item.createDate,
            ),
        )
    }

    override suspend fun delete(item: SpeedDialItem) {
        primaryDb.speedDialDao.delete(item.id)
    }

    override suspend fun deleteById(id: String) {
        primaryDb.speedDialDao.delete(id)
    }

    override suspend fun clear() {
        val current = primaryDb.speedDialDao.getAll().first()
        current.forEach { primaryDb.speedDialDao.delete(it.id) }
    }
}
