/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import com.metrolist.innertube.repository.SharedContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MoodAndGenresViewModel
@Inject
constructor(
    repository: SharedContentRepository
) : ViewModel() {
    val moodAndGenres = repository.moodAndGenres
}
