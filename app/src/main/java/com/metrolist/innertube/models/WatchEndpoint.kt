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
    val id: String,
    val title: String,
    val artists: List<Artist>,
    val album: Album? = null,
    val duration: Int? = null,
    val thumbnail: String = "",
    val explicit: Boolean = false,
    val isEpisode: Boolean = false,
    val musicVideoType: String? = null,
)

data class SearchPageResult(
    val items: List<SongItem>,
)
