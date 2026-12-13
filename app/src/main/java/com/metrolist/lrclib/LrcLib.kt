package com.metrolist.lrclib

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Live LRCLIB HTTP client matching StarSound's com.metrolist.lrclib.LrcLib API.
 */
object LrcLib {
    private val client by lazy { HttpClient(OkHttp) }
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
    ): Result<String> = runCatching {
        val responseText = client.get("https://lrclib.net/api/get") {
            parameter("track_name", title)
            parameter("artist_name", artist.substringBefore("•").trim())
            if (!album.isNullOrBlank()) parameter("album_name", album)
            if (duration > 0) parameter("duration", duration)
        }.bodyAsText()
        val obj = json.parseToJsonElement(responseText).jsonObject
        val synced = obj["syncedLyrics"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        val plain = obj["plainLyrics"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        synced ?: plain ?: error("Lyrics unavailable on LrcLib")
    }

    suspend fun getAllLyrics(
        title: String,
        artist: String,
        duration: Int,
        album: String? = null,
        callback: (String) -> Unit,
    ) {
        getLyrics(title, artist, duration, album).onSuccess(callback)
    }
}
