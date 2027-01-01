package com.mikasa.music.discovery

import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.iride.innertube.models.SongItem
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import timber.log.Timber

@Serializable
internal data class WelcomePlaylist(
    val description: String = "",
    val portrait: String = "",
    val guests: List<String> = emptyList(),
    val tracks: List<SongItem> = emptyList(),
)

private val cache = LruCache<String, WelcomePlaylist>(28)
private val welcomeJson = Json { ignoreUnknownKeys = true }

@Composable
internal fun rememberWelcomePlaylist(id: String): WelcomePlaylist? = key(id) {
    val context = LocalContext.current.applicationContext
    val playlist by produceState(cache.get(id), id) {
        if (value == null && id.isNotBlank() && WelcomeGenre.fromId(id) != null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val assetPath = "welcome/$id.json"
                    val json = context.assets.open(assetPath).bufferedReader().use { it.readText() }
                    welcomeJson.decodeFromString<WelcomePlaylist>(json).also { cache.put(id, it) }
                }.onFailure { error ->
                    if (error is FileNotFoundException) {
                        Timber.tag("WelcomePlaylist").w("Missing welcome playlist asset: welcome/%s.json", id)
                    } else {
                        Timber.tag("WelcomePlaylist").w(error, "Failed to load welcome playlist: %s", id)
                    }
                }.getOrElse {
                    WelcomePlaylist()
                }
            }
        }
    }
    playlist
}
