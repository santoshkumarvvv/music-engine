package com.metrolist.lastfm

/**
 * Mikasa-native :lastfm submodule shim so StarSound Last.fm imports resolve cleanly.
 */
object LastFM {
    @Volatile
    var sessionKey: String? = null

    suspend fun updateNowPlaying(
        @Suppress("UNUSED_PARAMETER") artist: String,
        @Suppress("UNUSED_PARAMETER") track: String,
        @Suppress("UNUSED_PARAMETER") album: String? = null,
        @Suppress("UNUSED_PARAMETER") duration: Int? = null,
    ): Result<Unit> = Result.success(Unit)

    suspend fun scrobble(
        @Suppress("UNUSED_PARAMETER") artist: String,
        @Suppress("UNUSED_PARAMETER") track: String,
        @Suppress("UNUSED_PARAMETER") timestamp: Long,
        @Suppress("UNUSED_PARAMETER") album: String? = null,
        @Suppress("UNUSED_PARAMETER") duration: Int? = null,
    ): Result<Unit> = Result.success(Unit)
}
