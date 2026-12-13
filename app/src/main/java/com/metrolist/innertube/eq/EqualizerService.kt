package com.metrolist.innertube.eq

import android.media.audiofx.Equalizer

/**
 * StarSound EqualizerService wrapping Android's native AudioEffect Equalizer cleanly.
 */
object EqualizerService {
    private var equalizer: Equalizer? = null

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        try {
            equalizer?.release()
            equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
        } catch (_: Exception) {
        }
    }

    fun applyBands(enabled: Boolean, bands: List<EqBand>) {
        val eq = equalizer ?: return
        try {
            eq.enabled = enabled
            val count = eq.numberOfBands.toInt()
            for (i in 0 until minOf(count, bands.size)) {
                val mb = (bands[i].gainDb * 100f).toInt().coerceIn(
                    eq.bandLevelRange[0].toInt(),
                    eq.bandLevelRange[1].toInt(),
                )
                eq.setBandLevel(i.toShort(), mb.toShort())
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }
        equalizer = null
    }
}
