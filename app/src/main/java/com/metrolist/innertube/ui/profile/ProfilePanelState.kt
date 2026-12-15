package com.metrolist.innertube.ui.profile

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.metrolist.innertube.ai.AiProvider
import com.metrolist.innertube.ai.aiServiceConfig
import com.metrolist.innertube.constants.AccountChannelHandleKey
import com.metrolist.innertube.constants.AccountEmailKey
import com.metrolist.innertube.constants.AccountNameKey
import com.metrolist.innertube.constants.AccountPhotoUrlKey
import com.metrolist.innertube.constants.AiProviderKey
import com.metrolist.innertube.constants.AppleMusicImportConnectedKey
import com.metrolist.innertube.constants.AudioQuality
import com.metrolist.innertube.constants.AudioQualityKey
import com.metrolist.innertube.constants.CrossfadeDurationKey
import com.metrolist.innertube.constants.CrossfadeEnabledKey
import com.metrolist.innertube.constants.CrossfadeGaplessKey
import com.metrolist.innertube.constants.DeeplApiKey
import com.metrolist.innertube.constants.EnableBetterLyricsKey
import com.metrolist.innertube.constants.EnableKugouKey
import com.metrolist.innertube.constants.EnableLrcLibKey
import com.metrolist.innertube.constants.EnableLyricsPlus
import com.metrolist.innertube.constants.GeniusApiTokenKey
import com.metrolist.innertube.constants.InnerTubeCookieKey
import com.metrolist.innertube.constants.LyricsClickKey
import com.metrolist.innertube.constants.LyricsScrollKey
import com.metrolist.innertube.constants.OpenRouterApiKey
import com.metrolist.innertube.constants.OpenRouterBaseUrlKey
import com.metrolist.innertube.constants.OpenRouterDefaultBaseUrl
import com.metrolist.innertube.constants.OpenRouterDefaultModel
import com.metrolist.innertube.constants.OpenRouterModelKey
import com.metrolist.innertube.constants.PreferredLyricsProvider
import com.metrolist.innertube.constants.PreferredLyricsProviderKey
import com.metrolist.innertube.constants.ShowLyricsKey
import com.metrolist.innertube.constants.SpotifyImportConnectedKey
import com.metrolist.innertube.innertube.YouTube
import com.metrolist.innertube.utils.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ProfileAccountProvider(val displayName: String) {
    GOOGLE("Google"),
    APPLE_MUSIC("Apple Music"),
    SPOTIFY("Spotify"),
}

data class ProfilePanelUiState(
    val googleConnected: Boolean = false,
    val googleName: String = "",
    val googleEmail: String = "",
    val googleHandle: String = "",
    val appleMusicConnected: Boolean = false,
    val spotifyConnected: Boolean = false,
    val audioQuality: AudioQuality = AudioQuality.AUTO,
    val crossfadeEnabled: Boolean = true,
    val crossfadeDurationSec: Float = 3f,
    val crossfadeGapless: Boolean = true,
    val showLyrics: Boolean = true,
    val lyricsAutoScroll: Boolean = true,
    val lyricsTapToSeek: Boolean = true,
    val preferredLyricsProvider: PreferredLyricsProvider = PreferredLyricsProvider.LRCLIB,
    val enableLrcLib: Boolean = true,
    val enableBetterLyrics: Boolean = true,
    val enableKugou: Boolean = true,
    val enableLyricsPlus: Boolean = true,
    val aiProviderName: String = "Gemini",
    val aiProvider: AiProvider = AiProvider.GEMINI,
    val aiApiKey: String = "",
    val aiModel: String = OpenRouterDefaultModel,
    val aiBaseUrl: String = OpenRouterDefaultBaseUrl,
    val deeplApiKey: String = "",
    val geniusApiToken: String = "",
) {
    val avatarInitial: String?
        get() {
            val source = googleName.trim().ifEmpty { googleEmail.trim() }
            val ch = source.firstOrNull { it.isLetterOrDigit() } ?: return null
            return ch.uppercaseChar().toString()
        }

    val anyAccountConnected: Boolean
        get() = googleConnected || appleMusicConnected || spotifyConnected
}

/**
 * Consolidates read/write access across Mikasa's existing PreferenceKeys and AiPreferences
 * inside Context.dataStore without creating any new storage file or preference store.
 */
class ProfilePanelRepository(private val context: Context) {

    private val appContext = context.applicationContext

    val stateFlow: Flow<ProfilePanelUiState> = appContext.dataStore.data.map { prefs ->
        mapPreferences(prefs)
    }

    private fun mapPreferences(prefs: Preferences): ProfilePanelUiState {
        val cookie = prefs[InnerTubeCookieKey].orEmpty()
        val quality = runCatching {
            AudioQuality.valueOf(prefs[AudioQualityKey] ?: AudioQuality.AUTO.name)
        }.getOrDefault(AudioQuality.AUTO)
        val lyricsProvider = runCatching {
            PreferredLyricsProvider.valueOf(
                prefs[PreferredLyricsProviderKey] ?: PreferredLyricsProvider.LRCLIB.name,
            )
        }.getOrDefault(PreferredLyricsProvider.LRCLIB)
        val aiCfg = prefs.aiServiceConfig()
        val rawAiProvider = prefs[AiProviderKey] ?: "Gemini"

        return ProfilePanelUiState(
            googleConnected = cookie.contains("SAPISID"),
            googleName = prefs[AccountNameKey].orEmpty(),
            googleEmail = prefs[AccountEmailKey].orEmpty(),
            googleHandle = prefs[AccountChannelHandleKey].orEmpty(),
            appleMusicConnected = prefs[AppleMusicImportConnectedKey] ?: false,
            spotifyConnected = prefs[SpotifyImportConnectedKey] ?: false,
            audioQuality = quality,
            crossfadeEnabled = prefs[CrossfadeEnabledKey] ?: true,
            crossfadeDurationSec = (prefs[CrossfadeDurationKey] ?: 3f).coerceIn(0f, 12f),
            crossfadeGapless = prefs[CrossfadeGaplessKey] ?: true,
            showLyrics = prefs[ShowLyricsKey] ?: true,
            lyricsAutoScroll = prefs[LyricsScrollKey] ?: true,
            lyricsTapToSeek = prefs[LyricsClickKey] ?: true,
            preferredLyricsProvider = lyricsProvider,
            enableLrcLib = prefs[EnableLrcLibKey] ?: true,
            enableBetterLyrics = prefs[EnableBetterLyricsKey] ?: true,
            enableKugou = prefs[EnableKugouKey] ?: true,
            enableLyricsPlus = prefs[EnableLyricsPlus] ?: true,
            aiProviderName = rawAiProvider,
            aiProvider = aiCfg?.provider ?: AiProvider.GEMINI,
            aiApiKey = prefs[OpenRouterApiKey].orEmpty(),
            aiModel = prefs[OpenRouterModelKey] ?: OpenRouterDefaultModel,
            aiBaseUrl = prefs[OpenRouterBaseUrlKey] ?: OpenRouterDefaultBaseUrl,
            deeplApiKey = prefs[DeeplApiKey].orEmpty(),
            geniusApiToken = prefs[GeniusApiTokenKey].orEmpty(),
        )
    }

    suspend fun saveGoogleSession(
        cookie: String,
        name: String,
        email: String,
        handle: String,
        photoUrl: String,
    ) {
        YouTube.cookie = cookie.ifBlank { null }
        appContext.dataStore.edit { prefs ->
            prefs[InnerTubeCookieKey] = cookie
            if (name.isNotBlank()) prefs[AccountNameKey] = name
            if (email.isNotBlank()) prefs[AccountEmailKey] = email
            if (handle.isNotBlank()) prefs[AccountChannelHandleKey] = handle
            if (photoUrl.isNotBlank()) prefs[AccountPhotoUrlKey] = photoUrl
        }
    }

    suspend fun disconnectGoogle() {
        YouTube.cookie = null
        appContext.dataStore.edit { prefs ->
            prefs.remove(InnerTubeCookieKey)
            prefs.remove(AccountNameKey)
            prefs.remove(AccountEmailKey)
            prefs.remove(AccountChannelHandleKey)
            prefs.remove(AccountPhotoUrlKey)
        }
    }

    suspend fun setAppleMusicConnected(connected: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[AppleMusicImportConnectedKey] = connected
        }
    }

    suspend fun setSpotifyConnected(connected: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[SpotifyImportConnectedKey] = connected
        }
    }

    suspend fun setAudioQuality(quality: AudioQuality) {
        appContext.dataStore.edit { prefs ->
            prefs[AudioQualityKey] = quality.name
        }
    }

    suspend fun setCrossfadeEnabled(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[CrossfadeEnabledKey] = enabled
        }
    }

    suspend fun setCrossfadeDuration(seconds: Float) {
        appContext.dataStore.edit { prefs ->
            prefs[CrossfadeDurationKey] = seconds.coerceIn(0f, 12f)
        }
    }

    suspend fun setCrossfadeGapless(gapless: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[CrossfadeGaplessKey] = gapless
        }
    }

    suspend fun setShowLyrics(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[ShowLyricsKey] = enabled
        }
    }

    suspend fun setLyricsAutoScroll(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[LyricsScrollKey] = enabled
        }
    }

    suspend fun setLyricsTapToSeek(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[LyricsClickKey] = enabled
        }
    }

    suspend fun setPreferredLyricsProvider(provider: PreferredLyricsProvider) {
        appContext.dataStore.edit { prefs ->
            prefs[PreferredLyricsProviderKey] = provider.name
        }
    }

    suspend fun setLrcLibEnabled(enabled: Boolean) {
        appContext.dataStore.edit { prefs -> prefs[EnableLrcLibKey] = enabled }
    }

    suspend fun setBetterLyricsEnabled(enabled: Boolean) {
        appContext.dataStore.edit { prefs -> prefs[EnableBetterLyricsKey] = enabled }
    }

    suspend fun setKugouEnabled(enabled: Boolean) {
        appContext.dataStore.edit { prefs -> prefs[EnableKugouKey] = enabled }
    }

    suspend fun setLyricsPlusEnabled(enabled: Boolean) {
        appContext.dataStore.edit { prefs -> prefs[EnableLyricsPlus] = enabled }
    }

    suspend fun setAiProvider(providerLabel: String) {
        appContext.dataStore.edit { prefs ->
            prefs[AiProviderKey] = providerLabel
        }
    }

    suspend fun saveAiKeys(
        apiKey: String,
        model: String,
        baseUrl: String,
        deeplKey: String,
        geniusToken: String,
    ) {
        appContext.dataStore.edit { prefs ->
            prefs[OpenRouterApiKey] = apiKey.trim()
            prefs[OpenRouterModelKey] = model.trim().ifEmpty { OpenRouterDefaultModel }
            prefs[OpenRouterBaseUrlKey] = baseUrl.trim().ifEmpty { OpenRouterDefaultBaseUrl }
            prefs[DeeplApiKey] = deeplKey.trim()
            prefs[GeniusApiTokenKey] = geniusToken.trim()
        }
    }
}
