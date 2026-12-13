package com.metrolist.innertube.db.entities

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem

/**
 * Real AndroidX Room @Entity tables ported from Fhox-dev/StarSound (db/entities/)
 * with full SQLite schema, indexes, and bridges to Mikasa's TrackItem / ArtistProfile / AlbumCardData.
 */
sealed class LocalItem {
    abstract val id: String
    abstract val title: String
    abstract val thumbnailUrl: String?
}

const val LYRICS_OFFSET_BIAS_MS: Long = 0L

@Entity(tableName = "song")
data class SongEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String = "",
    val thumbnailUrl: String? = null,
    val duration: String = "--:--",
    val albumId: String? = null,
    val albumName: String? = null,
    val year: Int? = null,
    val liked: Boolean = false,
    val likedDate: Long? = null,
    val totalPlayTime: Long = 0L,
    val inLibrary: Long? = null,
    val isVideo: Boolean = false,
    val isEpisode: Boolean = false,
    val artistBrowseId: String? = null,
) {
    val effectiveLyricsOffset: Long get() = LYRICS_OFFSET_BIAS_MS
}

data class Song(
    @Embedded val song: SongEntity,
    @Ignore val sourceTrack: TrackItem? = null,
    @Ignore val artists: List<ArtistEntity> = emptyList(),
) : LocalItem() {
    constructor(song: SongEntity) : this(song, null, emptyList())

    override val id: String get() = song.id
    override val title: String get() = song.title
    override val thumbnailUrl: String? get() = song.thumbnailUrl
    val romanizeLyrics: Boolean get() = true

    fun toTrackItem(): TrackItem = sourceTrack ?: TrackItem(
        videoId = song.id,
        title = song.title,
        artist = song.artist.ifBlank { "YouTube Music" },
        thumbnail = song.thumbnailUrl,
        duration = song.duration,
        albumName = song.albumName,
        year = song.year?.toString(),
        artistBrowseId = song.artistBrowseId,
    )
}

@Entity(tableName = "album")
data class AlbumEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String? = null,
    val thumbnailUrl: String? = null,
    val year: Int? = null,
    val songCount: Int = 0,
    val duration: Int = 0,
    val bookmarkedAt: Long? = null,
    val isPlaylist: Boolean = false,
)

data class Album(
    @Embedded val album: AlbumEntity,
    @Ignore val sourceCard: AlbumCardData? = null,
    @Ignore val artists: List<ArtistEntity> = emptyList(),
) : LocalItem() {
    constructor(album: AlbumEntity) : this(album, null, emptyList())

    override val id: String get() = album.id
    override val title: String get() = album.title
    override val thumbnailUrl: String? get() = album.thumbnailUrl

    fun toAlbumCardData(): AlbumCardData = sourceCard ?: AlbumCardData(
        id = album.id,
        title = album.title,
        subtitle = album.subtitle,
        artworkUrl = album.thumbnailUrl,
        isPlaylist = album.isPlaylist,
        year = album.year,
    )
}

@Entity(tableName = "artist")
data class ArtistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val thumbnailUrl: String? = null,
    val channelId: String? = null,
    val bookmarkedAt: Long? = null,
    val lastUpdateTime: java.time.LocalDateTime = java.time.LocalDateTime.now(),
) {
    val isPodcastChannel: Boolean get() = false
    val isYouTubeArtist: Boolean get() = id.startsWith("UC")
}

data class Artist(
    @Embedded val artist: ArtistEntity,
    @Ignore val sourceProfile: ArtistProfile? = null,
) : LocalItem() {
    constructor(artist: ArtistEntity) : this(artist, null)

    override val id: String get() = artist.id
    override val title: String get() = artist.name
    override val thumbnailUrl: String? get() = artist.thumbnailUrl

    fun toArtistProfile(): ArtistProfile = sourceProfile ?: ArtistProfile(
        name = artist.name,
        avatarUrl = artist.thumbnailUrl,
        browseId = artist.channelId ?: artist.id.takeIf { it.startsWith("UC") },
    )
}

@Entity(tableName = "playlist")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val browseId: String? = null,
    val thumbnailUrl: String? = null,
    val createdAt: java.time.LocalDateTime = java.time.LocalDateTime.now(),
    val lastUpdateTime: java.time.LocalDateTime = java.time.LocalDateTime.now(),
    val bookmarkedAt: java.time.LocalDateTime? = null,
    val isEditable: Boolean = true,
) {
    companion object {
        const val LIKED_PLAYLIST_ID = "LP_STARRED"
        const val WEEKLY_MOST_PLAYLIST_ID = "LP_WEEKLY_MOST"
        const val MONTHLY_MOST_PLAYLIST_ID = "LP_MONTHLY_MOST"
        fun generatePlaylistId(): String = "LP_${java.util.UUID.randomUUID()}"
    }
}

data class Playlist(
    @Embedded val playlist: PlaylistEntity,
    val songCount: Int = 0,
    @Ignore val songThumbnails: List<String> = emptyList(),
) : LocalItem() {
    constructor(playlist: PlaylistEntity, songCount: Int) : this(playlist, songCount, emptyList())

    override val id: String get() = playlist.id
    override val title: String get() = playlist.name
    override val thumbnailUrl: String? get() = playlist.thumbnailUrl ?: songThumbnails.firstOrNull()
}

@Entity(
    tableName = "song_artist_map",
    primaryKeys = ["songId", "artistId"],
    indices = [Index("songId"), Index("artistId")],
)
data class SongArtistMap(
    val songId: String,
    val artistId: String,
    val position: Int = 0,
)

@Entity(
    tableName = "song_album_map",
    primaryKeys = ["songId", "albumId"],
    indices = [Index("songId"), Index("albumId")],
)
data class SongAlbumMap(
    val songId: String,
    val albumId: String,
    val index: Int? = null,
)

@Entity(
    tableName = "album_artist_map",
    primaryKeys = ["albumId", "artistId"],
    indices = [Index("albumId"), Index("artistId")],
)
data class AlbumArtistMap(
    val albumId: String,
    val artistId: String,
    val order: Int = 0,
)

@Entity(
    tableName = "playlist_song_map",
    indices = [Index("playlistId"), Index("songId")],
)
data class PlaylistSongMap(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playlistId: String,
    val songId: String,
    val position: Int = 0,
    val setVideoId: String? = null,
)

@Entity(
    tableName = "event",
    indices = [Index("songId"), Index("timestamp")],
)
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val playTime: Long = 0L,
)

@Entity(
    tableName = "playCount",
    primaryKeys = ["song", "year", "month"],
)
data class PlayCountEntity(
    val song: String,
    val year: Int,
    val month: Int,
    val count: Int = 1,
)

@Entity(tableName = "search_history")
data class SearchHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(index = true) val query: String,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "format")
data class FormatEntity(
    @PrimaryKey val id: String,
    val itag: Int = 0,
    val mimeType: String = "",
    val codecs: String = "",
    val bitrate: Int = 0,
    val sampleRate: Int? = null,
    val contentLength: Long = 0L,
    val loudnessDb: Double? = null,
)

@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey val id: String,
    val lyrics: String,
    @ColumnInfo(defaultValue = "Unknown") val provider: String = "Unknown",
    @ColumnInfo(defaultValue = "") val translatedLyrics: String = "",
    @ColumnInfo(defaultValue = "") val translationLanguage: String = "",
    @ColumnInfo(defaultValue = "") val translationMode: String = "",
) {
    companion object {
        const val LYRICS_NOT_FOUND = "LYRICS_NOT_FOUND"
    }
}

@Entity(tableName = "podcast")
data class PodcastEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String? = null,
    val thumbnailUrl: String? = null,
    val bookmarkedAt: Long? = null,
)

@Entity(
    tableName = "related_song_map",
    indices = [Index("songId"), Index("relatedSongId")],
)
data class RelatedSongMap(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: String,
    val relatedSongId: String,
)

@Entity(
    tableName = "set_video_id",
    primaryKeys = ["videoId", "playlistId"],
)
data class SetVideoIdEntity(
    val videoId: String,
    val playlistId: String,
    val setVideoId: String? = null,
)

@Entity(tableName = "speed_dial_item")
data class SpeedDialItem(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String? = null,
    val thumbnailUrl: String? = null,
    val type: String = "SONG",
    val createDate: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recognition_history")
data class RecognitionHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val title: String,
    val artist: String,
    val coverArtUrl: String? = null,
    val recognizedAt: Long = System.currentTimeMillis(),
    val liked: Boolean = false,
)
