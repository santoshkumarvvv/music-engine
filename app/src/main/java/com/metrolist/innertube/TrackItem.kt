package com.metrolist.innertube

data class TrackItem(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String?,
    val duration: String,
)

private val DURATION_REGEX = Regex("""\b(\d{1,2}:\d{2}(?::\d{2})?)\b""")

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

fun Item.toTrackItemOrNull(): TrackItem? {
    val id = videoId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val cleanTitle = title.trim().takeIf { it.isNotEmpty() } ?: return null
    val (cleanArtist, parsedDuration) = parseArtistAndDuration(artist, duration)
    return TrackItem(
        videoId = id,
        title = cleanTitle,
        artist = cleanArtist,
        thumbnail = thumbnail,
        duration = parsedDuration,
    )
}

fun SearchResultItem.toTrackItemOrNull(): TrackItem? {
    val id = videoId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val cleanTitle = title.trim().takeIf { it.isNotEmpty() } ?: return null
    val (cleanArtist, parsedDuration) = parseArtistAndDuration(artist, null)
    return TrackItem(
        videoId = id,
        title = cleanTitle,
        artist = cleanArtist,
        thumbnail = thumbnail,
        duration = parsedDuration,
    )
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
