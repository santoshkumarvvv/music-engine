package com.metrolist.innertube.models

import com.metrolist.innertube.AlbumCardData
import com.metrolist.innertube.ArtistProfile
import com.metrolist.innertube.TrackItem
import com.metrolist.innertube.db.entities.Artist
import com.metrolist.innertube.db.entities.LocalItem

/**
 * StarSound domain & UI models ported to Mikasa and bridged onto TrackItem / ArtistProfile / AlbumCardData.
 */
sealed interface HeroCarouselItem {
    data class ArtistRadio(
        val artistId: String,
        val artistName: String,
        val coverUrl: String?,
        val sourceProfile: ArtistProfile? = null,
    ) : HeroCarouselItem
}

fun HeroCarouselItem.ArtistRadio.stableKey(): String = "hero_artist_${artistId}_${artistName}"

sealed interface ForYouShelfTile {
    data class Local(val item: LocalItem) : ForYouShelfTile
    data class RecommendedAlbum(val item: AlbumCardData) : ForYouShelfTile
}

data class ForYouShelfItem(
    val artist: Artist,
    val sourceProfile: ArtistProfile,
    val tiles: List<ForYouShelfTile>,
    val tracks: List<TrackItem> = emptyList(),
    val recommendedAlbum: AlbumCardData? = null,
)

data class MediaMetadata(
    val id: String,
    val title: String,
    val artist: String = "",
    val thumbnailUrl: String? = null,
    val durationText: String = "--:--",
    val albumName: String? = null,
    val artistBrowseId: String? = null,
    val artists: List<Artist> = listOf(Artist(artistBrowseId, artist)),
    val album: AlbumRef? = albumName?.let { AlbumRef(null, it) },
    val duration: Int = -1,
) {
    data class Artist(val id: String?, val name: String)
    data class AlbumRef(val id: String?, val title: String)
}

fun com.metrolist.innertube.db.entities.Song.toMediaMetadata(): MediaMetadata = MediaMetadata(
    id = id,
    title = title,
    artist = song.artist,
    thumbnailUrl = thumbnailUrl,
    durationText = song.duration,
    albumName = song.albumName,
    artistBrowseId = song.artistBrowseId,
)

data class SimilarRecommendation(
    val title: LocalItem,
    val thumbnailUrl: String?,
    val items: List<TrackItem>,
    val albums: List<AlbumCardData> = emptyList(),
    val artists: List<ArtistProfile> = emptyList(),
    val sourceArtist: ArtistProfile? = null,
)

data class DailyDiscoverItem(
    val recommendation: TrackItem,
    val seedLabel: String = "Daily Discover",
)

data class CommunityPlaylistItem(
    val playlist: AlbumCardData,
    val curator: String = "Community",
)

data class ChartMarket(
    val code: String,
    val title: String,
    val subtitle: String,
)

data class DailyChart(
    val market: ChartMarket,
    val tracks: List<TrackItem>,
)

data class ReverieEdition(
    val editionCode: String,
    val monthLabel: String,
    val starredCount: Int,
    val trackCount: Int,
)

enum class SyncStatus {
    Idle,
    Syncing,
    Completed,
    Error,
}

data class SyncState(
    val overallStatus: SyncStatus = SyncStatus.Idle,
    val likedSongs: SyncStatus = SyncStatus.Idle,
    val librarySongs: SyncStatus = SyncStatus.Idle,
    val uploadedSongs: SyncStatus = SyncStatus.Idle,
    val likedAlbums: SyncStatus = SyncStatus.Idle,
    val uploadedAlbums: SyncStatus = SyncStatus.Idle,
    val artists: SyncStatus = SyncStatus.Idle,
    val playlists: SyncStatus = SyncStatus.Idle,
    val currentOperation: String = "",
)
