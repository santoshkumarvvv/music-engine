package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.SearchHistory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Real @HiltViewModel OnlineSearchViewModel persisting search history into Room SQLite.
 */
@HiltViewModel
class OnlineSearchViewModel @Inject constructor(
    private val database: MusicDatabase,
) : ViewModel() {

    val searchHistory: StateFlow<List<String>> = database.searchHistory()
        .map { rows -> rows.map { it.query }.distinct() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun saveQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                database.deleteSearchHistory(trimmed)
                database.insertSearchHistory(SearchHistory(query = trimmed))
            }
        }
    }

    fun removeQuery(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { database.deleteSearchHistory(query) }
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { database.clearSearchHistory() }
        }
    }
}
