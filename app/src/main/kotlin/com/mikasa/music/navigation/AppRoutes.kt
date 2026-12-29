/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.mikasa.music.navigation

import android.net.Uri

/**
 * Canonical route contract adapted from Mikasa shared domain logic/navigation/AppRoutes
 * covering both primary UI routes (com.mikasa.music.ui.screens) and all 14
 * engine UI routes (com.mikasa.engine.ui.screens).
 */
object AppRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val SEARCH = "search_input"
    const val LIBRARY = "library"
    const val ACCOUNT = "account"
    const val ONBOARDING = "onboarding"
    const val SETTINGS_HUB = "settings_hub"
    const val HISTORY = "history"
    const val STATS = "stats"
    const val WRAPPED = "wrapped"
    const val MOOD_AND_GENRES = "mood_and_genres"
    const val RECOGNITION = "recognition"

    const val ENGINE_ALBUM = "engine_album/{albumId}?title={title}&subtitle={subtitle}&artwork={artwork}"
    const val ENGINE_ARTIST = "engine_artist/{artistId}?name={name}&avatar={avatar}"
    const val ENGINE_BROWSE = "engine_browse/{browseId}?title={title}"
    const val ENGINE_HISTORY = "engine_history"
    const val ENGINE_LOCAL_PLAYLIST = "engine_local_playlist?title={title}"
    const val ENGINE_ONLINE_PLAYLIST = "engine_online_playlist/{playlistId}?title={title}&subtitle={subtitle}&artwork={artwork}"
    const val ENGINE_MOOD_AND_GENRES = "engine_mood_and_genres"
    const val ENGINE_RECOGNITION = "engine_recognition"
    const val ENGINE_STATS = "engine_stats"
    const val ENGINE_WRAPPED = "engine_wrapped"
    const val ENGINE_PLAYER = "engine_player"
    const val ENGINE_SETTINGS = "engine_settings"
    const val ENGINE_DAILY_CHARTS = "engine_daily_charts"
    const val ENGINE_TOP_PLAYLIST = "engine_top_playlist?title={title}"
    const val ENGINE_LOCAL_SEARCH = "engine_local_search?query={query}"

    fun artist(artistId: String): String = "artist/$artistId"
    fun album(albumId: String): String = "album/$albumId"
    fun onlinePlaylist(playlistId: String): String = "online_playlist/$playlistId"
    fun localPlaylist(playlistId: String): String = "local_playlist/$playlistId"
    fun browse(browseId: String): String = "browse/$browseId"
    fun onlineSearch(query: String): String = "search/${Uri.encode(query)}"

    fun engineAlbum(albumId: String, title: String = "", subtitle: String = "", artworkUrl: String = ""): String =
        "engine_album/${Uri.encode(albumId)}?title=${Uri.encode(title)}&subtitle=${Uri.encode(subtitle)}&artwork=${Uri.encode(artworkUrl)}"

    fun engineArtist(artistId: String, name: String = "", avatarUrl: String = ""): String =
        "engine_artist/${Uri.encode(artistId)}?name=${Uri.encode(name)}&avatar=${Uri.encode(avatarUrl)}"

    fun engineBrowse(browseId: String, title: String = "Browse"): String =
        "engine_browse/${Uri.encode(browseId)}?title=${Uri.encode(title)}"

    fun engineOnlinePlaylist(playlistId: String, title: String = "", subtitle: String = "", artworkUrl: String = ""): String =
        "engine_online_playlist/${Uri.encode(playlistId)}?title=${Uri.encode(title)}&subtitle=${Uri.encode(subtitle)}&artwork=${Uri.encode(artworkUrl)}"
}
