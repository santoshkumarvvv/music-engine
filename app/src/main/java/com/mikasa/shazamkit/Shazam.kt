package com.mikasa.shazamkit

import com.mikasa.shazamkit.models.RecognitionResult

object Shazam {
    suspend fun recognize(
        @Suppress("UNUSED_PARAMETER") signature: String,
        @Suppress("UNUSED_PARAMETER") sampleDurationMs: Long,
    ): Result<RecognitionResult> =
        Result.failure(IllegalStateException("No match found"))
}
