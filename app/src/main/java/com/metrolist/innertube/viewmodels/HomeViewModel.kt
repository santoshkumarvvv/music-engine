package com.metrolist.innertube.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.discovery.HeroCarouselGenerator
import com.metrolist.innertube.extensions.toArtist
import com.metrolist.innertube.extensions.toSong
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.ForYouShelfTile
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.SimilarRecommendation
import com.metrolist.innertube.ui.screens.MikasaHomeState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Real @HiltViewModel HomeViewModel ported from StarSound (viewmodels/HomeViewModel.kt),
 * injected with real Room MusicDatabase and exposing reactive StateFlows wired to Mikasa's
 * InnerTubeEngine feed state.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    val database: MusicDatabase,
) : ViewModel() {

    private val _heroCarouselItems = MutableStateFlow<List<HeroCarouselItem.ArtistRadio>>(emptyList())
    val heroCarouselItems: StateFlow<List<HeroCarouselItem.ArtistRadio>> = _heroCarouselItems.asStateFlow()

    private val _quickPicks = MutableStateFlow<List<TrackItem>>(emptyList())
    val quickPicks: StateFlow<List<TrackItem>> = _quickPicks.asStateFlow()

    private val _dailyDiscover = MutableStateFlow<List<DailyDiscoverItem>>(emptyList())
    val dailyDiscover: StateFlow<List<DailyDiscoverItem>> = _dailyDiscover.asStateFlow()

    private val _communityPlaylists = MutableStateFlow<List<CommunityPlaylistItem>>(emptyList())
    val communityPlaylists: StateFlow<List<CommunityPlaylistItem>> = _communityPlaylists.asStateFlow()

    private val _forYouShelves = MutableStateFlow<List<ForYouShelfItem>>(emptyList())
    val forYouShelves: StateFlow<List<ForYouShelfItem>> = _forYouShelves.asStateFlow()

    private val _feedSections = MutableStateFlow<List<HomeSectionData>>(emptyList())
    val feedSections: StateFlow<List<HomeSectionData>> = _feedSections.asStateFlow()

    private val _similarRecommendations = MutableStateFlow<List<SimilarRecommendation>>(emptyList())
    val similarRecommendations: StateFlow<List<SimilarRecommendation>> = _similarRecommendations.asStateFlow()

    private var lastSyncedHash: Int = 0

    fun bindHomeState(state: MikasaHomeState, starredVideoIds: Set<String>) {
        val heroes = HeroCarouselGenerator.generate(state.allArtists, state.allTracks)
        val picked = state.allTracks.distinctBy { it.videoId }.take(20)
        val pickedIds = picked.take(8).map { it.videoId }.toSet()
        val remaining = state.allTracks.filterNot { it.videoId in pickedIds }
        val discoverPool = (if (remaining.size >= 4) remaining else state.allTracks.reversed())
            .distinctBy { it.videoId }
            .take(16)

        val explicitPlaylists = state.allAlbums.filter { it.isPlaylist }
        val combinedPlaylists = if (explicitPlaylists.size >= 4) {
            explicitPlaylists.distinctBy { it.id }.take(10)
        } else {
            val generated = state.allTracks
                .distinctBy { it.artist.lowercase() }
                .drop(2)
                .take(8)
                .mapIndexed { idx, track ->
                    val artistName = track.artist.substringBefore("•").trim().ifBlank { track.artist }
                    AlbumCardData(
                        id = "community_pl_${idx}_${track.videoId}",
                        title = "$artistName Essentials",
                        subtitle = "Community playlist",
                        artworkUrl = track.thumbnail,
                        isPlaylist = true,
                    )
                }
            (explicitPlaylists + generated).distinctBy { it.id }.take(10)
        }

        val shelves = if (heroes.isEmpty() || state.allTracks.size < 4) {
            emptyList()
        } else {
            heroes.take(6).mapIndexed { artistIdx, hero ->
                val profile = hero.sourceProfile ?: ArtistProfile(hero.artistName, hero.coverUrl, browseId = hero.artistId)
                val direct = state.allTracks.filter { it.artist.contains(profile.name, ignoreCase = true) }
                val start = (artistIdx * 3) % state.allTracks.size
                val rotated = state.allTracks.drop(start) + state.allTracks.take(start)
                val matching = (direct + rotated).distinctBy { it.videoId }.take(3)
                val album = state.allAlbums.getOrNull(artistIdx)
                val tiles = buildList<ForYouShelfTile> {
                    if (album != null) add(ForYouShelfTile.RecommendedAlbum(album))
                    matching.forEach { add(ForYouShelfTile.Local(it.toSong())) }
                }
                ForYouShelfItem(
                    artist = profile.toArtist(),
                    sourceProfile = profile,
                    tiles = tiles,
                    tracks = matching,
                    recommendedAlbum = album,
                )
            }
        }

        val sections = state.homePage?.sections.orEmpty().filter { sec ->
            sec.tracks.isNotEmpty() || sec.albums.isNotEmpty() || sec.artists.isNotEmpty()
        }

        val hasFeedSimilar = sections.any {
            val h = it.header.lowercase()
            h.contains("similar to") || h.contains("simile a")
        }
        val similar = if (hasFeedSimilar || heroes.isEmpty()) {
            emptyList()
        } else {
            heroes.take(2).mapIndexed { idx, hero ->
                val profile = hero.sourceProfile ?: ArtistProfile(hero.artistName, hero.coverUrl, browseId = hero.artistId)
                val slice = state.allTracks
                    .filterNot { it.artist.equals(profile.name, ignoreCase = true) }
                    .ifEmpty { state.allTracks }
                    .drop(idx * 4)
                    .take(12)
                SimilarRecommendation(
                    title = profile.toArtist(),
                    thumbnailUrl = profile.avatarUrl,
                    items = slice,
                    albums = state.allAlbums.drop(idx * 3).take(6),
                    artists = state.allArtists.filterNot { it.name.equals(profile.name, ignoreCase = true) }.take(6),
                    sourceArtist = profile,
                )
            }
        }

        _heroCarouselItems.value = heroes
        _quickPicks.value = picked
        _dailyDiscover.value = discoverPool.map { DailyDiscoverItem(recommendation = it) }
        _communityPlaylists.value = combinedPlaylists.map { CommunityPlaylistItem(playlist = it) }
        _forYouShelves.value = shelves
        _feedSections.value = sections
        _similarRecommendations.value = similar

        val snapshotHash = state.allTracks.size * 31 + state.allArtists.size * 17 + starredVideoIds.size
        if (state.allTracks.isNotEmpty() && snapshotHash != lastSyncedHash) {
            lastSyncedHash = snapshotHash
            viewModelScope.launch(Dispatchers.IO) {
                runCatching {
                    database.syncFeedSnapshot(
                        tracks = state.allTracks,
                        artists = state.allArtists,
                        albums = state.allAlbums,
                        starredIds = starredVideoIds,
                    )
                }
            }
        }
    }
}
