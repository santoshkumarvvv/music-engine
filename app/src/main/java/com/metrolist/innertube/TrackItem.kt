package com.metrolist.innertube

import com.metrolist.innertubex.pages.ArtistItem
import com.metrolist.innertubex.pages.EpisodeItem
import com.metrolist.innertubex.pages.SongItem
import kotlinx.serialization.Serializable

@Serializable
data class TrackItem(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String?,
    val duration: String,
    val albumName: String? = null,
    val year: String? = null,
    val artistBrowseId: String? = null,
)

data class ArtistProfile(
    val name: String,
    val avatarUrl: String?,
    val shapeType: Int = SHAPE_CIRCLE,
    val browseId: String? = null,
) {
    companion object {
        const val SHAPE_CIRCLE = 0
        const val SHAPE_ROUNDED_SQUARE = 1
        const val SHAPE_BORDERED_CIRCLE = 2
    }
}

private val DURATION_REGEX = Regex("""\b(\d{1,2}:\d{2}(?::\d{2})?)\b""")
private val YEAR_REGEX = Regex("""\b(19\d{2}|20\d{2})\b""")

fun parseArtistAndDuration(rawArtist: String?, rawDuration: String?): Pair<String, String> {
    val explicitDuration = rawDuration?.trim()?.takeIf { DURATION_REGEX.matches(it) }
    val rawSubtitle = rawArtist?.trim().orEmpty()

    val extractedDuration = explicitDuration
        ?: DURATION_REGEX.findAll(rawSubtitle).lastOrNull()?.value
        ?: "--:--"

    val cleanedParts = rawSubtitle
        .split("•", "·", "|")
        .map { it.trim() }
        .filter { part ->
            part.isNotEmpty() &&
                !part.equals("Song", ignoreCase = true) &&
                !part.equals("Video", ignoreCase = true) &&
                !DURATION_REGEX.matches(part)
        }

    val cleanArtist = cleanedParts.take(2).joinToString(" • ").ifBlank {
        rawSubtitle.ifBlank { "YouTube Music" }
    }
    return cleanArtist to extractedDuration
}

fun extractPrimaryArtistName(rawArtist: String): String {
    val first = rawArtist
        .split("•", "·", ",", "&", "feat.", "ft.", "|")
        .map { it.trim() }
        .firstOrNull {
            it.isNotEmpty() &&
                !it.equals("Song", ignoreCase = true) &&
                !it.equals("Video", ignoreCase = true)
        }
    return first?.takeIf { it.isNotBlank() } ?: "YouTube Music"
}

fun SongItem.toTrackItem(): TrackItem {
    val artistNames = artists.map { it.name.trim() }.filter { it.isNotEmpty() }
    val artistLabel = artistNames.joinToString(" • ").ifBlank { "YouTube Music" }
    val durationLabel = durationSeconds?.takeIf { it > 0 }?.let { formatDurationMs(it * 1000L) } ?: "--:--"
    val primaryArtistId = artists.firstOrNull { !it.id.isNullOrBlank() }?.id
    return TrackItem(
        videoId = id,
        title = title.trim().ifBlank { "Unknown Track" },
        artist = artistLabel,
        thumbnail = upgradeThumbnailUrl(thumbnail),
        duration = durationLabel,
        albumName = album?.name,
        year = null,
        artistBrowseId = primaryArtistId,
    )
}

fun EpisodeItem.toTrackItem(): TrackItem {
    val durationLabel = durationSeconds?.takeIf { it > 0 }?.let { formatDurationMs(it * 1000L) }
        ?: durationText?.takeIf { it.isNotBlank() }
        ?: "--:--"
    return TrackItem(
        videoId = id,
        title = title.trim().ifBlank { "Unknown Episode" },
        artist = author?.name?.takeIf { it.isNotBlank() } ?: subtitle ?: "Podcast",
        thumbnail = upgradeThumbnailUrl(thumbnail),
        duration = durationLabel,
        albumName = null,
        year = null,
        artistBrowseId = author?.id,
    )
}

fun ArtistItem.toArtistProfile(shapeType: Int = ArtistProfile.SHAPE_CIRCLE): ArtistProfile =
    ArtistProfile(
        name = title.trim().ifBlank { "Artist" },
        avatarUrl = upgradeThumbnailUrl(thumbnail),
        shapeType = shapeType,
        browseId = id.takeIf { it.isNotBlank() },
    )

fun upgradeThumbnailUrl(url: String?): String? {
    if (url.isNullOrBlank()) return url
    return url.replace(Regex("""=w\d+-h\d+"""), "=w544-h544")
}

fun formatDurationMs(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = (durationMs / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}
