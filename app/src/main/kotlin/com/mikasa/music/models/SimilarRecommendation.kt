package com.mikasa.music.models

import com.iride.innertube.models.YTItem
import com.mikasa.music.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
    val thumbnailUrl: String? = title.thumbnailUrl,
)
