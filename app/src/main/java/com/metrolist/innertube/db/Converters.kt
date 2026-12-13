package com.metrolist.innertube.db

import androidx.room.TypeConverter

/**
 * Room TypeConverters ported from StarSound db/Converters.kt (API 24+ safe).
 */
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String? =
        value?.joinToString(separator = "\u001F")

    @TypeConverter
    fun toStringList(value: String?): List<String>? =
        value?.takeIf { it.isNotEmpty() }?.split("\u001F")
}
