package com.mikasa.music.db.entities

import com.mikasa.music.data.remote.ChartBackendPolicy
import com.mikasa.music.discovery.WelcomeGenre

enum class PlaylistCadence { DAILY, WEEKLY, MONTHLY }

enum class GeneratedPlaylist(val cadence: PlaylistCadence?) {
    ARTIST_RADIO(PlaylistCadence.DAILY),
    ARTIST_TOP_TRACKS(PlaylistCadence.DAILY),
    CHART(PlaylistCadence.DAILY),
    DISCOVER_WEEKLY(PlaylistCadence.WEEKLY),
    WEEKLY_MOST(PlaylistCadence.WEEKLY),
    MONTHLY_MOST(PlaylistCadence.MONTHLY),
    MY_TOP(null),
    WELCOME(null),
    GENRE_DISCOVERY(null);

    val isRecurring get() = cadence != null

    companion object {
        const val GENRE_DISCOVERY_ENABLED = false
        const val GENRE_DISCOVERY_PREFIX = "discovery_rap_it_"
        const val AUTO_BOOKMARKED_PLAYLISTS_ENABLED = false

        fun isVisible(id: String): Boolean = when (id) {
            PlaylistEntity.DISCOVER_WEEKLY_PLAYLIST_ID,
            PlaylistEntity.WEEKLY_MOST_PLAYLIST_ID,
            PlaylistEntity.MONTHLY_MOST_PLAYLIST_ID -> AUTO_BOOKMARKED_PLAYLISTS_ENABLED
            else -> GENRE_DISCOVERY_ENABLED || !id.startsWith(GENRE_DISCOVERY_PREFIX)
        }

        fun fromId(id: String): GeneratedPlaylist? = when {
            id == PlaylistEntity.DISCOVER_WEEKLY_PLAYLIST_ID -> DISCOVER_WEEKLY
            id == PlaylistEntity.WEEKLY_MOST_PLAYLIST_ID -> WEEKLY_MOST
            id == PlaylistEntity.MONTHLY_MOST_PLAYLIST_ID -> MONTHLY_MOST
            id.startsWith(ChartBackendPolicy.PLAYLIST_PREFIX) &&
                ChartBackendPolicy.supportsMarket(id.removePrefix(ChartBackendPolicy.PLAYLIST_PREFIX)) -> CHART
            id.startsWith(GENRE_DISCOVERY_PREFIX) -> GENRE_DISCOVERY
            WelcomeGenre.fromId(id) != null -> WELCOME
            id.startsWith("radio_UC") -> ARTIST_RADIO
            id.startsWith("top_UC") -> ARTIST_TOP_TRACKS
            id.startsWith("top_playlist/") && id.substringAfter('/').toIntOrNull() != null -> MY_TOP
            else -> null
        }
    }
}
