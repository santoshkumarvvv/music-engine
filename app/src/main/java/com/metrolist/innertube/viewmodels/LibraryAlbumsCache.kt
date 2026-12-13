package com.metrolist.innertube.viewmodels

import com.metrolist.innertube.models.DischiPerTeItem

object LibraryAlbumsCache {
    var recommendedAlbums: List<DischiPerTeItem>? = null

    fun clear() {
        recommendedAlbums = null
    }
}
