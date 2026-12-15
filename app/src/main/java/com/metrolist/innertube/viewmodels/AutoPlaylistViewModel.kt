/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.innertube.viewmodels

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.constants.AutoPlaylistSongSortDescendingKey
import com.metrolist.innertube.constants.AutoPlaylistSongSortType
import com.metrolist.innertube.constants.AutoPlaylistSongSortTypeKey
import com.metrolist.innertube.constants.HideExplicitKey
import com.metrolist.innertube.constants.HideVideoSongsKey
import com.metrolist.innertube.constants.SongSortType
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.extensions.filterExplicit
import com.metrolist.innertube.extensions.filterVideoSongs
import com.metrolist.innertube.extensions.toEnum
import com.metrolist.innertube.utils.SyncUtils
import com.metrolist.innertube.utils.dataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AutoPlaylistViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    private val database: MusicDatabase,
    savedStateHandle: SavedStateHandle,
    private val syncUtils: SyncUtils,
) : ViewModel() {
    val playlist = savedStateHandle.get<String>("playlist")!!

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val likedSongs =
        context.dataStore.data
            .map {
                Triple(
                    it[AutoPlaylistSongSortTypeKey].toEnum(AutoPlaylistSongSortType.CREATE_DATE) to (it[AutoPlaylistSongSortDescendingKey]
                        ?: true),
                    it[HideExplicitKey] ?: false,
                    it[HideVideoSongsKey] ?: false
                )
            }
            .distinctUntilChanged()
            .flatMapLatest { (sortDesc, hideExplicit, hideVideoSongs) ->
                val (sortType, descending) = sortDesc
                val sortTypeMapped = when (sortType) {
                    AutoPlaylistSongSortType.CREATE_DATE -> SongSortType.CREATE_DATE
                    AutoPlaylistSongSortType.NAME -> SongSortType.NAME
                    AutoPlaylistSongSortType.ARTIST -> SongSortType.ARTIST
                    AutoPlaylistSongSortType.PLAY_TIME -> SongSortType.PLAY_TIME
                }

                when (playlist) {
                    "liked" -> database.likedSongs(sortTypeMapped, descending)
                    "downloaded" -> database.downloadedSongs(sortTypeMapped, descending)
                    "uploaded" -> database.uploadedSongs(sortTypeMapped, descending)
                    "starred" -> database.starredSongs(sortTypeMapped, descending)
                    else -> flowOf(emptyList())
                }.map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
            }
            .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Lazily, emptyList())

    fun syncLikedSongs() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncLikedSongs() }
    }

    fun syncUploadedSongs() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncUploadedSongs() }
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            when (playlist) {
                "liked" -> syncUtils.syncLikedSongsSuspend()
                "uploaded" -> syncUtils.syncUploadedSongsSuspend()
            }
            _isRefreshing.value = false
        }
    }

    val categoryController = PlaylistCategoryController(database, playlist, viewModelScope)
    val categories get() = categoryController.categories
    val songCategoryIds get() = categoryController.songCategoryIds

    fun createCategory(name: String, colorHex: String? = null) = categoryController.createCategory(name, colorHex)
    fun removeCategory(category: com.metrolist.innertube.db.entities.PlaylistCategoryEntity) = categoryController.removeCategory(category)
    fun addSongsToCategories(songIds: List<String>, categoryIds: List<String>) =
        categoryController.addSongsToCategories(songIds, categoryIds)
    fun reorderCategories(orderedCategoryIds: List<String>) = categoryController.reorderCategories(orderedCategoryIds)
    fun syncAutoCategories(genreBySongId: Map<String, List<String>>) = categoryController.syncAutoCategories(genreBySongId)
}
