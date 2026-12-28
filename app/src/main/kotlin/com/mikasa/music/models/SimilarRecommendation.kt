/**
 * Mikasa Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.mikasa.music.models

import com.iride.innertube.models.YTItem
import com.mikasa.music.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
    val thumbnailUrl: String? = title.thumbnailUrl,
)
