package com.mikasa.engine.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mikasa.engine.AlbumCardData
import com.mikasa.engine.ArtistProfile
import com.mikasa.engine.TrackItem
import com.mikasa.engine.db.daos.DatabaseDao
import com.mikasa.engine.db.daos.PrimaryDatabaseDaoAdapter
import com.mikasa.engine.db.daos.PrimarySpeedDialDaoAdapter
import com.mikasa.music.db.MusicDatabase as PrimaryMusicDatabase
import com.mikasa.engine.db.daos.SpeedDialDao
import com.mikasa.engine.db.entities.AlbumArtistMap
import com.mikasa.engine.db.entities.AlbumEntity
import com.mikasa.engine.db.entities.Artist
import com.mikasa.engine.db.entities.ArtistEntity
import com.mikasa.engine.db.entities.CategoryStats
import com.mikasa.engine.db.entities.Event
import com.mikasa.engine.db.entities.FormatEntity
import com.mikasa.engine.db.entities.LyricsEntity
import com.mikasa.engine.db.entities.PlayCountEntity
import com.mikasa.engine.db.entities.PlaylistCategoryEntity
import com.mikasa.engine.db.entities.PlaylistCategorySongMap
import com.mikasa.engine.db.entities.PlaylistEntity
import com.mikasa.engine.db.entities.PlaylistSongMap
import com.mikasa.engine.db.entities.PodcastEntity
import com.mikasa.engine.db.entities.RecognitionHistory
import com.mikasa.engine.db.entities.RelatedSongMap
import com.mikasa.engine.db.entities.SearchHistory
import com.mikasa.engine.db.entities.SetVideoIdEntity
import com.mikasa.engine.db.entities.Song
import com.mikasa.engine.db.entities.SongAlbumMap
import com.mikasa.engine.db.entities.SongArtistMap
import com.mikasa.engine.db.entities.SongEntity
import com.mikasa.engine.db.entities.SortedSongAlbumMap
import com.mikasa.engine.db.entities.SortedSongArtistMap
import com.mikasa.engine.db.entities.SpeedDialItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Real AndroidX Room SQLite Database ported from Mikasa (db/MusicDatabase.kt)
 * containing all 22 Mikasa @Entity tables, Converters, SpeedDialDao, and SQLite migrations.
 */
@Database(
    entities = [
        SongEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        PlaylistEntity::class,
        SongArtistMap::class,
        SongAlbumMap::class,
        AlbumArtistMap::class,
        PlaylistSongMap::class,
        PlaylistCategoryEntity::class,
        PlaylistCategorySongMap::class,
        SortedSongAlbumMap::class,
        SortedSongArtistMap::class,
        Event::class,
        PlayCountEntity::class,
        SearchHistory::class,
        FormatEntity::class,
        LyricsEntity::class,
        PodcastEntity::class,
        RelatedSongMap::class,
        SetVideoIdEntity::class,
        SpeedDialItem::class,
        RecognitionHistory::class,
    ],
    version = 5,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class InternalDatabase : RoomDatabase() {
    abstract fun dao(): DatabaseDao
    abstract fun speedDialDao(): SpeedDialDao

    companion object {
        const val DB_NAME = "mikasa_engine_fallback.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `speed_dial_item` (" +
                        "`id` TEXT NOT NULL, `title` TEXT NOT NULL, `subtitle` TEXT, " +
                        "`thumbnailUrl` TEXT, `type` TEXT NOT NULL, `createDate` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `playlist_category` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, " +
                        "`colorArgb` INTEGER NOT NULL, `position` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `playlist_category_song_map` (" +
                        "`categoryId` INTEGER NOT NULL, `songId` TEXT NOT NULL, `position` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`categoryId`, `songId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sorted_song_album_map` (" +
                        "`songId` TEXT NOT NULL, `albumId` TEXT NOT NULL, `index` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`songId`, `albumId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sorted_song_artist_map` (" +
                        "`songId` TEXT NOT NULL, `artistId` TEXT NOT NULL, `position` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`songId`, `artistId`))"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `lyrics` ADD COLUMN `translatedLyrics` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `lyrics` ADD COLUMN `translationLanguage` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `lyrics` ADD COLUMN `translationMode` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun newInstance(context: Context): InternalDatabase =
            Room.databaseBuilder(context.applicationContext, InternalDatabase::class.java, DB_NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigration(dropAllTables = false)
                .build()
    }
}

class MusicDatabase private constructor(
    private val daoDelegate: DatabaseDao,
    val speedDial: SpeedDialDao,
    private val primaryDatabase: PrimaryMusicDatabase? = null,
    private val fallbackDelegate: InternalDatabase? = null,
) : DatabaseDao by daoDelegate {

    constructor(delegate: InternalDatabase) : this(
        daoDelegate = delegate.dao(),
        speedDial = delegate.speedDialDao(),
        primaryDatabase = null,
        fallbackDelegate = delegate,
    )

    fun query(block: MusicDatabase.() -> Unit) {
        val primary = primaryDatabase
        if (primary != null) {
            primary.transaction { block() }
        } else {
            fallbackDelegate?.runInTransaction { block() } ?: block()
        }
    }

    fun artistsBookmarkedByNameAsc(): Flow<List<Artist>> =
        allArtists().map { list ->
            list.sortedBy { it.name.lowercase() }.map { Artist(it) }
        }

    fun likedSongsByPlayTimeAsc(): Flow<List<Song>> =
        likedSongs().map { list ->
            list.sortedBy { it.totalPlayTime }.map { Song(it) }
        }

    fun mostPlayedCategories(
        fromTimeStamp: Long,
        limit: Int = 8,
        toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<CategoryStats>> =
        primaryDatabase?.mostPlayedCategories(
            fromTimeStamp = fromTimeStamp,
            limit = limit,
            toTimeStamp = toTimeStamp,
        )?.map { list ->
            list.map {
                CategoryStats(
                    categoryName = it.name,
                    songCount = it.songCountListened,
                    totalPlayTimeMs = it.timeListened ?: 0L,
                )
            }
        } ?: flowOf(emptyList())

    data class RotationSongStat(val songId: String, val playTime: Long)

    fun rotationSongStats(fromTimeStamp: Long): Flow<List<RotationSongStat>> =
        primaryDatabase?.rotationSongStats(fromTimeStamp)?.map { list ->
            list.map { RotationSongStat(it.songId, it.playTime) }
        } ?: allSongs().map { list -> list.map { RotationSongStat(it.id, it.totalPlayTime) } }

    fun recentlyPlayedSongIds(fromTimeStamp: Long): Flow<List<String>> =
        primaryDatabase?.recentlyPlayedSongIds(fromTimeStamp) ?: flowOf(emptyList())

    fun close() {
        fallbackDelegate?.close()
    }

    suspend fun syncFeedSnapshot(
        tracks: List<TrackItem>,
        artists: List<ArtistProfile>,
        albums: List<AlbumCardData>,
        starredIds: Set<String>,
    ) {
        val now = System.currentTimeMillis()
        if (tracks.isNotEmpty()) {
            upsertSongs(
                tracks.map { t ->
                    SongEntity(
                        id = t.videoId,
                        title = t.title,
                        artist = t.artist,
                        thumbnailUrl = t.thumbnail,
                        duration = t.duration,
                        albumName = t.albumName,
                        year = t.year?.toIntOrNull(),
                        liked = t.videoId in starredIds,
                        likedDate = if (t.videoId in starredIds) now else null,
                        inLibrary = now,
                        artistBrowseId = t.artistBrowseId,
                    )
                }
            )
        }
        if (artists.isNotEmpty()) {
            upsertArtists(
                artists.map { a ->
                    ArtistEntity(
                        id = a.browseId ?: "artist_${a.name.lowercase()}",
                        name = a.name,
                        thumbnailUrl = a.avatarUrl,
                        channelId = a.browseId,
                        lastUpdateTime = java.time.LocalDateTime.now(),
                    )
                }
            )
        }
        if (albums.isNotEmpty()) {
            upsertAlbums(
                albums.map { al ->
                    AlbumEntity(
                        id = al.id,
                        title = al.title,
                        subtitle = al.subtitle,
                        thumbnailUrl = al.artworkUrl,
                        year = al.year,
                        isPlaylist = al.isPlaylist,
                    )
                }
            )
        }
    }

    suspend fun recordPlayEvent(track: TrackItem) {
        insertEvent(Event(songId = track.videoId, timestamp = System.currentTimeMillis(), playTime = 1L))
    }

    companion object {
        @Volatile
        private var instance: MusicDatabase? = null

        fun fromPrimary(primaryDb: PrimaryMusicDatabase): MusicDatabase {
            val unified = MusicDatabase(
                daoDelegate = PrimaryDatabaseDaoAdapter(primaryDb),
                speedDial = PrimarySpeedDialDaoAdapter(primaryDb),
                primaryDatabase = primaryDb,
                fallbackDelegate = null,
            )
            instance = unified
            return unified
        }

        fun getInstance(context: Context): MusicDatabase =
            instance ?: synchronized(this) {
                instance ?: MusicDatabase(InternalDatabase.newInstance(context)).also { instance = it }
            }
    }
}
