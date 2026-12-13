package com.metrolist.innertube.wrapped

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class WrappedViewModel @Inject constructor(
    val manager: WrappedManager,
) : ViewModel() {
    val summary: StateFlow<WrappedSummary> = manager.observeSummary()
        .stateIn(viewModelScope, SharingStarted.Lazily, WrappedSummary())
}
