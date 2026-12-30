package com.mikasa.music.db.entities

import androidx.compose.runtime.Immutable
import androidx.room.Embedded

@Immutable
data class PlaylistCategoryWithCount(
    @Embedded
    val category: PlaylistCategoryEntity,
    val songCount: Int,
)
