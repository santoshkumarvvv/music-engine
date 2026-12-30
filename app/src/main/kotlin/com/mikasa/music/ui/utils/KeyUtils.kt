package com.mikasa.music.ui.utils

import com.mikasa.music.utils.PlatformLock
import kotlin.time.Clock

/** Platform-neutral unique keys for lazy lists and other dynamic UI. */
object KeyUtils {
    private val lock = PlatformLock()
    private var counter = 0L

    private fun nextCounter(): Long = lock.withLock { ++counter }

    fun generateUniqueKey(baseId: String, prefix: String = ""): String {
        val uniqueId = nextCounter()
        return if (prefix.isNotEmpty()) "${prefix}_${baseId}_$uniqueId" else "${baseId}_$uniqueId"
    }

    fun generateIndexedKey(baseId: String, index: Int, prefix: String = ""): String {
        val uniqueId = nextCounter()
        return if (prefix.isNotEmpty()) "${prefix}_${baseId}_${index}_$uniqueId" else "${baseId}_${index}_$uniqueId"
    }

    fun generateTimestampKey(baseId: String, prefix: String = ""): String {
        val timestamp = Clock.System.now().toEpochMilliseconds()
        val uniqueId = nextCounter()
        return if (prefix.isNotEmpty()) "${prefix}_${baseId}_${timestamp}_$uniqueId"
        else "${baseId}_${timestamp}_$uniqueId"
    }
}
