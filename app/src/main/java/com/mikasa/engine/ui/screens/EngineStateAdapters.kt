package com.mikasa.engine.ui.screens

import com.mikasa.engine.AlbumCardData
import com.mikasa.engine.ArtistProfile
import com.mikasa.engine.HomePage
import com.mikasa.engine.TrackItem
import com.mikasa.engine.discovery.MoodMixes
import com.mikasa.engine.models.CommunityPlaylistItem
import com.mikasa.engine.models.DailyDiscoverItem
import com.mikasa.engine.models.ForYouShelfItem
import com.mikasa.engine.models.HeroCarouselItem
import com.mikasa.engine.models.SimilarRecommendation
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
