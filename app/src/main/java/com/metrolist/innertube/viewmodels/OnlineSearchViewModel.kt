package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.SearchResult
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.entities.SearchHistory
import com.metrolist.innertubex.pages.SearchFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Full @HiltViewModel OnlineSearchViewModel executing live InnerTubeEngine.search()
 * and persisting search history in Room SQLite.
 */
@HiltViewModel
class OnlineSearchViewModel @Inject constructor(
    private val database: MusicDatabase,
) : ViewModel() {

    val searchHistory: StateFlow<List<String>> = database.searchHistory()
        .map { rows -> rows.map { it.query }.distinct() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedFilter = MutableStateFlow<SearchFilter?>(null)
    val selectedFilter: StateFlow<SearchFilter?> = _selectedFilter.asStateFlow()

    private val _searchResult = MutableStateFlow<SearchResult?>(null)
    val searchResult: StateFlow<SearchResult?> = _searchResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String, immediate: Boolean = false) {
        _query.value = newQuery
        triggerSearch(immediate = immediate)
    }

    fun selectFilter(filter: SearchFilter?) {
        _selectedFilter.value = filter
        if (_query.value.isNotBlank()) {
            triggerSearch(immediate = true)
        }
    }

    fun submitQuery(rawQuery: String = _query.value) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return
        _query.value = trimmed
        saveQuery(trimmed)
        triggerSearch(immediate = true)
    }

    fun clearQuery() {
        searchJob?.cancel()
        _query.value = ""
        _searchResult.value = null
        _errorMessage.value = null
        _isLoading.value = false
    }

    private fun triggerSearch(immediate: Boolean) {
        searchJob?.cancel()
        val trimmed = _query.value.trim()
        if (trimmed.isEmpty()) {
            _searchResult.value = null
            _errorMessage.value = null
            _isLoading.value = false
            return
        }
        val filter = _selectedFilter.value
        searchJob = viewModelScope.launch {
            if (!immediate) delay(360L)
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val res = withContext(Dispatchers.IO) {
                    InnerTubeEngine.search(query = trimmed, filter = filter)
                }
                _searchResult.value = res
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _errorMessage.value = e.message ?: "Search failed"
                _searchResult.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.deleteSearchHistory(trimmed)
                database.insertSearchHistory(SearchHistory(query = trimmed))
            } catch (_: Exception) {
            }
        }
    }

    fun removeQuery(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.deleteSearchHistory(query)
            } catch (_: Exception) {
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.clearSearchHistory()
            } catch (_: Exception) {
            }
        }
    }
}
