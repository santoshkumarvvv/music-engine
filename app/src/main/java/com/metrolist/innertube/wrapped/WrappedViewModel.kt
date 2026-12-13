package com.metrolist.innertube.wrapped

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class WrappedViewModel @Inject constructor(
    val manager: WrappedManager,
) : ViewModel() {
    val state: StateFlow<WrappedState> = manager.state
}
