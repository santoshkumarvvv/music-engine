package com.metrolist.innertube.data.remote

import android.util.Log
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistPageData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.discovery.HeroCarouselGenerator
import com.metrolist.innertube.discovery.MoodMixes
import com.metrolist.innertube.extractPrimaryArtistName
import com.metrolist.innertube.extensions.toArtist
import com.metrolist.innertube.extensions.toSong
import com.metrolist.innertube.models.ChartMarket
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.ForYouShelfTile
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.SimilarRecommendation
import com.metrolist.innertube.ui.screens.MikasaHomeState
import com.metrolist.innertube.upgradeThumbnailUrl
import com.metrolist.innertubex.pages.BrowseLink
import com.metrolist.innertubex.pages.SearchFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

data class HomeBridgeResult(
    val homeState: MikasaHomeState,
    val trackSections: List<List<TrackItem>>,
    val heroCarouselItems: List<HeroCarouselItem.ArtistRadio> = emptyList(),
    val forYouShelves: List<ForYouShelfItem> = emptyList(),
    val similarRecommendations: List<SimilarRecommendation> = emptyList(),
    val dailyDiscover: List<DailyDiscoverItem> = emptyList(),
    val communityPlaylists: List<CommunityPlaylistItem> = emptyList(),
    val moodMixes: List<AlbumCardData> = emptyList(),
    val accountPlaylists: List<AlbumCardData> = emptyList(),
)

/**
 * Full live data bridge between Mikasa's untouched InnerTubeEngine and MikasaHomeState /
 * HomeViewModel StateFlows. Fetches home feed, quick picks, hero carousel, mood mixes,
 * artist discographies for For-You & Similar shelves, and community playlists via
 * InnerTubeEngine's actual endpoints.
 */
object StarSoundRemoteBridge {
    private const val TAG = "StarSoundRemoteBridge"

    suspend fun fetchHomeFeed(
        chip: BrowseLink? = null,
        starredTracks: List<TrackItem> = emptyList(),
        previousChips: List<BrowseLink> = emptyList(),
    ): HomeBridgeResult = withContext(Dispatchers.IO) {
        coroutineScope {
            val tracksMap = linkedMapOf<String, TrackItem>()
            val artistsMap = linkedMapOf<String, ArtistProfile>()
            val albumsMap = linkedMapOf<String, AlbumCardData>()
            val trackSections = mutableListOf<List<TrackItem>>()

            // 1. Primary home feed or mood-chip feed via InnerTubeEngine.home() / InnerTubeEngine.search()
            val homePage: HomePage = if (chip != null && chip.params.isNullOrBlank()) {
                val moodSongsDeferred = async {
                    runCatching { InnerTubeEngine.search("${chip.title} hits music") }.getOrNull()
                }
                val moodPlaylistsDeferred = async {
                    runCatching {
                        InnerTubeEngine.search("${chip.title} mix playlist", filter = SearchFilter.COMMUNITY_PLAYLISTS)
                    }.getOrNull()
                }
                val moodRes = moodSongsDeferred.await()
                val moodPlRes = moodPlaylistsDeferred.await()

                moodRes?.tracks?.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                moodRes?.artists?.forEach { artistsMap.putIfAbsent(it.browseId ?: it.name.lowercase(), it) }
                moodRes?.albums?.forEach { albumsMap.putIfAbsent(it.id, it) }
                moodPlRes?.albums?.forEach { albumsMap.putIfAbsent(it.id, it) }
                if (moodRes != null && moodRes.tracks.isNotEmpty()) trackSections.add(moodRes.tracks)

                val moodSections = buildList {
                    if (moodRes != null && moodRes.tracks.isNotEmpty()) {
                        add(
                            HomeSectionData(
                                header = "${chip.title} Picks",
                                items = moodRes.items,
                                tracks = moodRes.tracks,
                                artists = emptyList(),
                                albums = emptyList(),
                            )
                        )
                    }
                    val combinedMoodAlbums = ((moodPlRes?.albums.orEmpty()) + (moodRes?.albums.orEmpty()))
                        .distinctBy { it.id }
                    if (combinedMoodAlbums.isNotEmpty()) {
                        add(
                            HomeSectionData(
                                header = "${chip.title} Mixes & Albums",
                                items = moodPlRes?.items.orEmpty(),
                                tracks = emptyList(),
                                artists = emptyList(),
                                albums = combinedMoodAlbums,
                            )
                        )
                    }
                }
                HomePage(
                    title = chip.title,
                    chips = previousChips,
                    sections = moodSections,
                    continuation = null,
                )
            } else {
                val page = InnerTubeEngine.home(params = chip?.params)
                page.sections.forEach { section ->
                    if (section.tracks.isNotEmpty()) trackSections.add(section.tracks)
                    section.tracks.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                    section.artists.forEach { artistsMap.putIfAbsent(it.browseId ?: it.name.lowercase(), it) }
                    section.albums.forEach { albumsMap.putIfAbsent(it.id, it) }
                }
                page
            }

            // 2. Parallel enrichment calls via InnerTubeEngine.search() for Community Playlists, Mood Mixes & Quick Picks floor
            val trendingFallbackDeferred = if (tracksMap.size < 12) {
                async {
                    runCatching {
                        InnerTubeEngine.search("trending top songs hits", filter = SearchFilter.SONGS)
                    }.getOrNull()
                }
            } else null

            val communityPlaylistsDeferred = async {
                runCatching {
                    val q = chip?.title?.let { "$it music playlist" } ?: "top music mix playlist"
                    InnerTubeEngine.search(q, filter = SearchFilter.COMMUNITY_PLAYLISTS)
                }.getOrNull()
            }

            val moodMixesDeferred = async {
                runCatching {
                    val moodQuery = chip?.title?.let { "$it mood mix" } ?: "chill focus workout mood mix"
                    InnerTubeEngine.search(moodQuery, filter = SearchFilter.COMMUNITY_PLAYLISTS)
                }.getOrNull()
            }

            trendingFallbackDeferred?.await()?.let { trending ->
                trending.tracks.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                trending.artists.forEach { artistsMap.putIfAbsent(it.browseId ?: it.name.lowercase(), it) }
                trending.albums.forEach { albumsMap.putIfAbsent(it.id, it) }
                if (trending.tracks.isNotEmpty()) trackSections.add(trending.tracks)
            }

            val communitySearch = communityPlaylistsDeferred.await()
            val moodMixSearch = moodMixesDeferred.await()
            communitySearch?.albums?.forEach { albumsMap.putIfAbsent(it.id, it) }
            moodMixSearch?.albums?.forEach { albumsMap.putIfAbsent(it.id, it) }

            val allTracks = tracksMap.values.toList()
            val baseArtists = if (artistsMap.isNotEmpty()) {
                artistsMap.values.toList()
            } else {
                deriveArtistsFromTracks(allTracks)
            }

            // 3. Enrich top featured artists via InnerTubeEngine.resolveArtistBrowseId() + InnerTubeEngine.artist()
            val artistPages: Map<String, ArtistPageData> = baseArtists
                .take(3)
                .map { artist ->
                    async {
                        val page = runCatching {
                            val browseId = artist.browseId?.takeIf { it.isNotBlank() }
                                ?: InnerTubeEngine.resolveArtistBrowseId(artist.name)
                            if (!browseId.isNullOrBlank()) InnerTubeEngine.artist(browseId) else null
                        }.getOrNull()
                        if (page != null) artist.name.lowercase() to page else null
                    }
                }
                .awaitAll()
                .filterNotNull()
                .toMap()

            // Merge real artist topTracks, albums & relatedArtists into unified maps
            artistPages.values.forEach { page ->
                page.topTracks.forEach { tracksMap.putIfAbsent(it.videoId, it) }
                page.relatedArtists.forEach { rel ->
                    artistsMap.putIfAbsent(rel.browseId ?: rel.name.lowercase(), rel)
                }
                page.albums.forEach { alb ->
                    albumsMap.putIfAbsent(
                        alb.id,
                        AlbumCardData(
                            id = alb.id,
                            title = alb.title.ifBlank { "Album" },
                            subtitle = page.artist.title,
                            artworkUrl = upgradeThumbnailUrl(alb.thumbnail),
                            isPlaylist = false,
                            year = alb.year,
                        ),
                    )
                }
            }

            val enrichedTracks = tracksMap.values.toList()
            val enrichedArtists = if (artistsMap.isNotEmpty()) {
                artistsMap.values.toList()
            } else {
                baseArtists
            }
            val enrichedAlbums = albumsMap.values.toList()

            // 4. Merge chips (live feed chips + StarSound default mood chips)
            val mergedChips = buildList {
                val seen = mutableSetOf<String>()
                homePage.chips.forEach { c ->
                    if (seen.add(c.title.lowercase())) add(c)
                }
                previousChips.forEach { c ->
                    if (seen.add(c.title.lowercase())) add(c)
                }
                MoodMixes.defaultChips.forEach { c ->
                    if (seen.add(c.title.lowercase())) add(c)
                }
            }

            // 5. Build Hero Carousel Items (HeroCarouselGenerator)
            val heroCarouselItems = HeroCarouselGenerator.generate(enrichedArtists, enrichedTracks, limit = 8)

            // 6. Build Mood Mixes (real playlist results from InnerTubeEngine first)
            val moodMixes = buildList {
                val seen = mutableSetOf<String>()
                moodMixSearch?.albums.orEmpty().forEach { alb ->
                    if (seen.add(alb.id)) add(alb)
                }
                enrichedAlbums.filter { it.isPlaylist }.forEach { alb ->
                    if (seen.add(alb.id)) add(alb)
                }
                enrichedAlbums.forEach { alb ->
                    if (seen.add(alb.id)) add(alb)
                }
            }.take(10)

            // 7. Build Community Playlists (real COMMUNITY_PLAYLISTS results)
            val communityPlaylists = buildList {
                val seen = mutableSetOf<String>()
                communitySearch?.albums.orEmpty().forEach { alb ->
                    if (seen.add(alb.id)) add(CommunityPlaylistItem(playlist = alb))
                }
                enrichedAlbums.filter { it.isPlaylist }.forEach { alb ->
                    if (seen.add(alb.id)) add(CommunityPlaylistItem(playlist = alb))
                }
            }.take(10)

            // 8. Build Daily Discover (distinct tracks from secondary feed sections & artist topTracks)
            val pickedIds = enrichedTracks.take(8).map { it.videoId }.toSet()
            val artistDiscoverTracks = artistPages.values.flatMap { it.topTracks }
            val discoverPool = (artistDiscoverTracks + enrichedTracks.filterNot { it.videoId in pickedIds })
                .ifEmpty { enrichedTracks.reversed() }
                .distinctBy { it.videoId }
                .take(16)
            val dailyDiscover = discoverPool.map { DailyDiscoverItem(recommendation = it) }

            // 9. Build For-You 2x2 Mosaic Shelves (backed by real ArtistPageData discography + tracks)
            val forYouShelves = heroCarouselItems.take(6).mapIndexed { artistIdx, hero ->
                val profile = hero.sourceProfile ?: ArtistProfile(hero.artistName, hero.coverUrl, browseId = hero.artistId)
                val artistPage = artistPages[profile.name.lowercase()]
                val realTopTracks = artistPage?.topTracks.orEmpty()
                val directTracks = enrichedTracks.filter { it.artist.contains(profile.name, ignoreCase = true) }
                val fallbackRotated = if (enrichedTracks.isNotEmpty()) {
                    val start = (artistIdx * 3) % enrichedTracks.size
                    enrichedTracks.drop(start) + enrichedTracks.take(start)
                } else emptyList()
                val matchingTracks = (realTopTracks + directTracks + fallbackRotated)
                    .distinctBy { it.videoId }
                    .take(3)

                val realAlbum = artistPage?.albums?.firstOrNull()?.let { alb ->
                    AlbumCardData(
                        id = alb.id,
                        title = alb.title.ifBlank { "Album" },
                        subtitle = profile.name,
                        artworkUrl = upgradeThumbnailUrl(alb.thumbnail),
                        isPlaylist = false,
                        year = alb.year,
                    )
                } ?: enrichedAlbums.getOrNull(artistIdx)

                val tiles = buildList<ForYouShelfTile> {
                    if (realAlbum != null) add(ForYouShelfTile.RecommendedAlbum(realAlbum))
                    matchingTracks.forEach { add(ForYouShelfTile.Local(it.toSong())) }
                }

                ForYouShelfItem(
                    artist = profile.toArtist(),
                    sourceProfile = profile,
                    tiles = tiles,
                    tracks = matchingTracks,
                    recommendedAlbum = realAlbum,
                )
            }

            // 10. Build Similar Recommendations (backed by real ArtistPageData.relatedArtists & albums)
            val similarRecommendations = buildList {
                artistPages.entries.forEach { (artistKey, page) ->
                    val matchedProfile = enrichedArtists.firstOrNull { it.name.equals(artistKey, ignoreCase = true) }
                        ?: ArtistProfile(
                            name = page.artist.title,
                            avatarUrl = upgradeThumbnailUrl(page.artist.thumbnail),
                            browseId = page.artist.id,
                        )
                    val relatedAlbums = (page.albums + page.singles).take(6).map { alb ->
                        AlbumCardData(
                            id = alb.id,
                            title = alb.title.ifBlank { "Release" },
                            subtitle = matchedProfile.name,
                            artworkUrl = upgradeThumbnailUrl(alb.thumbnail),
                            isPlaylist = false,
                            year = alb.year,
                        )
                    }
                    if (page.relatedArtists.isNotEmpty() || page.topTracks.isNotEmpty()) {
                        add(
                            SimilarRecommendation(
                                title = matchedProfile.toArtist(),
                                thumbnailUrl = matchedProfile.avatarUrl,
                                items = page.topTracks.take(12),
                                albums = relatedAlbums,
                                artists = page.relatedArtists.take(8),
                                sourceArtist = matchedProfile,
                            )
                        )
                    }
                }
                if (isEmpty() && heroCarouselItems.isNotEmpty()) {
                    heroCarouselItems.take(2).forEachIndexed { idx, hero ->
                        val profile = hero.sourceProfile ?: ArtistProfile(hero.artistName, hero.coverUrl, browseId = hero.artistId)
                        val slice = enrichedTracks
                            .filterNot { it.artist.equals(profile.name, ignoreCase = true) }
                            .ifEmpty { enrichedTracks }
                            .drop(idx * 4)
                            .take(12)
                        add(
                            SimilarRecommendation(
                                title = profile.toArtist(),
                                thumbnailUrl = profile.avatarUrl,
                                items = slice,
                                albums = enrichedAlbums.drop(idx * 3).take(6),
                                artists = enrichedArtists.filterNot { it.name.equals(profile.name, ignoreCase = true) }.take(6),
                                sourceArtist = profile,
                            )
                        )
                    }
                }
            }

            // 11. Build Account / Local Playlists (Mikasa is unauthenticated; uses Starred local collection)
            val accountPlaylists = buildList {
                if (starredTracks.isNotEmpty()) {
                    add(
                        AlbumCardData(
                            id = "LP_STARRED",
                            title = "Starred",
                            subtitle = "${starredTracks.size} tracks",
                            artworkUrl = starredTracks.firstOrNull()?.thumbnail,
                            isPlaylist = true,
                        )
                    )
                }
            }

            Log.d(
                TAG,
                "fetchHomeFeed(chip=${chip?.title}): tracks=${enrichedTracks.size}, artists=${enrichedArtists.size}, " +
                    "albums=${enrichedAlbums.size}, heroes=${heroCarouselItems.size}, forYou=${forYouShelves.size}, " +
                    "similar=${similarRecommendations.size}, discover=${dailyDiscover.size}, community=${communityPlaylists.size}",
            )

            HomeBridgeResult(
                homeState = MikasaHomeState(
                    isLoading = false,
                    isRefreshing = false,
                    error = null,
                    chips = mergedChips,
                    selectedChip = chip,
                    homePage = homePage,
                    allTracks = enrichedTracks,
                    allArtists = enrichedArtists,
                    allAlbums = enrichedAlbums,
                ),
                trackSections = trackSections,
                heroCarouselItems = heroCarouselItems,
                forYouShelves = forYouShelves,
                similarRecommendations = similarRecommendations,
                dailyDiscover = dailyDiscover,
                communityPlaylists = communityPlaylists,
                moodMixes = moodMixes,
                accountPlaylists = accountPlaylists,
            )
        }
    }

    private fun deriveArtistsFromTracks(tracks: List<TrackItem>): List<ArtistProfile> {
        val map = linkedMapOf<String, ArtistProfile>()
        var idx = 0
        tracks.forEach { track ->
            val name = extractPrimaryArtistName(track.artist)
            if (name != "YouTube Music" && !map.containsKey(name.lowercase())) {
                map[name.lowercase()] = ArtistProfile(
                    name = name,
                    avatarUrl = track.thumbnail,
                    shapeType = idx % 3,
                    browseId = track.artistBrowseId,
                )
                idx++
            }
        }
        return map.values.take(14)
    }
}

object HomeFeedRepository {
    suspend fun loadCollectionTracks(album: AlbumCardData): List<TrackItem> =
        withContext(Dispatchers.IO) {
            val id = album.id
            val fetched = when {
                id.startsWith("mix_") || id.startsWith("community_pl_") || id.startsWith("lib_album_") -> emptyList()
                id.startsWith("MPRE") -> runCatching { InnerTubeEngine.albumTracks(id) }.getOrDefault(emptyList())
                id.startsWith("VL") || id.startsWith("PL") || id.startsWith("RD") || album.isPlaylist -> {
                    runCatching { InnerTubeEngine.playlistTracks(id) }.getOrDefault(emptyList())
                }
                else -> runCatching { InnerTubeEngine.browseTracks(id) }.getOrDefault(emptyList())
            }
            if (fetched.isNotEmpty()) {
                fetched
            } else {
                try {
                    InnerTubeEngine.search("${album.title} ${album.subtitle.orEmpty()}").tracks.take(15)
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    emptyList()
                }
            }
        }
}

object ChartDirectoryRepository {
    suspend fun fetchDailyCharts(fallbackTracks: List<TrackItem>): List<DailyChart> =
        withContext(Dispatchers.IO) {
            val liveChartTracks = runCatching {
                InnerTubeEngine.search("Top 100 global songs chart", filter = SearchFilter.SONGS).tracks
            }.getOrDefault(emptyList())
            val pool = (liveChartTracks + fallbackTracks).distinctBy { it.videoId }
            buildDailyCharts(pool)
        }

    fun buildDailyCharts(tracks: List<TrackItem>): List<DailyChart> {
        if (tracks.isEmpty()) return emptyList()
        return listOf(
            DailyChart(
                market = ChartMarket("global", "Top 100 · Global", "${tracks.size} tracks"),
                tracks = tracks.take(12),
            ),
            DailyChart(
                market = ChartMarket("new_releases", "New Releases", "Fresh drops"),
                tracks = tracks.drop(4).ifEmpty { tracks }.take(12),
            ),
            DailyChart(
                market = ChartMarket("trending", "Trending Now", "In rotation"),
                tracks = tracks.reversed().take(12),
            ),
            DailyChart(
                market = ChartMarket("mikasa_daily", "Mikasa Daily", "Curated chart"),
                tracks = tracks.shuffled(kotlin.random.Random(36)).take(12),
            ),
        )
    }
}
