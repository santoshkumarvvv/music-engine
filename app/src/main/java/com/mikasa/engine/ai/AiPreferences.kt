package com.mikasa.engine.ai

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mikasa.engine.constants.AiProviderKey
import com.mikasa.engine.constants.OpenRouterApiKey
import com.mikasa.engine.constants.OpenRouterBaseUrlKey
import com.mikasa.engine.constants.OpenRouterDefaultBaseUrl
import com.mikasa.engine.constants.OpenRouterDefaultModel
import com.mikasa.engine.constants.OpenRouterModelKey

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
