package com.mikasa.music.db.entities

import androidx.compose.runtime.Immutable

@Immutable
data class CategoryStats(
    val name: String,
    val colorHex: String?,
    val songCountListened: Int,
    val timeListened: Long?,
)
