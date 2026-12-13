package com.metrolist.innertube.models

import kotlinx.serialization.Serializable

data class WatchEndpoint(
    val videoId: String,
    val playlistId: String? = null,
) {
    class WatchEndpointMusicSupportedConfigs {
        class WatchEndpointMusicConfig {
            companion object {
                const val MUSIC_VIDEO_TYPE_ATV = "MUSIC_VIDEO_TYPE_ATV"
            }
        }
    }
}

@Serializable
sealed class YTItem {
    abstract val id: String
    abstract val title: String
    abstract val thumbnail: String?
    abstract val explicit: Boolean
}

@Serializable
data class Artist(
    val name: String,
    val id: String? = null,
)

@Serializable
data class Album(
    val name: String,
    val id: String = "",
)

@Serializable
data class SongItem(
    override val id: String,
    override val title: String,
    val artists: List<Artist>,
    val album: Album? = null,
    val duration: Int? = null,
    override val thumbnail: String = "",
    override val explicit: Boolean = false,
    val isEpisode: Boolean = false,
    val musicVideoType: String? = null,
) : YTItem()

@Serializable
data class AlbumItem(
    val browseId: String,
    val playlistId: String = "",
    override val id: String = browseId,
    override val title: String,
    val artists: List<Artist>? = null,
    val year: Int? = null,
    override val thumbnail: String = "",
    override val explicit: Boolean = false,
    val albumType: String? = null,
) : YTItem()

@Serializable
data class ArtistItem(
    override val id: String,
    override val title: String,
    override val thumbnail: String? = null,
    override val explicit: Boolean = false,
    val isProfile: Boolean = false,
) : YTItem()

@Serializable
data class PlaylistItem(
    override val id: String,
    override val title: String,
    val author: Artist? = null,
    val songCountText: String? = null,
    override val thumbnail: String? = null,
    override val explicit: Boolean = false,
    val isPodcast: Boolean = false,
) : YTItem()

data class SearchPageResult(
    val items: List<YTItem>,
)
