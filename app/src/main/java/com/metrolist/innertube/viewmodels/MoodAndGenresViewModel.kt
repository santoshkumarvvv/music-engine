package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.data.remote.GenreArtwork
import com.metrolist.innertube.data.remote.GenreArtworkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Real @HiltViewModel MoodAndGenresViewModel resolving StarSound genre cards through
 * GenreArtworkRepository (InnerTubeEngine).
 */
@HiltViewModel
class MoodAndGenresViewModel @Inject constructor() : ViewModel() {

    private val _genres = MutableStateFlow(GenreArtworkRepository.defaultGenres)
    val genres: StateFlow<List<GenreArtwork>> = _genres.asStateFlow()

    init {
        viewModelScope.launch {
            val resolved = GenreArtworkRepository.defaultGenres.map { g ->
                GenreArtworkRepository.resolveGenreArtwork(g)
            }
            _genres.value = resolved
        }
    }
}
