package com.mikasa.music.utils.spotify.account

data class FavoriteSyncTargets(
    val youtube: Boolean,
    val spotify: Boolean,
)

object FavoriteSyncPolicy {
    /** New Mikasa favorites fan out to connected services; imported favorites stay with their source. */
    fun targets(
        liked: Boolean,
        youtubeConnected: Boolean,
        spotifyConnected: Boolean,
        inYouTube: Boolean,
        inSpotify: Boolean,
        hasImportedOrigin: Boolean = inYouTube || inSpotify,
    ): FavoriteSyncTargets {
        val newMikasaFavorite = liked && !hasImportedOrigin && !inYouTube && !inSpotify
        return FavoriteSyncTargets(
            youtube = youtubeConnected && (inYouTube || newMikasaFavorite),
            spotify = spotifyConnected && (inSpotify || newMikasaFavorite),
        )
    }
}
