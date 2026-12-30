package com.mikasa.music.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "set_video_id")
data class SetVideoIdEntity(
    @PrimaryKey(autoGenerate = false)
    val videoId: String = "",
    val setVideoId: String? = null,
    @androidx.room.ColumnInfo(defaultValue = "0")
    val timestamp: Long = System.currentTimeMillis(),
)
