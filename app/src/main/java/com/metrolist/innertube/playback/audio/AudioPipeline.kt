package com.metrolist.innertube.playback.audio

import com.metrolist.innertube.MusicPlayerController
import com.metrolist.innertube.TrackItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * StarSound playback/audio, playback/vocals, playback/alarm, VideoPlayback, ReverieAudio,
 * PlaybackDissolve & DownloadUtil abstractions wired around untouched MusicPlayerController.
 */
data class VocalSeparationConfig(
    val enabled: Boolean = false,
    val vocalBalance: Float = 1.0f, // 0f = instrumental karaoke, 1f = full original
)

object VocalSeparatorEngine {
    private val _config = MutableStateFlow(VocalSeparationConfig())
    val config: StateFlow<VocalSeparationConfig> = _config.asStateFlow()

    fun setVocalBalance(balance: Float) {
        val clamped = balance.coerceIn(0f, 1f)
        _config.value = _config.value.copy(enabled = clamped < 0.99f, vocalBalance = clamped)
    }
}

data class AlarmSchedule(
    val enabled: Boolean = false,
    val hour: Int = 7,
    val minute: Int = 30,
)

object PlaybackAlarmManager {
    private val _schedule = MutableStateFlow(AlarmSchedule())
    val schedule: StateFlow<AlarmSchedule> = _schedule.asStateFlow()

    fun update(schedule: AlarmSchedule) {
        _schedule.value = schedule
    }
}

object VideoPlaybackPolicy {
    var preferAudioOnly: Boolean = true
}

object PlaybackDissolve {
    const val CROSSFADE_DURATION_MS: Long = 3_000L
    fun isCrossfadeActive(): Boolean = MusicPlayerController.playerState.value.isPlaying
}

object ManualDissolveGate {
    @Volatile
    var manualSkipInProgress: Boolean = false
}

object ReverieMixer {
    fun playReveriePreview(tracks: List<TrackItem>) {
        if (tracks.isNotEmpty()) MusicPlayerController.playQueue(tracks.shuffled(), 0)
    }
}

object DownloadUtil {
    private val downloadedIds = linkedSetOf<String>()

    fun isDownloaded(videoId: String): Boolean = videoId in downloadedIds

    fun markCached(videoId: String) {
        downloadedIds += videoId
    }
}
