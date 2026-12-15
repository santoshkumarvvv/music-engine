package com.metrolist.innertube.constants

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

val LastWeeklyMostPlaylistSyncKey = longPreferencesKey("last_weekly_most_playlist_sync")
val LastMonthlyMostPlaylistSyncKey = longPreferencesKey("last_monthly_most_playlist_sync")

enum class ArtistSongSortType {
    CREATE_DATE,
    NAME,
    PLAY_TIME,
}

val AiSystemPromptKey = stringPreferencesKey("ai_system_prompt")
val DeeplApiKey = stringPreferencesKey("deepl_api_key")
val DeeplFormalityKey = stringPreferencesKey("deepl_formality")
val GeminiSetupCompletedKey = booleanPreferencesKey("gemini_setup_completed")
val LyricsClickKey = booleanPreferencesKey("lyrics_click")
val LyricsRomanizeAsMainKey = booleanPreferencesKey("lyrics_romanize_as_main")
val LyricsRomanizeCyrillicByLineKey = booleanPreferencesKey("lyrics_romanize_cyrillic_by_line")
val LyricsRomanizeList = stringPreferencesKey("lyrics_romanize_list")
val LyricsRomanizeToggleKey = booleanPreferencesKey("lyrics_romanize_toggle")
val LyricsTextPositionKey = stringPreferencesKey("lyrics_text_position")
val PlayerBackgroundStyleKey = stringPreferencesKey("player_background_style")
val RespectAgentPositioningKey = booleanPreferencesKey("respect_agent_positioning")
val ShowIntervalIndicatorKey = booleanPreferencesKey("show_interval_indicator")
val TranslateLanguageKey = stringPreferencesKey("translate_language")
val TranslateModeKey = stringPreferencesKey("translate_mode")

val LanguageCodeToName: Map<String, String> = mapOf(
    "en" to "English",
    "es" to "Spanish",
    "fr" to "French",
    "de" to "German",
    "it" to "Italian",
    "pt" to "Portuguese",
    "ru" to "Russian",
    "ja" to "Japanese",
    "ko" to "Korean",
    "zh" to "Chinese",
    "hi" to "Hindi",
    "ar" to "Arabic",
    "tr" to "Turkish",
    "id" to "Indonesian",
)
