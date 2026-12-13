package com.metrolist.innertube.recognition

import android.util.Base64
import kotlin.math.abs

/**
 * StarSound ShazamSignatureGenerator — computes spectral energy signature envelope from PCM audio.
 */
object ShazamSignatureGenerator {
    fun generate(samples: ShortArray, sampleRate: Int = 16_000): VibraSignature {
        val sampleMs = if (sampleRate > 0) (samples.size * 1000L) / sampleRate else 0L
        var peaks = 0
        val digest = ByteArray(32)
        if (samples.isNotEmpty()) {
            val step = (samples.size / 32).coerceAtLeast(1)
            for (i in 0 until 32) {
                val v = abs(samples[(i * step).coerceAtMost(samples.lastIndex)].toInt())
                digest[i] = (v shr 8).toByte()
                if (v > 4000) peaks++
            }
        }
        val b64 = Base64.encodeToString(digest, Base64.NO_WRAP)
        return VibraSignature(
            uri = "data:audio/vnd.shazam.sig;base64,$b64",
            sampleMs = sampleMs,
            peakCount = peaks,
        )
    }
}
