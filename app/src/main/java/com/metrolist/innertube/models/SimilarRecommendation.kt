/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.innertube.models

import com.metrolist.innertube.innertube.models.YTItem
import com.metrolist.innertube.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
    val thumbnailUrl: String? = title.thumbnailUrl,
)
