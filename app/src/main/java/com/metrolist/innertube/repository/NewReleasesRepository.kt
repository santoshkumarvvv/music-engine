package com.metrolist.innertube.repository

import android.content.Context
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertubex.pages.SearchFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * StarSound NewReleasesRepository wired to InnerTubeEngine, Room MusicDatabase & DailyChartRepository.
 */
@Singleton
class NewReleasesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
    private val dailyChartRepository: DailyChartRepository,
) {
    private val _releases = MutableStateFlow<List<AlbumCardData>>(emptyList())
    val releases: StateFlow<List<AlbumCardData>> = _releases.asStateFlow()

    suspend fun refresh(): List<AlbumCardData> = withContext(Dispatchers.IO) {
        val fetched = runCatching {
            InnerTubeEngine.search("new music release albums 2026", filter = SearchFilter.ALBUMS).albums
        }.onFailure {
            Timber.w(it, "NewReleasesRepository(${context.packageName}): fetch failed")
        }.getOrDefault(emptyList())
        if (fetched.isNotEmpty()) {
            _releases.value = fetched
            try {
                database.syncFeedSnapshot(
                    tracks = emptyList(),
                    artists = emptyList(),
                    albums = fetched,
                    starredIds = emptySet(),
                )
            } catch (_: Exception) {
            }
        }
        _releases.value
    }

    fun dailyCharts(): DailyChartRepository = dailyChartRepository
}
