/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iride.innertube.YouTube
import com.iride.innertube.pages.ChartsPage
import com.mikasa.music.shared.logic.SharedLogicBridge
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChartsViewModel @Inject constructor() : ViewModel() {
    private val _chartsPage = MutableStateFlow<ChartsPage?>(null)
    val chartsPage = _chartsPage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        loadCharts()
    }

    fun loadCharts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = YouTube.getChartsPage()
            val remote = result.getOrNull()
            if (remote != null && remote.sections.isNotEmpty()) {
                _chartsPage.value = remote
            } else {
                val fallback = SharedLogicBridge.fetchFallbackChartsPage()
                if (fallback != null) {
                    _chartsPage.value = fallback
                } else {
                    _error.value = result.exceptionOrNull()?.message?.let { "Failed to load charts: $it" }
                }
            }
            _isLoading.value = false
        }
    }

    fun loadMore() {
        viewModelScope.launch {
            _chartsPage.value?.continuation?.let { continuation ->
                _isLoading.value = true
                YouTube.getChartsPage(continuation)
                    .onSuccess { newPage ->
                        _chartsPage.value = _chartsPage.value?.copy(
                            sections = _chartsPage.value?.sections.orEmpty() + newPage.sections,
                            continuation = newPage.continuation
                        )
                    }
                    .onFailure { e ->
                        _error.value = "Failed to load more: ${e.message}"
                    }
                _isLoading.value = false
            }
        }
    }
}
