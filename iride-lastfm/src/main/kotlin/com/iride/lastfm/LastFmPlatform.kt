package com.iride.lastfm

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp
import java.security.MessageDigest

internal val lastFmHttpClientEngine: HttpClientEngineFactory<*> = OkHttp

internal fun Map<String, String>.lastFmApiSignature(secret: String): String {
    val toHash = entries.sortedBy { it.key }.joinToString("") { it.key + it.value } + secret
    val digest = MessageDigest.getInstance("MD5").digest(toHash.encodeToByteArray())
    return digest.joinToString("") { "%02x".format(it) }
}
