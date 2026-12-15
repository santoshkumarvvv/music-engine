/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalCoroutinesApi::class, kotlinx.coroutines.FlowPreview::class)

package com.metrolist.innertube.viewmodels

import android.content.Context
import timber.log.Timber
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.innertube.YouTube
import com.metrolist.innertube.innertube.models.ArtistItem
import com.metrolist.innertube.innertube.utils.completed
import com.metrolist.innertube.constants.AlbumSortDescendingKey
import com.metrolist.innertube.constants.AlbumSortType
import com.metrolist.innertube.constants.AlbumSortTypeKey
import com.metrolist.innertube.constants.ArtistFilter
import com.metrolist.innertube.constants.ArtistFilterKey
import com.metrolist.innertube.constants.ArtistSongSortDescendingKey
import com.metrolist.innertube.constants.ArtistSongSortType
import com.metrolist.innertube.constants.ArtistSongSortTypeKey
import com.metrolist.innertube.constants.ArtistSortDescendingKey
import com.metrolist.innertube.constants.ArtistSortType
import com.metrolist.innertube.constants.ArtistSortTypeKey
import com.metrolist.innertube.constants.HideExplicitKey
import com.metrolist.innertube.constants.HideVideoSongsKey
import com.metrolist.innertube.constants.HideYoutubeShortsKey
import com.metrolist.innertube.constants.LibraryFilter
import com.metrolist.innertube.constants.PlaylistSortDescendingKey
import com.metrolist.innertube.constants.PlaylistSortType
import com.metrolist.innertube.constants.PlaylistSortTypeKey
import com.metrolist.innertube.constants.SongFilter
import com.metrolist.innertube.constants.SongFilterKey
import com.metrolist.innertube.constants.SongSortDescendingKey
import com.metrolist.innertube.constants.SongSortType
import com.metrolist.innertube.constants.SongSortTypeKey
import com.metrolist.innertube.constants.DismissedListenedAlbumsKey
import com.metrolist.innertube.constants.DismissedContinueListeningAlbumsKey
import com.metrolist.innertube.constants.ContinueListeningHiddenKey
import com.metrolist.innertube.constants.ContinueListeningIgnoredVisitsKey
import com.metrolist.innertube.constants.ContinueListeningLastIgnoredVisitKey
import com.metrolist.innertube.constants.DismissedSuggestedFollowArtistsKey
import com.metrolist.innertube.constants.RecentlySuggestedAlbumsKey
import com.metrolist.innertube.constants.TopSize
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.data.remote.MusicBrainzRepository
import com.metrolist.innertube.db.entities.Album
import com.metrolist.innertube.db.entities.GlobalAlbumPlayEvent
import com.metrolist.innertube.db.entities.PlaylistEntity
import com.metrolist.innertube.discovery.AlbumRecommendationsGenerator
import com.metrolist.innertube.extensions.filterExplicit
import com.metrolist.innertube.extensions.filterExplicitAlbums
import com.metrolist.innertube.extensions.filterVideoSongs
import com.metrolist.innertube.extensions.filterYoutubeShorts
import com.metrolist.innertube.extensions.matchesNormalizedQuery
import com.metrolist.innertube.extensions.normalizeForSearch
import com.metrolist.innertube.extensions.parseAlbumReleaseDate
import com.metrolist.innertube.extensions.toEnum
import com.metrolist.innertube.models.DischiPerTeItem
import com.metrolist.innertube.playback.DownloadUtil
import com.metrolist.innertube.utils.PodcastRefreshTrigger
import com.metrolist.innertube.utils.SyncUtils
import com.metrolist.innertube.utils.dataStore
import com.metrolist.innertube.utils.get
import com.metrolist.innertube.utils.reportException
import androidx.core.net.toUri
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject

@HiltViewModel
class LibrarySongsViewModel
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
    downloadUtil: DownloadUtil,
    private val syncUtils: SyncUtils,
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    val debouncedSearchQuery = _searchQuery
        .debounce(300)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val allSongs =
        context.dataStore.data
            .map {
                Triple(
                    Triple(
                        it[SongFilterKey].toEnum(SongFilter.LIKED),
                        it[SongSortTypeKey].toEnum(SongSortType.CREATE_DATE),
                        (it[SongSortDescendingKey] ?: true),
                    ),
                    it[HideExplicitKey] ?: false,
                    it[HideVideoSongsKey] ?: false
                )
            }.distinctUntilChanged()
            .flatMapLatest { (filterSort, hideExplicit, hideVideoSongs) ->
                val (filter, sortType, descending) = filterSort
                when (filter) {
                    SongFilter.LIBRARY -> database.songs(sortType, descending).map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
                    SongFilter.LIKED -> database.likedSongs(sortType, descending).map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
                    SongFilter.DOWNLOADED -> database.downloadedSongs(sortType, descending).map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
                    SongFilter.UPLOADED -> database.uploadedSongs(sortType, descending).map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedSongs =
        context.dataStore.data
            .map {
                Triple(
                    it[SongSortTypeKey].toEnum(SongSortType.CREATE_DATE),
                    it[SongSortDescendingKey] ?: true,
                    it[HideExplicitKey] ?: false,
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortType, descending, hideExplicit) ->
                database.downloadedSongs(sortType, descending).map { it.filterExplicit(hideExplicit) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val localSongs = database.localSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncLikedSongs() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncLikedSongs() }
    }

    fun syncLibrarySongs() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncLibrarySongs() }
    }

    fun syncUploadedSongs() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncUploadedSongs() }
    }
}

private const val SUGGESTED_FOLLOW_MIN_PLAYS = 10

@HiltViewModel
class LibraryArtistsViewModel
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
    private val syncUtils: SyncUtils,
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    val debouncedSearchQuery = _searchQuery
        .debounce(300)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private val dismissedSuggestedFollowIds = context.dataStore.data
        .map { prefs ->
            prefs[DismissedSuggestedFollowArtistsKey]?.let { json ->
                runCatching { Json.decodeFromString<List<String>>(json) }.getOrNull()
            }?.toSet().orEmpty()
        }

    val suggestedFollowArtists = combine(
        database.mostPlayedArtists(fromTimeStamp = 0L, limit = 50),
        database.artistsBookmarked(ArtistSortType.CREATE_DATE, true)
            .map { bookmarked ->
                bookmarked.map { it.artist.name.trim().lowercase() }.toSet() to
                    bookmarked.mapNotNull { it.artist.channelId }.toSet()
            },
        dismissedSuggestedFollowIds,
    ) { played, (bookmarkedNames, bookmarkedChannelIds), dismissed ->
        played.filter {
            it.artist.bookmarkedAt == null &&
                !it.artist.isLocal &&
                it.artist.isYouTubeArtist &&
                it.songCount >= SUGGESTED_FOLLOW_MIN_PLAYS &&
                it.id !in dismissed &&
                it.artist.channelId !in bookmarkedChannelIds &&
                it.artist.name.trim().lowercase() !in bookmarkedNames
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun dismissSuggestedFollowArtist(artistId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            context.dataStore.edit { prefs ->
                val existing = prefs[DismissedSuggestedFollowArtistsKey]?.let { json ->
                    runCatching { Json.decodeFromString<List<String>>(json) }.getOrNull()
                }.orEmpty()
                prefs[DismissedSuggestedFollowArtistsKey] =
                    Json.encodeToString((existing.toSet() + artistId).toList())
            }
        }
    }

    fun followSuggestedArtist(artistId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            database.artist(artistId).first()?.let { artist ->
                database.query {
                    update(artist.artist.toggleLike())
                }
            }
        }
    }

    val allArtists =
        context.dataStore.data
            .map {
                Triple(
                    it[ArtistFilterKey].toEnum(ArtistFilter.LIKED),
                    it[ArtistSortTypeKey].toEnum(ArtistSortType.CREATE_DATE),
                    it[ArtistSortDescendingKey] ?: true,
                )
            }.distinctUntilChanged()
            .flatMapLatest { (filter, sortType, descending) ->
                when (filter) {
                    ArtistFilter.LIKED -> database.artistsBookmarked(sortType, descending)
                    ArtistFilter.LIBRARY -> database.artists(sortType, descending)
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredArtists =
        combine(allArtists, searchQuery) { artists, query ->
            val normalizedQuery = query.normalizeForSearch()
            artists
                .filter { artist ->
                    matchesNormalizedQuery(normalizedQuery, artist.artist.name)
                }
                .distinctBy { it.id }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sync() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncArtistsSubscriptions() }
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            allArtists.collect { artists ->
                artists
                    .map { it.artist }
                    .filter {
                        it.thumbnailUrl == null || Duration.between(
                            it.lastUpdateTime,
                            LocalDateTime.now()
                        ) > Duration.ofDays(10)
                    }.forEach { artist ->
                        YouTube.artist(artist.id).onSuccess { artistPage ->
                            database.query {
                                update(artist, artistPage)
                            }
                        }
                    }
            }
        }
    }
}

@Serializable
private data class TimestampedAlbumId(val id: String, val timestamp: Long)

private const val CONTINUE_LISTENING_MIN_STREAK = 3

private fun deriveContinueListeningCandidates(events: List<GlobalAlbumPlayEvent>): Map<String, LocalDateTime> {
    val result = linkedMapOf<String, LocalDateTime>()
    var i = 0
    while (i < events.size) {
        val albumId = events[i].albumId
        var j = i
        while (j < events.size && events[j].albumId == albumId) j++
        if (j - i >= CONTINUE_LISTENING_MIN_STREAK && albumId !in result) {
            result[albumId] = events[i].timestamp
        }
        i = j
    }
    return result
}

private fun Album.isEligibleContinueListeningRelease(): Boolean {
    val type = album.albumType?.trim()?.lowercase() ?: return false
    return when {
        type.contains("single") || type.contains("singol") -> false
        type == "ep" || type.startsWith("ep ") || type.contains("extended play") -> album.songCount > 1
        type.contains("album") -> true
        else -> false
    }
}

@HiltViewModel
class LibraryAlbumsViewModel
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
    private val syncUtils: SyncUtils,
    private val musicBrainzRepository: MusicBrainzRepository,
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    val debouncedSearchQuery = _searchQuery
        .debounce(300)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val allAlbums =
        context.dataStore.data
            .map {
                Triple(
                    it[AlbumSortTypeKey].toEnum(AlbumSortType.CREATE_DATE),
                    it[AlbumSortDescendingKey] ?: true,
                    it[HideExplicitKey] ?: false,
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortType, descending, hideExplicit) ->
                database.albumsLiked(sortType, sortType == AlbumSortType.YEAR || descending)
                    .map { it.filterExplicitAlbums(hideExplicit) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedAlbums = context.dataStore.data
        .map {
            Triple(
                it[AlbumSortTypeKey].toEnum(AlbumSortType.CREATE_DATE),
                it[AlbumSortDescendingKey] ?: true,
                it[HideExplicitKey] ?: false,
            )
        }.distinctUntilChanged()
        .flatMapLatest { (sortType, descending, hideExplicit) ->
            database.albumsDownloaded(sortType, sortType == AlbumSortType.YEAR || descending)
                .map { it.filterExplicitAlbums(hideExplicit) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val attemptedReleaseDates = mutableSetOf<String>()
            context.dataStore.data
                .map { it[AlbumSortTypeKey].toEnum(AlbumSortType.CREATE_DATE) == AlbumSortType.YEAR }
                .distinctUntilChanged()
                .flatMapLatest { byYear ->
                    if (byYear) {
                        combine(allAlbums, downloadedAlbums) { saved, downloaded ->
                            (saved + downloaded).distinctBy { it.id }
                        }
                    } else {
                        flowOf(emptyList())
                    }
                }.collect { albums ->
                    for (album in albums) {
                        val currentSort = context.dataStore.data.first()[AlbumSortTypeKey]
                            .toEnum(AlbumSortType.CREATE_DATE)
                        if (currentSort != AlbumSortType.YEAR) break
                        val previousDate = album.album.releaseDate
                        if (previousDate?.length == 10 && parseAlbumReleaseDate(previousDate) != null) continue
                        val artistName = album.artists.firstOrNull()?.name ?: continue
                        if (!attemptedReleaseDates.add(album.id)) continue
                        val releaseDate = musicBrainzRepository.getAlbumReleaseDate(
                            albumTitle = album.title,
                            artistName = artistName,
                            year = album.album.year,
                        ) ?: continue
                        val parsedDate = parseAlbumReleaseDate(releaseDate) ?: continue
                        if (album.album.year != null && parsedDate.year != album.album.year) continue
                        val hasUsableDate = parseAlbumReleaseDate(previousDate) != null
                        if (hasUsableDate && releaseDate.length <= (previousDate?.length ?: 0)) continue
                        database.updateAlbumReleaseDate(album.id, releaseDate, previousDate)
                    }
                }
        }
    }

    val likedAlbumsSongs = database.songsInBookmarkedAlbums()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isProcessingDownloads = MutableStateFlow(false)
    val isProcessingDownloads = _isProcessingDownloads.asStateFlow()

    fun downloadAllFavoriteAlbums() {
        viewModelScope.launch(Dispatchers.IO) {
            val albums = allAlbums.value
            if (albums.isEmpty()) {
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(
                        context,
                        com.metrolist.innertube.R.string.no_favorite_albums_to_download,
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
                return@launch
            }
            _isProcessingDownloads.value = true
            withContext(Dispatchers.Main) {
                android.widget.Toast.makeText(
                    context,
                    com.metrolist.innertube.R.string.download_all_favorite_albums_started,
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
            try {
                val allSongs = mutableListOf<com.metrolist.innertube.db.entities.Song>()
                for (album in albums) {
                    var songs = database.albumSongs(album.id).first()
                    if (songs.isEmpty()) {
                        runCatching {
                            val ytResult = YouTube.album(album.id)
                            val albumPage = ytResult.getOrNull()
                            if (albumPage != null) {
                                val current = database.album(album.id).first()
                                database.transaction {
                                    if (current == null) {
                                        insert(albumPage)
                                    } else {
                                        update(current.album, albumPage, current.artists)
                                    }
                                }
                                songs = database.albumSongs(album.id).first()
                            }
                        }
                    }
                    allSongs.addAll(songs)
                }
                val distinctSongs = allSongs.distinctBy { it.id }
                distinctSongs.forEach { song ->
                    val downloadRequest = androidx.media3.exoplayer.offline.DownloadRequest
                        .Builder(song.id, song.id.toUri())
                        .setCustomCacheKey(song.id)
                        .setData(song.song.title.toByteArray())
                        .build()
                    androidx.media3.exoplayer.offline.DownloadService.sendAddDownload(
                        context,
                        com.metrolist.innertube.playback.ExoDownloadService::class.java,
                        downloadRequest,
                        false,
                    )
                }
            } finally {
                _isProcessingDownloads.value = false
            }
        }
    }

    fun removeAllFavoriteAlbumsDownloads() {
        viewModelScope.launch(Dispatchers.IO) {
            _isProcessingDownloads.value = true
            try {
                val songIds = mutableSetOf<String>()
                songIds.addAll(likedAlbumsSongs.value.map { it.id })
                for (album in allAlbums.value) {
                    val songs = database.albumSongs(album.id).first()
                    songIds.addAll(songs.map { it.id })
                }
                songIds.forEach { songId ->
                    androidx.media3.exoplayer.offline.DownloadService.sendRemoveDownload(
                        context,
                        com.metrolist.innertube.playback.ExoDownloadService::class.java,
                        songId,
                        false,
                    )
                }
            } finally {
                _isProcessingDownloads.value = false
            }
        }
    }

    fun sync() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncLikedAlbums() }
    }

    private val albumRecommendationsGenerator = AlbumRecommendationsGenerator(database)
    val recommendedAlbums = MutableStateFlow(LibraryAlbumsCache.recommendedAlbums)
    val isRegeneratingRecommendedAlbums = MutableStateFlow(false)

    fun loadRecommendedAlbums() {
        if (recommendedAlbums.value != null) return
        viewModelScope.launch(Dispatchers.IO) {
            isRegeneratingRecommendedAlbums.value = true
            try {
                generateRecommendedAlbums()
            } finally {
                isRegeneratingRecommendedAlbums.value = false
            }
        }
    }

    fun regenerateRecommendedAlbums() {
        viewModelScope.launch(Dispatchers.IO) {
            isRegeneratingRecommendedAlbums.value = true
            try {
                generateRecommendedAlbums()
            } finally {
                isRegeneratingRecommendedAlbums.value = false
            }
        }
    }

    private val recommendationCooldownMs = Duration.ofDays(3).toMillis()

    private suspend fun generateRecommendedAlbums() {
        val hideExplicit = context.dataStore.get(HideExplicitKey, false)
        val explorePage = HomeCache.explorePage ?: YouTube.explore().getOrNull()?.also {
            HomeCache.explorePage = it
        }
        val cutoff = System.currentTimeMillis() - recommendationCooldownMs
        val recentlySuggestedIds = context.dataStore.data.first()[RecentlySuggestedAlbumsKey]?.let { json ->
            runCatching { Json.decodeFromString<List<TimestampedAlbumId>>(json) }.getOrNull()
        }.orEmpty().filter { it.timestamp >= cutoff }.map { it.id }.toSet()

        val generated = albumRecommendationsGenerator.generateForLibrary(
            explorePage = explorePage,
            hideExplicit = hideExplicit,
            seed = System.currentTimeMillis(),
            excludedAlbumIds = allAlbums.value.map { it.id }.toSet(),
            recentlySuggestedIds = recentlySuggestedIds,
        )
        recommendedAlbums.value = generated
        LibraryAlbumsCache.recommendedAlbums = generated
        recordSuggestedAlbums(generated.map { it.id })
    }

    private suspend fun recordSuggestedAlbums(ids: List<String>) {
        if (ids.isEmpty()) return
        val now = System.currentTimeMillis()
        val pruneCutoff = now - recommendationCooldownMs * 3
        context.dataStore.edit { prefs ->
            val existing = prefs[RecentlySuggestedAlbumsKey]?.let { json ->
                runCatching { Json.decodeFromString<List<TimestampedAlbumId>>(json) }.getOrNull()
            }.orEmpty().filter { it.timestamp >= pruneCutoff }
            val merged = (existing + ids.map { TimestampedAlbumId(it, now) })
                .groupBy { it.id }
                .map { (_, entries) -> entries.maxByOrNull { it.timestamp }!! }
            prefs[RecentlySuggestedAlbumsKey] = Json.encodeToString(merged)
        }
    }

    private val dismissedContinueListeningAlbums = context.dataStore.data
        .map { prefs ->
            prefs[DismissedContinueListeningAlbumsKey]?.let { json ->
                runCatching { Json.decodeFromString<List<TimestampedAlbumId>>(json) }.getOrNull()
            }.orEmpty().associate { it.id to it.timestamp }
        }

    val isContinueListeningHidden = context.dataStore.data
        .map { it[ContinueListeningHiddenKey] ?: false }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val recentAlbumPlayEvents = database.recentGlobalAlbumPlayEvents(300)

    private val likedContinueListeningCandidate = combine(recentAlbumPlayEvents, allAlbums) { events, saved ->
        val savedIds = saved.map { it.id }.toSet()
        deriveContinueListeningCandidates(events).keys.any { it in savedIds }
    }.distinctUntilChanged()

    val continueListeningAlbums: StateFlow<List<Album>> = combine(
        recentAlbumPlayEvents,
        allAlbums,
        dismissedContinueListeningAlbums,
    ) { events, saved, dismissed ->
        val savedIds = saved.map { it.id }.toSet()
        deriveContinueListeningCandidates(events)
            .filterKeys { it !in savedIds }
            .filter { (id, timestamp) ->
                val dismissedAt = dismissed[id] ?: return@filter true
                timestamp.toInstant(ZoneOffset.UTC).toEpochMilli() > dismissedAt
            }
    }.flatMapLatest { candidates ->
        if (candidates.isEmpty()) {
            flowOf(emptyList<Album>())
        } else {
            database.albumsByIds(candidates.keys.toList()).map { albums ->
                albums
                    .filter { it.isEligibleContinueListeningRelease() }
                    .sortedByDescending { candidates[it.id] }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            likedContinueListeningCandidate.collect { isLiked ->
                if (isLiked) hideContinueListening()
            }
        }
    }

    fun recordContinueListeningVisit(selectedAlbum: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            context.dataStore.edit { prefs ->
                val current = ContinueListeningVisibilityState(
                    ignoredVisits = prefs[ContinueListeningIgnoredVisitsKey] ?: 0,
                    lastIgnoredVisitAtMs = prefs[ContinueListeningLastIgnoredVisitKey],
                    hidden = prefs[ContinueListeningHiddenKey] ?: false,
                )
                val next = current.recordVisit(selectedAlbum, System.currentTimeMillis())
                prefs[ContinueListeningIgnoredVisitsKey] = next.ignoredVisits
                next.lastIgnoredVisitAtMs?.let { prefs[ContinueListeningLastIgnoredVisitKey] = it }
                if (next.hidden) prefs[ContinueListeningHiddenKey] = true
            }
        }
    }

    fun hideContinueListening() {
        viewModelScope.launch(Dispatchers.IO) {
            context.dataStore.edit { it[ContinueListeningHiddenKey] = true }
        }
    }

    fun dismissContinueListeningAlbum(albumId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            context.dataStore.edit { prefs ->
                val existing = prefs[DismissedContinueListeningAlbumsKey]?.let { json ->
                    runCatching { Json.decodeFromString<List<TimestampedAlbumId>>(json) }.getOrNull()
                }.orEmpty().filterNot { it.id == albumId }
                prefs[DismissedContinueListeningAlbumsKey] = Json.encodeToString(existing + TimestampedAlbumId(albumId, now))
            }
        }
    }

    private val dismissedListenedAlbumIds = context.dataStore.data
        .map { prefs ->
            prefs[DismissedListenedAlbumsKey]?.let { json ->
                runCatching { Json.decodeFromString<List<String>>(json) }.getOrNull()
            }?.toSet().orEmpty()
        }

    val recentlyListenedAlbums = combine(
        database.mostPlayedAlbums(fromTimeStamp = 0L, limit = 50),
        allAlbums,
        dismissedListenedAlbumIds,
    ) { played, saved, dismissed ->
        val savedIds = saved.map { it.id }.toSet()
        played.filter { (it.songCountListened ?: 0) >= 2 && it.id !in savedIds && it.id !in dismissed }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearRecentlyListened() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentIds = recentlyListenedAlbums.value.map { it.id }.toSet()
            if (currentIds.isEmpty()) return@launch
            context.dataStore.edit { prefs ->
                val existing = prefs[DismissedListenedAlbumsKey]?.let { json ->
                    runCatching { Json.decodeFromString<List<String>>(json) }.getOrNull()
                }.orEmpty()
                prefs[DismissedListenedAlbumsKey] = Json.encodeToString((existing.toSet() + currentIds).toList())
            }
        }
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            allAlbums.collect { albums ->
                albums
                    .filter {
                        it.album.songCount == 0
                    }.forEach { album ->
                        YouTube
                            .album(album.id)
                            .onSuccess { albumPage ->
                                database.query {
                                    update(album.album, albumPage, album.artists)
                                }
                            }.onFailure {
                                reportException(it)
                                if (it.message?.contains("NOT_FOUND") == true) {
                                    database.query {
                                        delete(album.album)
                                    }
                                }
                            }
                    }
            }
        }
    }
}

@HiltViewModel
class LibraryPlaylistsViewModel
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val database: MusicDatabase,
    private val syncUtils: SyncUtils,
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    val debouncedSearchQuery = _searchQuery
        .debounce(300)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val allPlaylists =
        context.dataStore.data
            .map {
                Triple(
                    it[PlaylistSortTypeKey].toEnum(PlaylistSortType.CREATE_DATE),
                    it[PlaylistSortDescendingKey] ?: true,
                    it[HideYoutubeShortsKey] ?: false
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortType, descending, hideYoutubeShorts) ->
                database.playlists(sortType, descending).map { playlists ->
                    playlists
                        .filterNot { it.id.startsWith("LP_") }
                        .filterYoutubeShorts(hideYoutubeShorts)
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedPlaylistIds = database.playlistIdsWithDownloadedSongs()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val lastLikedThumbnails = database.lastLikedSongThumbnails()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sync() {
        viewModelScope.launch(Dispatchers.IO) { syncUtils.syncSavedPlaylists() }
    }

    fun downloadAllPlaylists() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { syncUtils.syncSavedPlaylistsSuspend() }
            val playlists = database.playlists(PlaylistSortType.CREATE_DATE, descending = true).first()
            val songs = mutableListOf<com.metrolist.innertube.db.entities.PlaylistSong>()
            for (playlist in playlists.filterNot { it.id == PlaylistEntity.LIKED_PLAYLIST_ID }) {
                songs += database.playlistSongs(playlist.id).first()
            }
            songs.distinctBy { it.song.id }.forEach { playlistSong ->
                val song = playlistSong.song.song
                val request = androidx.media3.exoplayer.offline.DownloadRequest.Builder(
                    song.id,
                    song.id.toUri(),
                ).setCustomCacheKey(song.id)
                    .setData(song.title.toByteArray())
                    .build()
                androidx.media3.exoplayer.offline.DownloadService.sendAddDownload(
                    context,
                    com.metrolist.innertube.playback.ExoDownloadService::class.java,
                    request,
                    false,
                )
            }
        }
    }

    val topValue =
        context.dataStore.data
            .map { it[TopSize] ?: "50" }
            .distinctUntilChanged()
}

@HiltViewModel
class ArtistSongsViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    database: MusicDatabase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val artistId = savedStateHandle.get<String>("artistId")!!
    val artist =
        database
            .artist(artistId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val songs =
        context.dataStore.data
            .map {
                Triple(
                    it[ArtistSongSortTypeKey].toEnum(ArtistSongSortType.CREATE_DATE) to (it[ArtistSongSortDescendingKey]
                        ?: true),
                    it[HideExplicitKey] ?: false,
                    it[HideVideoSongsKey] ?: false
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortDesc, hideExplicit, hideVideoSongs) ->
                val (sortType, descending) = sortDesc
                database.artistSongs(artistId, sortType, descending).map { it.filterExplicit(hideExplicit).filterVideoSongs(hideVideoSongs) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@HiltViewModel
class LibraryMixViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    database: MusicDatabase,
    private val syncUtils: SyncUtils,
) : ViewModel() {
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    val isLibraryMode: MutableState<Boolean> = mutableStateOf(true)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    val debouncedSearchQuery = _searchQuery
        .debounce(300)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val syncAllLibrary = {
         viewModelScope.launch(Dispatchers.IO) {
             syncUtils.tryAutoSync()
         }
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            try {
                YouTube.evictConnections()
                syncUtils.resetState()
                syncUtils.reInjectCredentials()
                syncUtils.performFullSyncSuspend()
                HomeCache.clear()
                LibraryAlbumsCache.clear()
            } catch (e: Exception) {
                Timber.e(e, "Library refresh failed")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    val topValue =
        context.dataStore.data
            .map { it[TopSize] ?: "50" }
            .distinctUntilChanged()
    var artists =
        database
            .artistsBookmarked(
                ArtistSortType.CREATE_DATE,
                true,
            ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var albums = context.dataStore.data
        .map { it[HideExplicitKey] ?: false }
        .distinctUntilChanged()
        .flatMapLatest { hideExplicit ->
            database.albumsLiked(AlbumSortType.CREATE_DATE, true).map { it.filterExplicitAlbums(hideExplicit) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var songs = context.dataStore.data
        .map { Triple(it[HideExplicitKey] ?: false, it[HideVideoSongsKey] ?: false, it[HideYoutubeShortsKey] ?: false) }
        .distinctUntilChanged()
        .flatMapLatest { (hideExplicit, hideVideoSongs, _) ->
            combine(
                database.songs(SongSortType.CREATE_DATE, true),
                database.likedSongs(SongSortType.CREATE_DATE, true)
            ) { librarySongs, likedSongs ->
                (librarySongs + likedSongs)
                    .distinctBy { it.id }
                    .filterExplicit(hideExplicit)
                    .filterVideoSongs(hideVideoSongs)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val localSongs = database.localSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var uploadedSongs = database
        .uploadedSongs(SongSortType.CREATE_DATE, true)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var downloadedAlbums = database
        .albumsDownloadedByDateDesc()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val downloadedSongs = database
        .downloadedSongs(SongSortType.CREATE_DATE, descending = true)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val downloadedPlaylistIds = database.playlistIdsWithDownloadedSongs()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
    var playlists = context.dataStore.data
        .map { it[HideYoutubeShortsKey] ?: false }
        .distinctUntilChanged()
        .flatMapLatest { hideYoutubeShorts ->
            database.playlists(PlaylistSortType.CREATE_DATE, true).map { playlists ->
                playlists
                    .filterNot { it.id.startsWith("LP_") }
                    .filterYoutubeShorts(hideYoutubeShorts)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastLikedDate = database.lastLikedSongDate()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val lastLikedThumbnails = database.lastLikedSongThumbnails()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            albums.collect { albums ->
                albums
                    .filter {
                        it.album.songCount == 0
                    }.forEach { album ->
                        YouTube
                            .album(album.id)
                            .onSuccess { albumPage ->
                                database.query {
                                    update(album.album, albumPage, album.artists)
                                }
                            }.onFailure {
                                reportException(it)
                                if (it.message?.contains("NOT_FOUND") == true) {
                                    database.query {
                                        delete(album.album)
                                    }
                                }
                            }
                    }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            artists.collect { artists ->
                artists
                    .map { it.artist }
                    .filter {
                        it.thumbnailUrl == null ||
                                Duration.between(
                                    it.lastUpdateTime,
                                    LocalDateTime.now(),
                                ) > Duration.ofDays(10)
                    }.forEach { artist ->
                        YouTube.artist(artist.id).onSuccess { artistPage ->
                            database.query {
                                update(artist, artistPage)
                            }
                        }
                    }
            }
        }
    }
}

@HiltViewModel
class LibraryPodcastsViewModel
@Inject
constructor(
    @ApplicationContext context: Context,
    private val database: MusicDatabase,
    private val syncUtils: SyncUtils,
) : ViewModel() {
    val subscribedChannels = database.subscribedPodcasts()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _sePlaylist = MutableStateFlow<com.metrolist.innertube.innertube.models.PlaylistItem?>(null)
    val sePlaylist = _sePlaylist.asStateFlow()

    private val _rdpnPlaylist = MutableStateFlow<com.metrolist.innertube.innertube.models.PlaylistItem?>(null)
    val rdpnPlaylist = _rdpnPlaylist.asStateFlow()

    private val _apiPodcastChannels = MutableStateFlow<List<ArtistItem>>(emptyList())

    val podcastChannels = kotlinx.coroutines.flow.combine(
        _apiPodcastChannels,
        database.bookmarkedPodcastChannels()
    ) { apiChannels, localPodcastChannels ->
        val localAsArtistItems = localPodcastChannels.map { artist ->
            ArtistItem(
                id = artist.id,
                title = artist.artist.name,
                thumbnail = artist.artist.thumbnailUrl,
                shuffleEndpoint = null,
                radioEndpoint = null,
            )
        }

        val apiIds = apiChannels.map { it.id }.toSet()
        val uniqueLocalChannels = localAsArtistItems.filter { it.id !in apiIds }
        apiChannels + uniqueLocalChannels
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val downloadedEpisodes =
        context.dataStore.data
            .map {
                Pair(
                    it[SongSortTypeKey].toEnum(SongSortType.CREATE_DATE) to (it[SongSortDescendingKey] ?: true),
                    it[HideExplicitKey] ?: false
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortDesc, hideExplicit) ->
                val (sortType, descending) = sortDesc
                database.downloadedPodcastEpisodes(sortType, descending).map { it.filterExplicit(hideExplicit) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedEpisodes =
        context.dataStore.data
            .map {
                Pair(
                    it[SongSortTypeKey].toEnum(SongSortType.CREATE_DATE) to (it[SongSortDescendingKey] ?: true),
                    it[HideExplicitKey] ?: false
                )
            }.distinctUntilChanged()
            .flatMapLatest { (sortDesc, hideExplicit) ->
                val (sortType, descending) = sortDesc
                database.savedPodcastEpisodes(sortType, descending).map { it.filterExplicit(hideExplicit) }
            }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private suspend fun fetchSePlaylist() {
        YouTube.library("FEmusic_liked_playlists").completed().onSuccess {
            _sePlaylist.value = it.items
                .filterIsInstance<com.metrolist.innertube.innertube.models.PlaylistItem>()
                .find { it.id == "SE" }
        }.onFailure {
            timber.log.Timber.e(it, "[PODCAST] Failed to fetch SE playlist")
        }
    }

    private suspend fun fetchPodcastChannels() {
        YouTube.libraryPodcastChannels().onSuccess { page ->
            val channels = page.items.filterIsInstance<ArtistItem>()
            _apiPodcastChannels.value = channels
            timber.log.Timber.d("[PODCAST] Fetched ${channels.size} podcast channels from YT Music")
        }.onFailure {
            timber.log.Timber.e(it, "[PODCAST] Failed to fetch podcast channels")
        }
    }

    private suspend fun fetchRdpnPlaylist() {
        YouTube.newEpisodesPlaylistInfo().onSuccess { item ->
            _rdpnPlaylist.value = item
            timber.log.Timber.d("[PODCAST] RDPN playlist: ${item.title}, thumbnail: ${item.thumbnail}")
        }.onFailure {
            timber.log.Timber.e(it, "[PODCAST] Failed to fetch RDPN playlist info")
        }
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            fetchSePlaylist()
        }
        viewModelScope.launch(Dispatchers.IO) {
            fetchPodcastChannels()
        }
        viewModelScope.launch(Dispatchers.IO) {
            fetchRdpnPlaylist()
        }
        viewModelScope.launch(Dispatchers.IO) {
            syncUtils.syncPodcastSubscriptionsSuspend()
        }
        viewModelScope.launch(Dispatchers.IO) {
            PodcastRefreshTrigger.refreshFlow.collect {
                kotlinx.coroutines.delay(1500)
                fetchPodcastChannels()
            }
        }
    }

    fun clearPodcastData() {
        viewModelScope.launch(Dispatchers.IO) {
            syncUtils.clearPodcastData()
        }
    }

    suspend fun refreshAll() {
        fetchSePlaylist()
        fetchPodcastChannels()
        fetchRdpnPlaylist()
        syncUtils.syncPodcastSubscriptionsSuspend()
        syncUtils.syncEpisodesForLaterSuspend()
    }

    /**
     * Force refresh podcast channels. Called when screen becomes visible.
     */
    fun refreshChannels() {
        viewModelScope.launch(Dispatchers.IO) {
            fetchPodcastChannels()
        }
    }
}

@HiltViewModel
class LibraryViewModel
@Inject
constructor() : ViewModel() {
    private val curScreen = mutableStateOf(LibraryFilter.LIBRARY)
    val filter: MutableState<LibraryFilter> = curScreen
}
