package com.metrolist.innertube.pages

import com.metrolist.innertube.models.ArtistItem
import com.metrolist.innertube.models.YTItem

data class HomePage(
    val chips: List<Chip>? = null,
    val sections: List<Section> = emptyList(),
    val continuation: String? = null,
) {
    data class Chip(
        val title: String,
        val endpoint: BrowseEndpoint? = null,
    )

    data class BrowseEndpoint(
        val browseId: String,
        val params: String? = null,
    )

    data class Section(
        val title: String,
        val label: String? = null,
        val thumbnail: String? = null,
        val items: List<YTItem> = emptyList(),
    )
}

data class ArtistPage(
    val artist: ArtistItem,
    val sections: List<HomePage.Section> = emptyList(),
)
