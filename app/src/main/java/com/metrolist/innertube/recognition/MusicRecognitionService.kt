package com.metrolist.innertube.recognition

import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem
import com.metrolist.innertubex.pages.SearchFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

sealed interface RecognitionStatus {
    data object Ready : RecognitionStatus
    data object Listening : RecognitionStatus
    data object Processing : RecognitionStatus
    data class Success(val track: TrackItem) : RecognitionStatus
    data class Error(val message: String) : RecognitionStatus
}

object MusicRecognitionService {
    private val _status = MutableStateFlow<RecognitionStatus>(RecognitionStatus.Ready)
    val status: StateFlow<RecognitionStatus> = _status.asStateFlow()

    fun reset() {
        _status.value = RecognitionStatus.Ready
    }

    suspend fun recognizeByHint(queryHint: String): RecognitionStatus = withContext(Dispatchers.IO) {
        _status.value = RecognitionStatus.Processing
        val track = runCatching {
            InnerTubeEngine.search(queryHint, filter = SearchFilter.SONGS).tracks.firstOrNull()
        }.getOrNull()
        val result = if (track != null) {
            RecognitionStatus.Success(track)
        } else {
            RecognitionStatus.Error("No matching track found")
        }
        _status.value = result
        result
    }
}
