package com.metrolist.innertube.discovery

import androidx.compose.ui.graphics.Color
import com.metrolist.innertubex.pages.BrowseLink

/**
 * StarSound MoodMixes & MixMood catalog adapted to Mikasa's Obsidian + Crimson palette.
 */
enum class MixMood(
    val label: String,
    val accentColor: Color,
) {
    SAD("Sad", Color(0xFFE50914)),
    SLEEP("Sleep", Color(0xFFB31222)),
    ROMANTIC("Romantic", Color(0xFFFF2A35)),
    FOCUS("Focus", Color(0xFFCC101C)),
    WORKOUT("Workout", Color(0xFFFF3B45)),
    PARTY("Party", Color(0xFFE50914)),
    CHILL("Chill", Color(0xFFD91624)),
    ENERGY("Energy", Color(0xFFFF2A35)),
    FEEL_GOOD("Feel good", Color(0xFFFF4D57));

    companion object {
        fun fromMixTitle(title: String): MixMood? {
            val lower = title.lowercase()
            return entries.firstOrNull { lower.contains(it.label.lowercase()) }
        }

        fun fromChip(chipTitle: String?): MixMood? {
            if (chipTitle.isNullOrBlank()) return null
            val lower = chipTitle.lowercase()
            return entries.firstOrNull { lower.contains(it.label.lowercase()) }
        }
    }
}

object MoodMixes {
    val defaultChips: List<BrowseLink> = listOf(
        BrowseLink(id = "mood_sad", title = "Sad"),
        BrowseLink(id = "mood_sleep", title = "Sleep"),
        BrowseLink(id = "mood_romantic", title = "Romantic"),
        BrowseLink(id = "mood_focus", title = "Focus"),
        BrowseLink(id = "mood_workout", title = "Workout"),
        BrowseLink(id = "mood_party", title = "Party"),
        BrowseLink(id = "mood_chill", title = "Chill"),
        BrowseLink(id = "mood_pop", title = "Pop"),
        BrowseLink(id = "mood_hiphop", title = "Hip-Hop"),
        BrowseLink(id = "mood_indie", title = "Indie"),
        BrowseLink(id = "mood_bollywood", title = "Bollywood"),
        BrowseLink(id = "mood_lofi", title = "Lo-Fi"),
    )

    fun chips(feedChips: List<BrowseLink>?): List<BrowseLink> =
        if (!feedChips.isNullOrEmpty()) feedChips else defaultChips
}
