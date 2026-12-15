package com.metrolist.innertube.constants

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

val EnableBetterLyricsKey = booleanPreferencesKey("enable_better_lyrics")
val EnableBetterLyricsSillabaKey = booleanPreferencesKey("enable_better_lyrics_sillaba")
val EnableBetterLyricsUnisonKey = booleanPreferencesKey("enable_better_lyrics_unison")
val EnableKugouKey = booleanPreferencesKey("enable_kugou")
val EnableLrcLibKey = booleanPreferencesKey("enable_lrclib")
val EnableLyricsPlus = booleanPreferencesKey("enable_lyrics_plus")
val EnablePaxsenixKey = booleanPreferencesKey("enable_paxsenix")
val LyricsProviderOrderKey = stringPreferencesKey("lyrics_provider_order")
val PreferredLyricsProviderKey = stringPreferencesKey("preferred_lyrics_provider")
val LastMoodChipTitleKey = stringPreferencesKey("last_mood_chip_title")
val PureBlackKey = booleanPreferencesKey("pure_black")
val AiProviderKey = stringPreferencesKey("ai_provider")
val OpenRouterApiKey = stringPreferencesKey("openrouter_api_key")
val OpenRouterBaseUrlKey = stringPreferencesKey("openrouter_base_url")
val OpenRouterModelKey = stringPreferencesKey("openrouter_model")
const val OpenRouterDefaultBaseUrl = "https://openrouter.ai/api/v1/chat/completions"
const val OpenRouterDefaultModel = "google/gemini-2.5-flash"

const val PLAYER_THUMBNAIL_SIZE = 544

enum class PreferredLyricsProvider {
    LRCLIB,
    KUGOU,
    BETTER_LYRICS,
    PAXSENIX,
}
