package com.metrolist.innertube.models

import androidx.compose.ui.graphics.Color
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.ui.theme.MikasaColors
import java.time.YearMonth
import java.time.ZoneId

fun YearMonth.listeningBounds(zone: ZoneId = ZoneId.systemDefault()): LongRange {
    val start = atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val end = plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
    return start..end
}

/**
 * Remaining StarSound models completing all 15 models/ types:
 * HomeSnapshot, ItemsPage, MonthlyReverie, PersistPlayerState, PersistQueue,
 * ReverieMotion, ReveriePalette, ReveriePresentation, ReverieRecap, DischiPerTeItem.
 */
data class HomeSnapshot(
    val capturedAtMs: Long = System.currentTimeMillis(),
    val trackCount: Int = 0,
    val artistCount: Int = 0,
    val albumCount: Int = 0,
)

data class ItemsPage<T>(
    val items: List<T>,
    val continuation: String? = null,
)

data class MonthlyReverie(
    val edition: ReverieEdition,
    val topTracks: List<TrackItem> = emptyList(),
    val totalPlayEvents: Int = 0,
)

data class PersistPlayerState(
    val videoId: String?,
    val positionMs: Long = 0L,
    val queueIndex: Int = 0,
    val isPlaying: Boolean = false,
)

data class PersistQueue(
    val title: String?,
    val items: List<TrackItem>,
    val currentIndex: Int = 0,
    val positionMs: Long = 0L,
)

data class ReverieMotion(
    val tiltDegrees: Float = -12f,
    val durationMs: Int = 420,
)

data class ReveriePalette(
    val background: Color = Color(0xFF100A0C),
    val accent: Color = MikasaColors.RedPrimary,
    val ink: Color = Color.White,
)

data class ReveriePresentation(
    val edition: ReverieEdition,
    val palette: ReveriePalette = ReveriePalette(),
    val motion: ReverieMotion = ReverieMotion(),
)

data class ReverieRecap(
    val monthLabel: String,
    val topArtistName: String,
    val topTrackTitle: String,
    val totalPlays: Int,
)

data class DischiPerTeItem(
    val album: AlbumCardData,
    val reason: String = "Picked for you",
)
