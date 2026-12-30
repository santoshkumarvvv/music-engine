package com.mikasa.music.repository

import com.iride.innertube.pages.MoodAndGenres
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Platform-neutral cache for the last fetched mood and genre catalog. */
class MoodAndGenresStore {
    private val mutableItems = MutableStateFlow<List<MoodAndGenres>?>(null)

    val items = mutableItems.asStateFlow()

    fun replace(items: List<MoodAndGenres>) {
        mutableItems.value = items
    }
}
