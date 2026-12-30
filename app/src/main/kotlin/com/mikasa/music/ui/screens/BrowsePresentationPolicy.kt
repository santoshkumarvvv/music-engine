package com.mikasa.music.ui.screens

import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.isMixtape
import com.iride.innertube.pages.BrowseResult

/** Preserve Explore ordering while preventing the same catalog result appearing twice. */
fun BrowseResult.presentationSections(): List<BrowseResult.Item> {
    val mixtapes = items.filter { section -> section.items.any { it.isMixtape } }
    val songAndArtistSections = items.filter { section ->
        section.items.none { it.isMixtape } &&
            section.items.isNotEmpty() &&
            section.items.all { it is SongItem || it is ArtistItem }
    }
    val remainingSections = items.filter { section ->
        section.items.none { it.isMixtape } &&
            !(section.items.isNotEmpty() && section.items.all { it is SongItem || it is ArtistItem })
    }

    val seenIds = mutableSetOf<String>()
    return (mixtapes + songAndArtistSections + remainingSections).mapNotNull { section ->
        val uniqueItems = section.items.filter { seenIds.add(it.id) }
        if (uniqueItems.isEmpty()) null else section.copy(items = uniqueItems)
    }
}
