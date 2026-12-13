package com.metrolist.innertube.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.daos.DatabaseDao
import com.metrolist.innertube.db.daos.SpeedDialDao
import com.metrolist.innertube.db.entities.AlbumArtistMap
import com.metrolist.innertube.db.entities.AlbumEntity
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.ArtistEntity
import com.metrolist.innertube.db.entities.CategoryStats
import com.metrolist.innertube.db.entities.Event
import com.metrolist.innertube.db.entities.FormatEntity
import com.metrolist.innertube.db.entities.LyricsEntity
import com.metrolist.innertube.db.entities.PlayCountEntity
import com.metrolist.innertube.db.entities.PlaylistCategoryEntity
import com.metrolist.innertube.db.entities.PlaylistCategorySongMap
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.db.entities.PlaylistSongMap
import com.metrolist.innertube.db.entities.PodcastEntity
import com.metrolist.innertube.db.entities.RecognitionHistory
import com.metrolist.innertube.db.entities.RelatedSongMap
import com.metrolist.innertube.db.entities.SearchHistory
import com.metrolist.innertube.db.entities.SetVideoIdEntity
import com.metrolist.innertube.db.entities.Song
import com.metrolist.innertube.db.entities.SongAlbumMap
import com.metrolist.innertube.db.entities.SongArtistMap
import com.metrolist.innertube.db.entities.SongEntity
import com.metrolist.innertube.db.entities.SortedSongAlbumMap
import com.metrolist.innertube.db.entities.SortedSongArtistMap
import com.metrolist.innertube.db.entities.SpeedDialItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Real AndroidX Room SQLite Database ported from Fhox-dev/StarSound (db/MusicDatabase.kt)
 * containing all 22 StarSound @Entity tables, Converters, SpeedDialDao, and SQLite migrations.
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
    version = 4,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class InternalDatabase : RoomDatabase() {
    abstract fun dao(): DatabaseDao
    abstract fun speedDialDao(): SpeedDialDao

    companion object {
        const val DB_NAME = "mikasa_starsound.db"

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

class MusicDatabase(
    private val delegate: InternalDatabase,
) : DatabaseDao by delegate.dao() {

    val speedDial: SpeedDialDao get() = delegate.speedDialDao()

    fun query(block: MusicDatabase.() -> Unit) {
        delegate.runInTransaction { block() }
    }

    fun artistsBookmarkedByNameAsc(): Flow<List<Artist>> =
        allArtists().map { list -> list.map { Artist(it) } }

    fun likedSongsByPlayTimeAsc(): Flow<List<Song>> =
        likedSongs().map { list -> list.map { Song(it) } }

    fun mostPlayedArtists(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        limit: Int = 12,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<Artist>> = allArtists().map { list -> list.take(limit).map { Artist(it) } }

    fun mostPlayedSongs(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        limit: Int = 40,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<Song>> = allSongs().map { list -> list.take(limit).map { Song(it) } }

    fun mostPlayedCategories(
        @Suppress("UNUSED_PARAMETER") fromTimeStamp: Long,
        @Suppress("UNUSED_PARAMETER") limit: Int = 8,
        @Suppress("UNUSED_PARAMETER") toTimeStamp: Long = Long.MAX_VALUE,
    ): Flow<List<CategoryStats>> = flowOf(emptyList())

    fun close() = delegate.close()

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
                        lastUpdateTime = now,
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

        fun getInstance(context: Context): MusicDatabase =
            instance ?: synchronized(this) {
                instance ?: MusicDatabase(InternalDatabase.newInstance(context)).also { instance = it }
            }
    }
}
