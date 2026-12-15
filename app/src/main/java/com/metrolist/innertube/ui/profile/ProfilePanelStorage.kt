package com.metrolist.innertube.ui.profile

import android.content.Context
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class ProfileStorageStats(
    val appUsedBytes: Long = 0L,
    val deviceUsedBytes: Long = 0L,
    val deviceAvailableBytes: Long = 0L,
    val deviceTotalBytes: Long = 0L,
    val isLoading: Boolean = true,
) {
    val usedFraction: Float
        get() = if (deviceTotalBytes > 0L) {
            (deviceUsedBytes.toFloat() / deviceTotalBytes.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

object ProfilePanelStorage {

    suspend fun compute(context: Context): ProfileStorageStats = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val visited = HashSet<String>()
        val roots = listOfNotNull(
            appCtx.cacheDir,
            appCtx.externalCacheDir,
            appCtx.filesDir,
            appCtx.getExternalFilesDir(null),
            appCtx.getDatabasePath("song.db").parentFile,
        )

        var appUsed = 0L
        for (dir in roots) {
            val canonical = runCatching { dir.canonicalPath }.getOrDefault(dir.absolutePath)
            if (visited.add(canonical)) {
                appUsed += folderSizeBytes(dir)
            }
        }

        val (totalBytes, availableBytes) = runCatching {
            val stat = StatFs(appCtx.filesDir.absolutePath)
            stat.totalBytes to stat.availableBytes
        }.getOrDefault(0L to 0L)

        val deviceUsed = (totalBytes - availableBytes).coerceAtLeast(0L)
        ProfileStorageStats(
            appUsedBytes = appUsed,
            deviceUsedBytes = deviceUsed,
            deviceAvailableBytes = availableBytes,
            deviceTotalBytes = totalBytes,
            isLoading = false,
        )
    }

    private fun folderSizeBytes(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length().coerceAtLeast(0L)
        var total = 0L
        val children = file.listFiles() ?: return 0L
        for (child in children) {
            total += if (child.isDirectory) folderSizeBytes(child) else child.length().coerceAtLeast(0L)
        }
        return total
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.1f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            else -> String.format(Locale.US, "%.0f KB", bytes / kb)
        }
    }
}
