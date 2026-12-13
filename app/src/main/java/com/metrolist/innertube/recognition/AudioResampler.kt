package com.metrolist.innertube.recognition

/**
 * StarSound AudioResampler — linear PCM resampler for audio fingerprinting.
 */
object AudioResampler {
    fun resampleMono16(input: ShortArray, srcRate: Int, dstRate: Int): ShortArray {
        if (input.isEmpty() || srcRate <= 0 || dstRate <= 0 || srcRate == dstRate) return input
        val outLength = ((input.size.toLong() * dstRate) / srcRate).toInt().coerceAtLeast(1)
        val out = ShortArray(outLength)
        val ratio = srcRate.toDouble() / dstRate.toDouble()
        for (i in 0 until outLength) {
            val srcPos = i * ratio
            val idx = srcPos.toInt().coerceIn(0, input.lastIndex)
            val next = (idx + 1).coerceAtMost(input.lastIndex)
            val frac = srcPos - idx
            out[i] = ((input[idx] * (1.0 - frac)) + (input[next] * frac)).toInt().toShort()
        }
        return out
    }
}
