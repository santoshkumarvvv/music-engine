package com.mikasa.music.viewmodels

import com.mikasa.music.models.DischiPerTeItem

object LibraryAlbumsCache {
    var recommendedAlbums: List<DischiPerTeItem>? = null

    fun clear() {
        recommendedAlbums = null
    }
}
