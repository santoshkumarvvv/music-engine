package com.mikasa.music.navigation

import android.net.Uri


object AppRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val SEARCH = "search_input"
    const val LIBRARY = "library"
    const val ACCOUNT = "account"
    const val ONBOARDING = "onboarding"
    const val SETTINGS = "settings"
    const val SETTINGS_HUB = "settings_hub"
    const val SETTINGS_MY_ACCOUNT = "settings/my_account"
    const val SETTINGS_INTERFACE = "settings/interface"
    const val SETTINGS_CONTENT = "settings/content"
    const val SETTINGS_AI = "settings/ai"
    const val SETTINGS_PLAYER = "settings/player"
    const val SETTINGS_STORAGE = "settings/storage"
    const val SETTINGS_PRIVACY = "settings/privacy"
    const val SETTINGS_BACKUP_RESTORE = "settings/backup_restore"
    const val SETTINGS_INTEGRATIONS = "settings/integrations"
    const val SETTINGS_EQUALIZER = "settings/equalizer"
    const val SETTINGS_ANDROID_AUTO = "settings/android_auto"
    const val SETTINGS_UPDATER = "settings/updater"
    const val SETTINGS_ABOUT = "settings/about"
    const val SETTINGS_PROFILE_PHOTO = "settings/profile_photo"
    const val SETTINGS_CONTENT_DESIGN_TEST = "settings/content/design-test"
    const val SETTINGS_CONTENT_ROMANIZATION = "settings/content/romanization"
    const val SETTINGS_INTEGRATIONS_DISCORD = "settings/integrations/discord"
    const val SETTINGS_INTEGRATIONS_LASTFM = "settings/integrations/lastfm"
    const val SETTINGS_INTEGRATIONS_LISTEN_TOGETHER = "settings/integrations/listen_together"
    const val SETTINGS_DISCORD_LOGIN = "settings/discord/login"
    const val LOGIN = "login"
    const val MUSIC_IMPORT = "music_import"
    const val APPLE_MUSIC_IMPORT = "apple_music_import"
    const val SPOTIFY_IMPORT = "spotify_import"
    const val DAILY_CHARTS = "daily_charts"
    const val LISTEN_TOGETHER_FROM_TOPBAR = "listen_together_from_topbar"
    const val RECOGNITION_HISTORY = "recognition_history"
    const val LIBRARY_PLAYLISTS = "library_playlists"
    const val LIBRARY_SONGS = "library_songs"
    const val LIBRARY_SONGS_LOCAL = "library_songs_local"
    const val LIBRARY_ALBUMS = "library_albums"
    const val LIBRARY_ARTISTS = "library_artists"
    const val LIBRARY_PLAYLISTS_OFFLINE = "library_playlists_offline"
    const val LIBRARY_SONGS_OFFLINE = "library_songs_offline"
    const val LIBRARY_ALBUMS_OFFLINE = "library_albums_offline"
    const val LIBRARY_ARTISTS_OFFLINE = "library_artists_offline"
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
    const val ENGINE_PLAYER = "engine_player"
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

    fun belongsToSettings(route: String?): Boolean {
        if (route.isNullOrBlank()) return false
        return route == SETTINGS ||
            route == SETTINGS_HUB ||
            route.startsWith("settings/") ||
            route.startsWith("settings_hub")
    }
}
