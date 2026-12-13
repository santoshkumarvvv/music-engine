package com.metrolist.innertube.lyrics

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import timber.log.Timber

/**
 * Real LrcLibLyricsProvider calling https://lrclib.net/api/get via Ktor OkHttp.
 */
object LrcLibLyricsProvider : LyricsProvider {
    override val name: String = "LrcLib"

    private val client by lazy { HttpClient(OkHttp) }
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
    ): Result<String> = runCatching {
        val responseText = client.get("https://lrclib.net/api/get") {
            parameter("track_name", title)
            parameter("artist_name", artist.substringBefore("•").trim())
            if (duration > 0) parameter("duration", duration)
        }.bodyAsText()
        val obj = json.parseToJsonElement(responseText).jsonObject
        val synced = obj["syncedLyrics"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        val plain = obj["plainLyrics"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        synced ?: plain ?: error("Lyrics unavailable on LrcLib")
    }.onFailure {
        Timber.d(it, "LrcLib lookup failed for $title - $artist")
    }
}
