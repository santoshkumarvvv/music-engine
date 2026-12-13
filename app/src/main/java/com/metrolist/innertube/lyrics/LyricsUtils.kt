package com.metrolist.innertube.lyrics

import org.jsoup.Jsoup

/**
 * StarSound LyricsUtils — real LRC, enhanced word-synced LRC (<mm:ss.xx> tags),
 * plain text & HTML/TTML subtitle parser + active line & word index resolvers.
 */
object LyricsUtils {
    private val LINE_REGEX = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")
    private val WORD_TAG_REGEX = Regex("""<(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?>([^<]+)""")
    private val META_TAG_REGEX = Regex("""^\[[a-zA-Z]+:.*]$""")

    fun parseLyrics(raw: String): List<LyricsEntry> {
        if (raw.isBlank()) return emptyList()
        val normalized = if (raw.contains("<tt") || raw.contains("<p ")) {
            Jsoup.parse(raw).text()
        } else {
            raw
        }

        val entries = mutableListOf<LyricsEntry>()
        normalized.lines().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || META_TAG_REGEX.matches(trimmed)) return@forEach
            val lineMatch = LINE_REGEX.matchEntire(trimmed)
            if (lineMatch != null) {
                val timeMs = parseTimeMs(
                    lineMatch.groupValues[1],
                    lineMatch.groupValues[2],
                    lineMatch.groupValues[3],
                )
                val body = lineMatch.groupValues[4].trim()
                val wordMatches = WORD_TAG_REGEX.findAll(body).toList()
                if (wordMatches.isNotEmpty()) {
                    val words = wordMatches.mapIndexed { i, wm ->
                        val startSec = parseTimeMs(
                            wm.groupValues[1],
                            wm.groupValues[2],
                            wm.groupValues[3],
                        ) / 1000.0
                        val endSec = wordMatches.getOrNull(i + 1)?.let { next ->
                            parseTimeMs(
                                next.groupValues[1],
                                next.groupValues[2],
                                next.groupValues[3],
                            ) / 1000.0
                        } ?: (startSec + 0.6)
                        WordTimestamp(
                            text = wm.groupValues[4],
                            startTime = startSec,
                            endTime = endSec.coerceAtLeast(startSec + 0.1),
                        )
                    }
                    val joinedText = words.joinToString("") { it.text }.trim()
                    if (joinedText.isNotEmpty()) {
                        entries.add(LyricsEntry(time = timeMs, text = joinedText, words = words))
                    }
                } else if (body.isNotEmpty()) {
                    entries.add(LyricsEntry(time = timeMs, text = body))
                }
            } else if (!trimmed.startsWith("[")) {
                entries.add(LyricsEntry(time = -1L, text = trimmed))
            }
        }
        return if (entries.any { it.time >= 0L }) {
            entries.filter { it.time >= 0L }.sorted()
        } else {
            entries
        }
    }

    fun findCurrentLineIndex(lines: List<LyricsEntry>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var active = -1
        for (i in lines.indices) {
            if (lines[i].time <= positionMs) active = i else break
        }
        return active
    }

    fun findCurrentWordIndex(words: List<WordTimestamp>?, positionMs: Long): Int {
        if (words.isNullOrEmpty()) return -1
        val posSec = positionMs / 1000.0
        return words.indexOfLast { posSec >= it.startTime }
    }

    private fun parseTimeMs(mins: String, secs: String, frac: String): Long {
        val m = mins.toLongOrNull() ?: 0L
        val s = secs.toLongOrNull() ?: 0L
        val ms = when (frac.length) {
            1 -> (frac.toLongOrNull() ?: 0L) * 100L
            2 -> (frac.toLongOrNull() ?: 0L) * 10L
            3 -> frac.toLongOrNull() ?: 0L
            else -> 0L
        }
        return (m * 60L + s) * 1000L + ms
    }
}
