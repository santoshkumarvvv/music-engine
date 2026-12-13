package com.metrolist.innertube.lyrics

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface TranslationStatus {
    data object Idle : TranslationStatus
    data object Translating : TranslationStatus
    data object Ready : TranslationStatus
    data class Error(val message: String) : TranslationStatus
}

/**
 * StarSound LyricsTranslationHelper — manages translation state & bilingual line formatting.
 */
object LyricsTranslationHelper {
    private val _status = MutableStateFlow<TranslationStatus>(TranslationStatus.Idle)
    val status: StateFlow<TranslationStatus> = _status.asStateFlow()

    fun formatWithTranslation(entry: LyricsEntry): String =
        if (entry.translatedText.isNullOrBlank()) entry.text
        else "${entry.text}\n${entry.translatedText}"

    fun reset() {
        _status.value = TranslationStatus.Idle
    }
}
