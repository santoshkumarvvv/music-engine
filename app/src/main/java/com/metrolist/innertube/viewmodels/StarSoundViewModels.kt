package com.metrolist.innertube.viewmodels

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomeSectionData
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.data.remote.ChartDirectoryRepository
import com.metrolist.innertube.extensions.toArtist
import com.metrolist.innertube.extensions.toSong
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyChart
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.ForYouShelfTile
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.ReverieEdition
import com.metrolist.innertube.models.SimilarRecommendation
import com.metrolist.innertube.ui.screens.MikasaHomeState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * StarSound ViewModel layer ported as Hilt-free deterministic state projectors backed by
 * Mikasa's MikasaHomeState & MusicPlayerController (zero Hilt / Room Gradle changes needed).
 */
object HomeViewModel {
    fun heroCarouselItems(state: MikasaHomeState): List<HeroCarouselItem.ArtistRadio> {
        val profiles = if (state.allArtists.isNotEmpty()) {
            state.allArtists.take(8)
        } else {
            state.allTracks
                .distinctBy { it.artist.lowercase() }
                .take(6)
                .map { track ->
                    ArtistProfile(
                        name = track.artist.substringBefore("•").trim().ifBlank { track.artist },
                        avatarUrl = track.thumbnail,
                        browseId = track.artistBrowseId,
                    )
                }
        }
        return profiles.mapIndexed { idx, profile ->
            HeroCarouselItem.ArtistRadio(
                artistId = profile.browseId ?: "artist_${idx}_${profile.name.lowercase()}",
                artistName = profile.name,
                coverUrl = profile.avatarUrl,
                sourceProfile = profile,
            )
        }
    }

    fun quickPicks(state: MikasaHomeState): List<TrackItem> =
        state.allTracks.distinctBy { it.videoId }.take(20)

    fun dailyDiscover(state: MikasaHomeState, picked: List<TrackItem>): List<DailyDiscoverItem> {
        val pickedIds = picked.take(8).map { it.videoId }.toSet()
        val remaining = state.allTracks.filterNot { it.videoId in pickedIds }
        val pool = (if (remaining.size >= 4) remaining else state.allTracks.reversed())
            .distinctBy { it.videoId }
            .take(16)
        return pool.map { DailyDiscoverItem(recommendation = it) }
    }

    fun communityPlaylists(state: MikasaHomeState): List<CommunityPlaylistItem> {
        val explicit = state.allAlbums.filter { it.isPlaylist }
        val combined = if (explicit.size >= 4) {
            explicit.distinctBy { it.id }.take(10)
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
            (explicit + generated).distinctBy { it.id }.take(10)
        }
        return combined.map { CommunityPlaylistItem(playlist = it) }
    }

    fun forYouShelves(state: MikasaHomeState, heroes: List<HeroCarouselItem.ArtistRadio>): List<ForYouShelfItem> {
        if (heroes.isEmpty() || state.allTracks.size < 4) return emptyList()
        return heroes.take(6).mapIndexed { artistIdx, hero ->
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

    fun similarRecommendations(
        state: MikasaHomeState,
        heroes: List<HeroCarouselItem.ArtistRadio>,
        feedSections: List<HomeSectionData>,
    ): List<SimilarRecommendation> {
        val hasFeedSimilar = feedSections.any {
            val h = it.header.lowercase()
            h.contains("similar to") || h.contains("simile a")
        }
        if (hasFeedSimilar || heroes.isEmpty()) return emptyList()
        return heroes.take(2).mapIndexed { idx, hero ->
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
}

object ChartDirectoryViewModel {
    fun charts(state: MikasaHomeState): List<DailyChart> =
        ChartDirectoryRepository.buildDailyCharts(state.allTracks)
}

object MonthlyReverieViewModel {
    fun currentEdition(starredCount: Int, trackCount: Int): ReverieEdition {
        val calendar = Calendar.getInstance()
        val code = SimpleDateFormat("MM.yyyy", Locale.US).format(calendar.time)
        val label = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
        return ReverieEdition(
            editionCode = code,
            monthLabel = label,
            starredCount = starredCount,
            trackCount = trackCount,
        )
    }
}
