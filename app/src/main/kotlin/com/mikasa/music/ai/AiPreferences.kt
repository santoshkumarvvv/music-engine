package com.mikasa.music.ai

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mikasa.music.constants.AiProviderKey
import com.mikasa.music.constants.OpenRouterApiKey
import com.mikasa.music.constants.OpenRouterBaseUrlKey
import com.mikasa.music.constants.OpenRouterDefaultBaseUrl
import com.mikasa.music.constants.OpenRouterDefaultModel
import com.mikasa.music.constants.OpenRouterModelKey

enum class AiProvider {
    CHATGPT,
    GEMINI,
    OPENROUTER,
    CUSTOM,
    NONE,
}

val AiRequestParametersKey = stringPreferencesKey("ai_request_parameters")

fun archiveAiProvider(provider: String): AiProvider? =
    when (provider) {
        "OpenAI", "CHATGPT" -> AiProvider.CHATGPT
        "Gemini", "GEMINI" -> AiProvider.GEMINI
        "OpenRouter", "OPENROUTER" -> AiProvider.OPENROUTER
        "Custom", "CUSTOM" -> AiProvider.CUSTOM
        "None", "NONE" -> AiProvider.NONE
        else -> null
    }

/** Shared configuration for lyrics and future AI features, using the same settings page. */
fun Preferences.aiServiceConfig(): AiServiceConfig? {
    val provider = archiveAiProvider(this[AiProviderKey] ?: "Gemini") ?: return null
    return AiServiceConfig(
        provider = provider,
        apiKey = this[OpenRouterApiKey].orEmpty(),
        customEndpoint = this[OpenRouterBaseUrlKey] ?: OpenRouterDefaultBaseUrl,
        model = this[OpenRouterModelKey] ?: OpenRouterDefaultModel,
        requestParameters = this[AiRequestParametersKey].orEmpty(),
    )
}
