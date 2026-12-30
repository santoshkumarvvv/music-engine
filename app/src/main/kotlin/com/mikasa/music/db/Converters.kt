package com.mikasa.music.db

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDateTime? =
        value?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC) }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): Long? =
        date?.atZone(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
}

fun currentLocalDateTime(): LocalDateTime = LocalDateTime.now()

@JvmName("javaToJavaLocalDateTime")
fun LocalDateTime.toJavaLocalDateTime(): LocalDateTime = this

@JvmName("javaNullableToJavaLocalDateTime")
fun LocalDateTime?.toJavaLocalDateTime(): LocalDateTime? = this

fun kotlinx.datetime.LocalDateTime.toJavaLocalDateTime(): LocalDateTime =
    LocalDateTime.of(year, monthNumber, dayOfMonth, hour, minute, second, nanosecond)

@JvmName("kxNullableToJavaLocalDateTime")
fun kotlinx.datetime.LocalDateTime?.toJavaLocalDateTime(): LocalDateTime? =
    this?.toJavaLocalDateTime()

fun LocalDateTime.toKotlinxLocalDateTime(): LocalDateTime = this

@JvmName("javaNullableToKotlinxLocalDateTime")
fun LocalDateTime?.toKotlinxLocalDateTime(): LocalDateTime? = this

fun LocalDateTime.toKxLocalDateTime(): kotlinx.datetime.LocalDateTime =
    kotlinx.datetime.LocalDateTime(year, monthValue, dayOfMonth, hour, minute, second, nano)
