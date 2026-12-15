package com.metrolist.innertube.ui.screens

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.HomePage
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.discovery.MoodMixes
import com.metrolist.innertube.models.CommunityPlaylistItem
import com.metrolist.innertube.models.DailyDiscoverItem
import com.metrolist.innertube.models.ForYouShelfItem
import com.metrolist.innertube.models.HeroCarouselItem
import com.metrolist.innertube.models.SimilarRecommendation
import com.metrolist.innertubex.pages.BrowseLink

val DEFAULT_MIKASA_MOOD_CHIPS: List<BrowseLink> = MoodMixes.defaultChips

data class MikasaHomeState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val chips: List<BrowseLink> = DEFAULT_MIKASA_MOOD_CHIPS,
    val selectedChip: BrowseLink? = null,
    val homePage: HomePage? = null,
    val allTracks: List<TrackItem> = emptyList(),
    val allArtists: List<ArtistProfile> = emptyList(),
    val allAlbums: List<AlbumCardData> = emptyList(),
    val heroCarouselItems: List<HeroCarouselItem.ArtistRadio> = emptyList(),
    val forYouShelves: List<ForYouShelfItem> = emptyList(),
    val similarRecommendations: List<SimilarRecommendation> = emptyList(),
    val dailyDiscover: List<DailyDiscoverItem> = emptyList(),
    val communityPlaylists: List<CommunityPlaylistItem> = emptyList(),
    val moodMixes: List<AlbumCardData> = emptyList(),
    val accountPlaylists: List<AlbumCardData> = emptyList(),
)

enum class MikasaLibraryFilter(val label: String) {
    STARRED("Starred"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PLAYLISTS("Playlists"),
    ALL_TRACKS("All"),
}
