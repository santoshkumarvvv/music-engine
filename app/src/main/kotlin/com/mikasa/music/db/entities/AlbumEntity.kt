package com.mikasa.music.db.entities

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iride.innertube.YouTube
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDateTime

@Immutable
@Entity(tableName = "album")
data class AlbumEntity(
    @PrimaryKey val id: String,
    val playlistId: String? = null,
    val title: String,
    val year: Int? = null,
    @ColumnInfo(defaultValue = "NULL") val albumType: String? = null,
    @ColumnInfo(defaultValue = "NULL") val releaseDate: String? = null,
    @ColumnInfo(defaultValue = "NULL") val releaseDateSource: String? = null,
    val thumbnailUrl: String? = null,
    val themeColor: Int? = null,
    val songCount: Int,
    val duration: Int,
    @ColumnInfo(defaultValue = "0")
    val explicit: Boolean = false,
    val lastUpdateTime: LocalDateTime = LocalDateTime.now(),
    val bookmarkedAt: LocalDateTime? = null,
    val likedDate: LocalDateTime? = null,
    val inLibrary: LocalDateTime? = null,
    @ColumnInfo(name = "isLocal", defaultValue = false.toString())
    val isLocal: Boolean = false,
    @ColumnInfo(name = "isUploaded", defaultValue = false.toString())
    val isUploaded: Boolean = false,
    @ColumnInfo(name = "noteTitle", defaultValue = "NULL")
    val noteTitle: String? = null,
    @ColumnInfo(name = "noteRating", defaultValue = "NULL")
    val noteRating: Float? = null,
    @ColumnInfo(name = "noteText", defaultValue = "NULL")
    val noteText: String? = null,
) {
    fun localToggleLike() = copy(
        bookmarkedAt = if (bookmarkedAt != null) null else LocalDateTime.now()
    )

    fun toggleUploaded() = copy(
        isUploaded = !isUploaded
    )

    fun toggleLibrary() = copy(
        inLibrary = if (inLibrary != null) null else LocalDateTime.now()
    )

    // Immediate sync via shared supervised scope (same package: SongEntity.kt).
    // runCatching: nothing ever reaches the uncaught handler.
    fun toggleLike(): AlbumEntity = localToggleLike().also {
        playlistId?.let { id ->
            EntitySyncScope.launch {
                runCatching { YouTube.likePlaylist(id, bookmarkedAt == null).getOrThrow() }
                    .onFailure { error -> Timber.e(error, "Failed to sync album like: %s", id) }
            }
        }
    }
}

fun AlbumEntity.isSingleRelease(): Boolean {
    val type = albumType?.trim()?.lowercase().orEmpty()
    return when {
        type == "ep" || type.startsWith("ep ") || "extended play" in type -> false
        songCount == 1 -> true
        else -> "single" in type || "singol" in type
    }
}
