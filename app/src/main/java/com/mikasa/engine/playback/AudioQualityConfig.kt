package com.mikasa.engine.playback

/**
 * Mikasa AudioQualityConfig & CrossfadePolicy descriptors matching Mikasa's dual-ExoPlayer engine.
 */
enum class AudioQualityPreference {
    AUTO,
    HIGH,
    LOW,
}

data class CrossfadePolicy(
    val enabled: Boolean = true,
    val durationMs: Long = 3_000L,
    val minTrackDurationMs: Long = 8_000L,
)
