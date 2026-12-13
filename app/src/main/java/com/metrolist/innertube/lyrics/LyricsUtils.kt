package com.metrolist.innertube.lyrics

/**
 * StarSound LyricsUtils — real LRC / synced lyrics parser & active line lookup.
 */
object LyricsUtils {
    private val LINE_REGEX = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")

    fun parseLyrics(raw: String): List<LyricsEntry> {
        if (raw.isBlank()) return emptyList()
        val parsed = mutableListOf<LyricsEntry>()
        raw.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEach
            val match = LINE_REGEX.matchEntire(trimmed)
            if (match != null) {
                val mins = match.groupValues[1].toLongOrNull() ?: 0L
                val secs = match.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = match.groupValues[3]
                val millis = when (fracRaw.length) {
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fracRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                val text = match.groupValues[4].trim()
                if (text.isNotEmpty()) {
                    parsed.add(LyricsEntry(time = (mins * 60L + secs) * 1000L + millis, text = text))
                }
            } else if (!trimmed.startsWith("[")) {
                parsed.add(LyricsEntry(time = -1L, text = trimmed))
            }
        }
        return if (parsed.any { it.time >= 0L }) parsed.filter { it.time >= 0L }.sorted() else parsed
    }

    fun findCurrentLineIndex(lines: List<LyricsEntry>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var current = -1
        for (i in lines.indices) {
            if (lines[i].time <= positionMs) current = i else break
        }
        return current
    }
}
