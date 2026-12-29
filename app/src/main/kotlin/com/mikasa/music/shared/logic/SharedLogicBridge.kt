/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.mikasa.music.shared.logic

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import com.iride.innertube.YouTube
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.Artist
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.BrowseEndpoint
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.YTItem
import com.iride.innertube.pages.ArtistPage
import com.iride.innertube.pages.ArtistSection
import com.iride.innertube.pages.ChartsPage
import com.iride.innertube.pages.ExplorePage
import com.iride.innertube.pages.HomePage
import com.iride.innertube.pages.MoodAndGenres
import com.iride.innertube.pages.SearchSummary
import com.iride.innertube.pages.SearchSummaryPage
import com.mikasa.engine.AlbumCardData
import com.mikasa.engine.ArtistProfile
import com.mikasa.engine.InnerTubeEngine
import com.mikasa.engine.TrackItem
import com.mikasa.engine.data.remote.GenreArtworkRepository
import com.mikasa.music.db.entities.ArtistEntity as DbArtistEntity
import com.mikasa.music.db.entities.Song as DbSong
import com.mikasa.music.models.toMediaMetadata
import com.mikasa.music.utils.GenreProvider
import com.mikasa.music.viewmodels.HomeCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Unified domain policies & live InnerTubeEngine conversion bridges adapted from
 * Mikasa shared domain logic (HomeSectionOrder, ExplorePresentationPolicy, OnboardingPageFlow,
 * SearchSuggestionRanking, ChartDirectoryEngine, LyricsProviderOrderPolicy, LibraryOrdering).
 */
object SharedLogicBridge {

    enum class LyricsTierPriority(val rank: Int) {
        BETTER_LYRICS_WORD(0),
        LYRICS_PLUS_WORD(1),
        PAXSENIX_WORD(2),
        LRCLIB_SYNCED(3),
        KUGOU_SYNCED(4),
        YOUTUBE_TRANSCRIPT_OR_PLAIN(5),
    }

    fun parseDurationSeconds(duration: String): Int {
        val parts = duration.trim().split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            2 -> (parts[0] * 60 + parts[1]).coerceAtLeast(0)
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]).coerceAtLeast(0)
            else -> 180
        }
    }

    fun TrackItem.toSongItem(): SongItem = SongItem(
        id = videoId,
        title = title,
        artists = listOf(Artist(name = artist.ifBlank { "YouTube Music" }, id = artistBrowseId)),
        album = albumName?.takeIf { it.isNotBlank() }?.let {
            com.iride.innertube.models.Album(id = "MPREb_$videoId", name = it)
        },
        duration = parseDurationSeconds(duration),
        thumbnail = thumbnail.orEmpty(),
        explicit = false,
    )

    fun AlbumCardData.toAlbumItem(): AlbumItem = AlbumItem(
        browseId = id,
        playlistId = id,
        title = title,
        artists = subtitle?.takeIf { it.isNotBlank() }?.let { listOf(Artist(name = it, id = null)) },
        year = year,
        thumbnail = artworkUrl.orEmpty(),
        explicit = false,
    )

    fun AlbumCardData.toPlaylistItem(): PlaylistItem = PlaylistItem(
        id = id,
        title = title,
        author = subtitle?.takeIf { it.isNotBlank() }?.let { Artist(name = it, id = null) },
        songCountText = null,
        thumbnail = artworkUrl,
        playEndpoint = null,
        shuffleEndpoint = null,
        radioEndpoint = null,
    )

    fun ArtistProfile.toArtistItem(): ArtistItem = ArtistItem(
        id = browseId ?: name,
        title = name,
        thumbnail = avatarUrl,
        shuffleEndpoint = null,
        radioEndpoint = null,
    )

    suspend fun fetchFallbackHomePage(): HomePage? = withContext(Dispatchers.IO) {
        val engineHome = runCatching { InnerTubeEngine.home() }.getOrNull() ?: return@withContext null
        val mappedSections = engineHome.sections.mapNotNull { section ->
            val ytItems: List<YTItem> = buildList {
                section.tracks.forEach { add(it.toSongItem()) }
                section.albums.forEach { card ->
                    if (card.isPlaylist) add(card.toPlaylistItem()) else add(card.toAlbumItem())
                }
                section.artists.forEach { add(it.toArtistItem()) }
            }
            if (ytItems.isEmpty()) null else HomePage.Section(
                title = section.header,
                label = null,
                thumbnail = null,
                endpoint = null,
                items = ytItems,
            )
        }
        val chips = engineHome.chips.map { chip ->
            HomePage.Chip(
                title = chip.title,
                endpoint = null,
                deselectEndPoint = null,
                isSelected = false,
            )
        }
        if (mappedSections.isEmpty()) null else HomePage(chips = chips, sections = mappedSections, continuation = null)
    }

    suspend fun fetchFallbackExplorePage(): ExplorePage? = withContext(Dispatchers.IO) {
        val songsAndAlbums = runCatching { InnerTubeEngine.home() }.getOrNull()
        val albumCards = songsAndAlbums?.sections
            ?.flatMap { it.albums }
            ?.filter { !it.isPlaylist }
            ?.distinctBy { it.id }
            .orEmpty()
        val searchedAlbums = if (albumCards.isEmpty()) {
            runCatching { InnerTubeEngine.search("New music albums 2026") }.getOrNull()?.albums.orEmpty()
        } else {
            albumCards
        }
        val moodGenres = GenreArtworkRepository.defaultGenres
            .map { g ->
                MoodAndGenres.Item(
                    title = g.title,
                    stripeColor = g.accentColor.toArgb().toLong(),
                    endpoint = BrowseEndpoint(browseId = "FEmusic_moods_and_genres_category", params = g.browseQuery),
                )
            }
        if (searchedAlbums.isEmpty() && moodGenres.isEmpty()) return@withContext null
        ExplorePage(
            newReleaseAlbums = searchedAlbums.map { it.toAlbumItem() },
            moodAndGenres = moodGenres,
        )
    }

    suspend fun fetchFallbackChartsPage(): ChartsPage? = withContext(Dispatchers.IO) {
        val topHits = runCatching { InnerTubeEngine.search("Top global hits songs") }.getOrNull()
        val engineHome = runCatching { InnerTubeEngine.home() }.getOrNull()
        val trackItems = (topHits?.tracks.orEmpty() + engineHome?.sections?.flatMap { it.tracks }.orEmpty())
            .distinctBy { it.videoId }
            .take(20)
        val playlistItems = engineHome?.sections
            ?.flatMap { it.albums }
            ?.filter { it.isPlaylist }
            ?.distinctBy { it.id }
            ?.take(10)
            .orEmpty()

        val sections = buildList {
            if (trackItems.isNotEmpty()) {
                add(
                    ChartsPage.ChartSection(
                        title = "Top songs",
                        items = trackItems.map { it.toSongItem() },
                        chartType = ChartsPage.ChartType.TRENDING,
                    ),
                )
            }
            if (playlistItems.isNotEmpty()) {
                add(
                    ChartsPage.ChartSection(
                        title = "Top charts & playlists",
                        items = playlistItems.map { it.toPlaylistItem() },
                        chartType = ChartsPage.ChartType.GENRE,
                    ),
                )
            }
        }
        if (sections.isEmpty()) null else ChartsPage(sections = sections, continuation = null)
    }

    suspend fun fetchFallbackSearchSummary(query: String): SearchSummaryPage? = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext null
        val result = runCatching { InnerTubeEngine.search(query) }.getOrNull() ?: return@withContext null
        val summaries = buildList {
            if (result.tracks.isNotEmpty()) {
                add(SearchSummary(title = "Songs", items = result.tracks.map { it.toSongItem() }))
            }
            if (result.artists.isNotEmpty()) {
                add(SearchSummary(title = "Artists", items = result.artists.map { it.toArtistItem() }))
            }
            val albums = result.albums.filter { !it.isPlaylist }
            val playlists = result.albums.filter { it.isPlaylist }
            if (albums.isNotEmpty()) {
                add(SearchSummary(title = "Albums", items = albums.map { it.toAlbumItem() }))
            }
            if (playlists.isNotEmpty()) {
                add(SearchSummary(title = "Playlists", items = playlists.map { it.toPlaylistItem() }))
            }
        }
        if (summaries.isEmpty()) null else SearchSummaryPage(summaries = summaries)
    }

    private fun com.metrolist.innertubex.pages.AlbumItem.toIrideAlbumItem(
        artistName: String,
    ): AlbumItem = AlbumItem(
        browseId = id,
        playlistId = id,
        title = title,
        artists = artistName.takeIf { it.isNotBlank() }?.let { listOf(Artist(name = it, id = null)) },
        year = year,
        thumbnail = thumbnail.orEmpty(),
        explicit = false,
    )

    suspend fun fetchFallbackArtistPage(artistId: String, artistNameHint: String? = null): ArtistPage? = withContext(Dispatchers.IO) {
        val pageData = runCatching { InnerTubeEngine.artist(artistId) }.getOrNull()
        if (pageData != null && (pageData.topTracks.isNotEmpty() || pageData.albums.isNotEmpty() || pageData.singles.isNotEmpty())) {
            val resolvedArtistName = pageData.artist.title.ifBlank { artistNameHint ?: "Artist" }
            val sections = buildList {
                if (pageData.topTracks.isNotEmpty()) {
                    add(ArtistSection(title = "Songs", items = pageData.topTracks.map { it.toSongItem() }, moreEndpoint = null))
                }
                if (pageData.albums.isNotEmpty()) {
                    add(ArtistSection(title = "Albums", items = pageData.albums.map { it.toIrideAlbumItem(resolvedArtistName) }, moreEndpoint = null))
                }
                if (pageData.singles.isNotEmpty()) {
                    add(ArtistSection(title = "Singles", items = pageData.singles.map { it.toIrideAlbumItem(resolvedArtistName) }, moreEndpoint = null))
                }
                if (pageData.relatedArtists.isNotEmpty()) {
                    add(ArtistSection(title = "Fans might also like", items = pageData.relatedArtists.map { it.toArtistItem() }, moreEndpoint = null))
                }
            }
            return@withContext ArtistPage(
                artist = ArtistItem(
                    id = artistId,
                    title = resolvedArtistName,
                    thumbnail = pageData.artist.thumbnail,
                    shuffleEndpoint = null,
                    radioEndpoint = null,
                ),
                sections = sections,
                description = pageData.description,
                subscriberCountText = pageData.subscriberCountText,
                monthlyListenerCount = null,
            )
        }
        val query = artistNameHint?.takeIf { it.isNotBlank() } ?: return@withContext null
        val searched = runCatching { InnerTubeEngine.search(query) }.getOrNull() ?: return@withContext null
        if (searched.tracks.isEmpty() && searched.albums.isEmpty()) return@withContext null
        val sections = buildList {
            if (searched.tracks.isNotEmpty()) {
                add(ArtistSection(title = "Songs", items = searched.tracks.map { it.toSongItem() }, moreEndpoint = null))
            }
            if (searched.albums.isNotEmpty()) {
                add(ArtistSection(title = "Albums", items = searched.albums.map { it.toAlbumItem() }, moreEndpoint = null))
            }
        }
        val matchedArtist = searched.artists.firstOrNull { it.name.equals(query, ignoreCase = true) } ?: searched.artists.firstOrNull()
        ArtistPage(
            artist = ArtistItem(
                id = matchedArtist?.browseId ?: artistId,
                title = matchedArtist?.name ?: query,
                thumbnail = matchedArtist?.avatarUrl ?: searched.tracks.firstOrNull()?.thumbnail,
                shuffleEndpoint = null,
                radioEndpoint = null,
            ),
            sections = sections,
            description = null,
            subscriberCountText = null,
            monthlyListenerCount = null,
        )
    }

    fun rankSearchSuggestions(
        query: String,
        historyQueries: List<String>,
        remoteSuggestions: List<String>,
        limit: Int = 8,
    ): List<String> {
        val normalized = query.trim().lowercase(Locale.ROOT)
        val combined = LinkedHashSet<String>()
        historyQueries
            .filter { it.lowercase(Locale.ROOT).startsWith(normalized) }
            .forEach { combined.add(it) }
        remoteSuggestions.forEach { combined.add(it) }
        historyQueries
            .filter { it.lowercase(Locale.ROOT).contains(normalized) }
            .forEach { combined.add(it) }
        return combined.filterNot { it in historyQueries }.take(limit.coerceAtLeast(0))
    }

    suspend fun prewarmOnboardingCatalogs(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            InnerTubeEngine.attachContext(context.applicationContext)
            GenreProvider.init(context.applicationContext)
            coroutineScope {
                val exploreDeferred = async {
                    YouTube.explore().getOrNull() ?: fetchFallbackExplorePage()
                }
                val homeDeferred = async {
                    YouTube.home().getOrNull() ?: fetchFallbackHomePage()
                }
                exploreDeferred.await()?.let { page ->
                    if (HomeCache.explorePage == null) {
                        HomeCache.explorePage = page
                    }
                }
                homeDeferred.await()?.let { page ->
                    val songs = page.sections.flatMap { it.items }.filterIsInstance<SongItem>()
if (HomeCache.homePage == null) {
                        HomeCache.homePage = page
                    }
                    if (songs.isNotEmpty() && HomeCache.quickPicks.isNullOrEmpty()) {
                        HomeCache.quickPicks = songs.take(20).map { s ->
                            val meta = s.toMediaMetadata()
                            DbSong(
                                song = meta.toSongEntity(),
                                artists = s.artists.map { a -> DbArtistEntity(id = a.id ?: a.name, name = a.name) },
                            )
                        }
                    }
                }
            }
        }
    }
}
