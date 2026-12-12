package com.metrolist.innertube.utils

import com.metrolist.innertube.formatDurationMs

fun makeTimeString(durationMs: Long): String = formatDurationMs(durationMs)

fun compactHomeTitle(raw: String): String =
    raw.trim().replace(Regex("""\s+"""), " ")

fun <T, K> appendLoadedHomeSections(
    current: List<T>,
    incoming: List<T>,
    keySelector: (T) -> K,
): List<T> {
    if (current.isEmpty()) return incoming
    val seen = current.map(keySelector).toHashSet()
    return current + incoming.filter { seen.add(keySelector(it)) }
}

class HomeShelfOrder {
    private var lastWasFourRows = false

    fun canAdd(hasFourRows: Boolean): Boolean = !(lastWasFourRows && hasFourRows)

    fun added(hasFourRows: Boolean) {
        lastWasFourRows = hasFourRows
    }
}
