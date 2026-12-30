package com.iride.innertube.pages

import com.iride.innertube.models.AlbumItem
import com.iride.innertube.utils.albumReleaseDateParts
import java.time.LocalDate

/** Select the latest confirmed release without treating catalog-only matches as YouTube releases. */
fun ArtistPage.latestNativeRelease(): Pair<ArtistSection, AlbumItem>? = ownReleaseSections()
    .flatMap { section ->
        section.items.asSequence()
            .filterIsInstance<AlbumItem>()
            .filter { !it.browseId.startsWith("itunes:") && !it.id.startsWith("itunes:") }
            .map { section to it }
    }
    .maxByOrNull { (_, album) -> album.releaseDateComparable() ?: LocalDate.of(1, 1, 1) }

fun ArtistPage.latestRelease(
    today: LocalDate = LocalDate.now(),
): Pair<ArtistSection, AlbumItem>? {
    val native = latestNativeRelease()
    val latestCatalog = ownReleases()
        .filter { (_, album) -> album.browseId.startsWith("itunes:") || album.id.startsWith("itunes:") }
        .mapNotNull { release ->
            val date = release.second.releaseDateComparable()
            if (date != null && !date.isAfter(today)) release to date else null
        }
        .maxByOrNull { (_, date) -> date }
    val nativeDate = native?.second?.releaseDateComparable()
    return if (latestCatalog != null && (native == null || nativeDate != null && latestCatalog.second.isAfter(nativeDate))) {
        latestCatalog.first
    } else native
}

private fun ArtistPage.ownReleaseSections(): Sequence<ArtistSection> = sections.asSequence()
    .filter { section ->
        val title = section.title
        val isReleaseShelf = listOf("album", "singl", "singol", "EP", "latest", "uscita", "release")
            .any { title.contains(it, ignoreCase = true) }
        val isOtherArtistsShelf = listOf(
            "appears on", "featured on", "compilation", "compare in", "presente in", "presente su", "raccolta",
        ).any { title.contains(it, ignoreCase = true) }
        isReleaseShelf && !isOtherArtistsShelf
    }

private fun ArtistPage.ownReleases(): Sequence<Pair<ArtistSection, AlbumItem>> = ownReleaseSections()
    .flatMap { section ->
        section.items.asSequence()
            .filterIsInstance<AlbumItem>()
            .map { section to it }
    }

private fun AlbumItem.releaseDateComparable(): LocalDate? = releaseDate
    ?.takeIf { it.length == 10 }
    ?.let { albumReleaseDateParts(it, year = null) }
    ?.let { parts -> LocalDate.of(parts.year, parts.month, parts.day) }
