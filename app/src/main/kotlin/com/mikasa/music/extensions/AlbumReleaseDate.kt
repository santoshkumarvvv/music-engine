package com.mikasa.music.extensions

import com.mikasa.music.db.entities.Album
import com.mikasa.music.db.sortAlbumsByReleaseDate
import com.iride.innertube.utils.ParsedAlbumReleaseDate
import com.iride.innertube.utils.albumReleaseDateParts

internal fun parseAlbumReleaseDate(value: String?): ParsedAlbumReleaseDate? = albumReleaseDateParts(value, year = null)

fun List<Album>.sortedByReleaseDate(descending: Boolean): List<Album> =
    sortAlbumsByReleaseDate(this, descending)
