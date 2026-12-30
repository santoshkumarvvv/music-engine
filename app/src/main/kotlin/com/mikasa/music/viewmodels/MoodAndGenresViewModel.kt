package com.mikasa.music.viewmodels

import androidx.lifecycle.ViewModel
import com.mikasa.music.repository.SharedContentRepository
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
