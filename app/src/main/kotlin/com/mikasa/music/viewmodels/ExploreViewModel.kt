/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iride.innertube.YouTube
import com.iride.innertube.models.filterExplicit
import com.iride.innertube.pages.ExplorePage
import com.mikasa.music.constants.HideExplicitKey
import com.mikasa.music.db.MusicDatabase
import com.mikasa.music.shared.logic.SharedLogicBridge
import com.mikasa.music.utils.dataStore
import com.mikasa.music.utils.get
import com.mikasa.music.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel
@Inject
constructor(
    @ApplicationContext val context: Context,
    val database: MusicDatabase,
) : ViewModel() {
    val explorePage = MutableStateFlow<ExplorePage?>(null)

    private suspend fun load() {
        val hideExplicit = context.dataStore.get(HideExplicitKey, false)
        val remote = YouTube
            .explore()
            .onFailure { reportException(it) }
            .getOrNull()
        val page = if (remote != null && (remote.newReleaseAlbums.isNotEmpty() || remote.moodAndGenres.isNotEmpty())) {
            remote
        } else {
            SharedLogicBridge.fetchFallbackExplorePage()
        } ?: return

        val artists: MutableMap<Int, String> = mutableMapOf()
        val favouriteArtists: MutableMap<Int, String> = mutableMapOf()
        database.allArtistsByPlayTime().first().let { list ->
            var favIndex = 0
            for ((artistsIndex, artist) in list.withIndex()) {
                artists[artistsIndex] = artist.id
                if (artist.artist.bookmarkedAt != null) {
                    favouriteArtists[favIndex] = artist.id
                    favIndex++
                }
            }
        }
        explorePage.value =
            page.copy(
                newReleaseAlbums =
                page.newReleaseAlbums
                    .sortedBy { album ->
                        val artistIds = album.artists.orEmpty().mapNotNull { it.id }
                        val firstArtistKey =
                            artistIds.firstNotNullOfOrNull { artistId ->
                                if (artistId in favouriteArtists.values) {
                                    favouriteArtists.entries.firstOrNull { it.value == artistId }?.key
                                } else {
                                    artists.entries.firstOrNull { it.value == artistId }?.key
                                }
                            } ?: Int.MAX_VALUE
                        firstArtistKey
                    }.filterExplicit(hideExplicit),
            )
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            load()
        }
    }
}
