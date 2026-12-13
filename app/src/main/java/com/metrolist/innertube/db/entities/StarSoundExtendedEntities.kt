package com.metrolist.innertube.db.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Additional StarSound Room @Entity tables & projection POJOs completing all 34 db/entities types.
 */
@Entity(tableName = "playlist_category")
data class PlaylistCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorArgb: Int = 0xFFE50914.toInt(),
    val position: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_category_song_map",
    primaryKeys = ["categoryId", "songId"],
    indices = [Index("categoryId"), Index("songId")],
)
data class PlaylistCategorySongMap(
    val categoryId: Long,
    val songId: String,
    val position: Int = 0,
)

@Entity(
    tableName = "sorted_song_album_map",
    primaryKeys = ["songId", "albumId"],
    indices = [Index("songId"), Index("albumId")],
)
data class SortedSongAlbumMap(
    val songId: String,
    val albumId: String,
    val index: Int = 0,
)

@Entity(
    tableName = "sorted_song_artist_map",
    primaryKeys = ["songId", "artistId"],
    indices = [Index("songId"), Index("artistId")],
)
data class SortedSongArtistMap(
    val songId: String,
    val artistId: String,
    val position: Int = 0,
)

data class AlbumWithSongs(
    @Embedded val album: AlbumEntity,
    val songs: List<SongEntity> = emptyList(),
)

data class EventWithSong(
    @Embedded val event: Event,
    @Relation(parentColumn = "songId", entityColumn = "id")
    val song: SongEntity?,
)

data class PlaylistSong(
    @Embedded val map: PlaylistSongMap,
    @Relation(parentColumn = "songId", entityColumn = "id")
    val song: SongEntity?,
)

data class PlaylistSongMapPreview(
    val playlistId: String,
    val songId: String,
    val thumbnailUrl: String?,
)

data class PlaylistCategoryWithCount(
    @Embedded val category: PlaylistCategoryEntity,
    val songCount: Int = 0,
)

data class SongWithStats(
    @Embedded val song: SongEntity,
    val playCount: Int = 0,
    val totalTimeMs: Long = 0L,
) {
    val id: String get() = song.id
    val isVideo: Boolean get() = song.isVideo
    val timeListened: Long? get() = totalTimeMs
    val songCountListened: Int get() = playCount
}

data class CategoryStats(
    val categoryName: String,
    val songCount: Int,
    val totalPlayTimeMs: Long,
) {
    val name: String get() = categoryName
}
