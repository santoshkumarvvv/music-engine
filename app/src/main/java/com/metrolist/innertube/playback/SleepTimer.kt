package com.metrolist.innertube.playback

import com.metrolist.innertube.MusicPlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * StarSound SleepTimer wired cleanly to MusicPlayerController.pausePlayback().
 */
class SleepTimer(private val scope: CoroutineScope) {
    private var timerJob: Job? = null

    private val _remainingMs = MutableStateFlow(0L)
    val remainingMs: StateFlow<Long> = _remainingMs.asStateFlow()

    val isActive: Boolean get() = timerJob?.isActive == true

    fun start(minutes: Int) {
        cancel()
        if (minutes <= 0) return
        val endAt = System.currentTimeMillis() + minutes * 60_000L
        timerJob = scope.launch {
            while (true) {
                val left = (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
                _remainingMs.value = left
                if (left == 0L) {
                    MusicPlayerController.pausePlayback()
                    break
                }
                delay(1_000L)
            }
        }
    }

    fun cancel() {
        timerJob?.cancel()
        timerJob = null
        _remainingMs.value = 0L
    }
}
