package com.mikasa.music.constants

enum class PlayerWheelAction(val preferenceValue: String) {
    RADIO("radio"),
    SHUFFLE("shuffle"),
    REPEAT("repeat");

    companion object {
        fun fromPreferenceValue(value: String): PlayerWheelAction =
            entries.firstOrNull { it.preferenceValue == value } ?: RADIO
    }
}

enum class FavoriteSource { MIKASA, YOUTUBE_MUSIC, SPOTIFY }

enum class FavoriteSourcePriority(val spotifyFirst: Boolean, localIndex: Int) {
    AUTOMATIC(true, 0),
    YOUTUBE_MUSIC(false, 0),
    SPOTIFY(true, 0),
    YOUTUBE_MIKASA_SPOTIFY(false, 1),
    SPOTIFY_MIKASA_YOUTUBE(true, 1),
    YOUTUBE_SPOTIFY_MIKASA(false, 2),
    SPOTIFY_YOUTUBE_MIKASA(true, 2);

    val sources = buildList {
        add(if (spotifyFirst) FavoriteSource.SPOTIFY else FavoriteSource.YOUTUBE_MUSIC)
        add(if (spotifyFirst) FavoriteSource.YOUTUBE_MUSIC else FavoriteSource.SPOTIFY)
        add(localIndex, FavoriteSource.MIKASA)
    }

    companion object {
        fun fromOrder(order: List<FavoriteSource>) = entries.first { it != AUTOMATIC && it.sources == order }
    }
}
