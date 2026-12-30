package com.mikasa.music.utils

import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import timber.log.Timber

internal val genreProviderIoDispatcher: CoroutineDispatcher = Dispatchers.IO

internal fun readGenreProviderFile(directory: String, fileName: String): String? =
    File(directory, fileName).takeIf(File::exists)?.readText()

internal fun writeGenreProviderFile(directory: String, fileName: String, contents: String): Boolean {
    File(directory, fileName).writeText(contents)
    return true
}

internal fun genreProviderCurrentTimeMillis(): Long = System.currentTimeMillis()

internal fun logGenreProviderError(message: String, error: Throwable?) {
    if (error == null) Timber.tag("GenreProvider").d(message) else Timber.tag("GenreProvider").d(error, message)
}
