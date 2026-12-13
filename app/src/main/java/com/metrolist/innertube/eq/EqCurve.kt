package com.metrolist.innertube.eq

import kotlin.math.exp
import kotlin.math.ln

data class EqBand(
    val frequencyHz: Int,
    val label: String,
    val gainDb: Float = 0f,
)

data class EqPreset(
    val name: String,
    val gainsDb: List<Float>,
)

/**
 * StarSound EqCurve — smooth Gaussian log-frequency response curve evaluation for Parametric/Graphic EQ.
 */
object EqCurve {
    val defaultBands: List<EqBand> = listOf(
        EqBand(60, "60Hz", 0f),
        EqBand(230, "230Hz", 0f),
        EqBand(910, "910Hz", 0f),
        EqBand(3600, "3.6k", 0f),
        EqBand(14000, "14k", 0f),
    )

    val presets: List<EqPreset> = listOf(
        EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f)),
        EqPreset("Bass Boost", listOf(5.5f, 3.5f, 0.5f, 0f, 1f)),
        EqPreset("Vocal", listOf(-1f, 1.5f, 4.5f, 3f, 0.5f)),
        EqPreset("Crimson Club", listOf(6f, 2.5f, -1f, 3f, 5f)),
        EqPreset("Acoustic", listOf(2f, 1f, 2.5f, 2f, 3f)),
    )

    fun evaluateDb(freqHz: Float, bands: List<EqBand>): Float {
        if (bands.isEmpty() || freqHz <= 0f) return 0f
        val logF = ln(freqHz.toDouble())
        var sum = 0.0
        bands.forEach { band ->
            val logCenter = ln(band.frequencyHz.toDouble())
            val d = logF - logCenter
            sum += band.gainDb * exp(-(d * d) / 0.9)
        }
        return sum.toFloat().coerceIn(-12f, 12f)
    }
}
