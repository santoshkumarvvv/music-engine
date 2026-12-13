package com.metrolist.innertube.lyrics

object LyricsTranslationHelper {
    fun formatWithTranslation(entry: LyricsEntry): String =
        if (entry.translatedText.isNullOrBlank()) entry.text
        else "${entry.text}\n${entry.translatedText}"
}
