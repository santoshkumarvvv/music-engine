package com.metrolist.music.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.datastore.preferences.core.edit
import com.metrolist.innertube.BuildConfig
import com.metrolist.music.constants.CheckForUpdatesKey
import com.metrolist.music.constants.LastUpdateCheckKey
import com.metrolist.music.constants.UpdateCheckCachedNotesKey
import com.metrolist.music.constants.UpdateCheckCachedSha256Key
import com.metrolist.music.constants.UpdateCheckCachedSizeKey
import com.metrolist.music.constants.UpdateCheckCachedTagKey
import com.metrolist.music.constants.UpdateCheckCachedUrlKey
import com.metrolist.music.constants.UpdateCheckCachedVersionKey
import com.metrolist.music.constants.UpdateCheckETagKey
import com.metrolist.music.constants.UpdateCooldownUntilKey
import com.metrolist.music.constants.UpdateDismissedVersionKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

data class AppUpdateRelease(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val apkName: String,
    val downloadUrl: String,
    val expectedBytes: Long,
    val expectedSha256: String?,
    val checksumUrl: String?,
)

sealed interface AppUpdateUiState {
    data object Hidden : AppUpdateUiState

    data class Available(
        val release: AppUpdateRelease,
    ) : AppUpdateUiState

    data class Downloading(
        val release: AppUpdateRelease,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int,
        val attempt: Int,
    ) : AppUpdateUiState

    data class Verifying(
        val release: AppUpdateRelease,
    ) : AppUpdateUiState

    data class ReadyToInstall(
        val release: AppUpdateRelease,
        val apkPath: String,
        val needsPermission: Boolean,
    ) : AppUpdateUiState

    data class Error(
        val release: AppUpdateRelease?,
        val message: String,
        val canRetry: Boolean,
    ) : AppUpdateUiState
}

@Singleton
class AppUpdateChecker @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private const val TAG = "AppUpdateChecker"
        private const val GITHUB_LATEST_URL =
            "https://api.github.com/repos/santoshkumarvvv/music-engine/releases/latest"
        private const val GITHUB_RELEASES_URL =
            "https://api.github.com/repos/santoshkumarvvv/music-engine/releases?per_page=10"
        private const val BACKGROUND_CHECK_COOLDOWN_MS = 2L * 60L * 60L * 1000L
        private const val REMIND_LATER_COOLDOWN_MS = 48L * 60L * 60L * 1000L
        private const val MAX_RETRY_ATTEMPTS = 5
        private const val MIN_STORAGE_FLOOR_BYTES = 120L * 1024L * 1024L
        private const val STORAGE_MULTIPLIER = 2.5
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
        private val SHA256_REGEX = Regex("([a-fA-F0-9]{64})")
        private val SEMVER_REGEX = Regex("v?(\d+(?:\.\d+)*)(?:-([0-9A-Za-z.-]+))?")

        internal data class SemVer(
            val numbers: List<Int>,
            val preRelease: List<String>,
        ) : Comparable<SemVer> {
            override fun compareTo(other: SemVer): Int {
                val maxLen = maxOf(numbers.size, other.numbers.size)
                for (i in 0 until maxLen) {
                    val a = numbers.getOrElse(i) { 0 }
                    val b = other.numbers.getOrElse(i) { 0 }
                    if (a != b) return a.compareTo(b)
                }
                if (preRelease.isEmpty() && other.preRelease.isEmpty()) return 0
                if (preRelease.isEmpty()) return 1
                if (other.preRelease.isEmpty()) return -1
                val maxPre = maxOf(preRelease.size, other.preRelease.size)
                for (i in 0 until maxPre) {
                    val p1 = preRelease.getOrNull(i) ?: return -1
                    val p2 = other.preRelease.getOrNull(i) ?: return 1
                    val n1 = p1.toIntOrNull()
                    val n2 = p2.toIntOrNull()
                    val cmp = when {
                        n1 != null && n2 != null -> n1.compareTo(n2)
                        n1 != null -> -1
                        n2 != null -> 1
                        else -> p1.compareTo(p2)
                    }
                    if (cmp != 0) return cmp
                }
                return 0
            }
        }

        internal fun parseSemVer(raw: String): SemVer? {
            val match = SEMVER_REGEX.find(raw.trim()) ?: return null
            val nums = match.groupValues[1]
                .split('.')
                .map { it.toIntOrNull() ?: return null }
            val preRaw = match.groupValues.getOrNull(2).orEmpty()
            val pre = if (preRaw.isBlank()) emptyList() else preRaw.split('.').filter { it.isNotBlank() }
            return SemVer(nums, pre)
        }

        fun compareSemVer(v1: String, v2: String): Int {
            val s1 = parseSemVer(v1)
            val s2 = parseSemVer(v2)
            return when {
                s1 != null && s2 != null -> s1.compareTo(s2)
                s1 != null -> 1
                s2 != null -> -1
                else -> 0
            }
        }

        fun isRemoteNewer(currentVersion: String, remoteVersion: String): Boolean {
            return compareSemVer(remoteVersion, currentVersion) > 0
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val checkMutex = Mutex()
    private var downloadJob: Job? = null

    private val apiClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private val downloadClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Hidden)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    private val _latestVersionName = MutableStateFlow(BuildConfig.VERSION_NAME)
    val latestVersionName: StateFlow<String> = _latestVersionName.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private var pendingAutoInstallAfterPermission = false

    private fun updatesDir(): File {
        return File(context.cacheDir, "updates").apply { mkdirs() }
    }

    private fun sanitizedVersion(version: String): String {
        return version.replace(Regex("[^A-Za-z0-9._-]"), "_")
    }

    private fun finalApkFile(release: AppUpdateRelease): File {
        return File(updatesDir(), "mikasa-update-${sanitizedVersion(release.versionName)}.apk")
    }

    private fun partApkFile(release: AppUpdateRelease): File {
        return File(updatesDir(), "mikasa-update-${sanitizedVersion(release.versionName)}.apk.part")
    }

    private fun metaFile(release: AppUpdateRelease): File {
        return File(updatesDir(), "mikasa-update-${sanitizedVersion(release.versionName)}.meta")
    }

    private fun purgeStaleUpdates(keepVersion: String? = null) {
        val keepSafe = keepVersion?.let(::sanitizedVersion)
        updatesDir().listFiles()?.forEach { file ->
            if (keepSafe != null && file.name.contains(keepSafe)) return@forEach
            file.delete()
        }
    }

    suspend fun checkForUpdates(manual: Boolean) {
        if (!BuildConfig.UPDATER_AVAILABLE) return
        if (!manual && !(context.dataStore[CheckForUpdatesKey] ?: true)) {
            _latestVersionName.value = BuildConfig.VERSION_NAME
            return
        }

        checkMutex.withLock {
            if (!manual) {
                val lastCheckAt = withContext(Dispatchers.IO) { context.dataStore.get(LastUpdateCheckKey, 0L) }
                if (System.currentTimeMillis() - lastCheckAt < BACKGROUND_CHECK_COOLDOWN_MS) {
                    return@withLock
                }
            }

            _isChecking.value = true
            try {
                val release = withContext(Dispatchers.IO) {
                    fetchLatestRelease(useEtag = !manual)
                }

                if (release == null) {
                    if (manual) {
                        _state.value = AppUpdateUiState.Error(
                            release = null,
                            message = "Unable to check GitHub for updates right now. Please try again later.",
                            canRetry = false,
                        )
                    }
                    return@withLock
                }

                _latestVersionName.value = release.versionName

                if (!isRemoteNewer(BuildConfig.VERSION_NAME, release.versionName)) {
                    purgeStaleUpdates()
                    if (manual) {
                        _state.value = AppUpdateUiState.Hidden
                    }
                    return@withLock
                }

                if (!manual && isSuppressedByCooldown(release.versionName)) {
                    return@withLock
                }

                val staged = finalApkFile(release)
                if (staged.exists() && isStagedApkValid(staged, release)) {
                    _state.value = AppUpdateUiState.ReadyToInstall(
                        release = release,
                        apkPath = staged.absolutePath,
                        needsPermission = !canInstallPackages(),
                    )
                    return@withLock
                } else if (staged.exists()) {
                    staged.delete()
                }

                val active = _state.value
                if (active is AppUpdateUiState.Downloading || active is AppUpdateUiState.Verifying) {
                    return@withLock
                }

                _state.value = AppUpdateUiState.Available(release)
            } catch (c: CancellationException) {
                throw c
            } catch (e: Exception) {
                Timber.tag(TAG).w(e, "Update check failed (manual=$manual)")
                if (manual) {
                    _state.value = AppUpdateUiState.Error(
                        release = null,
                        message = e.message ?: "Update check failed",
                        canRetry = false,
                    )
                }
            } finally {
                _isChecking.value = false
            }
        }
    }

    private suspend fun isSuppressedByCooldown(remoteVersion: String): Boolean {
        val dismissedVersion = context.dataStore.get(UpdateDismissedVersionKey).orEmpty()
        val cooldownUntil = context.dataStore.get(UpdateCooldownUntilKey, 0L)
        if (dismissedVersion.isBlank() || cooldownUntil <= 0L) return false
        if (compareSemVer(remoteVersion, dismissedVersion) > 0) return false
        return System.currentTimeMillis() < cooldownUntil
    }

    private suspend fun fetchLatestRelease(useEtag: Boolean): AppUpdateRelease? {
        val storedEtag = if (useEtag) context.dataStore.get(UpdateCheckETagKey) else null
        val reqBuilder = Request.Builder()
            .url(GITHUB_LATEST_URL)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Mikasa-Updater/${BuildConfig.VERSION_NAME}")
        if (!storedEtag.isNullOrBlank()) {
            reqBuilder.header("If-None-Match", storedEtag)
        }

        val response = try {
            apiClient.newCall(reqBuilder.build()).execute()
        } catch (e: IOException) {
            Timber.tag(TAG).w(e, "GitHub API unreachable")
            return null
        }

        response.use { resp ->
            if (resp.code == 304) {
                context.dataStore.edit { it[LastUpdateCheckKey] = System.currentTimeMillis() }
                return loadCachedRelease()
            }
            if (resp.code == 404) {
                return fetchFallbackLatestFromList()
            }
            if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                Timber.tag(TAG).w("GitHub API status ${resp.code}")
                return null
            }
            if (!resp.isSuccessful) {
                return null
            }

            val body = resp.body?.string() ?: return null
            val json = JSONObject(body)
            val parsed = parseReleaseJson(json) ?: return null
            val newEtag = resp.header("ETag")
            context.dataStore.edit { prefs ->
                prefs[LastUpdateCheckKey] = System.currentTimeMillis()
                if (!newEtag.isNullOrBlank()) prefs[UpdateCheckETagKey] = newEtag
                prefs[UpdateCheckCachedTagKey] = parsed.tagName
                prefs[UpdateCheckCachedVersionKey] = parsed.versionName
                prefs[UpdateCheckCachedNotesKey] = parsed.releaseNotes
                prefs[UpdateCheckCachedUrlKey] = parsed.downloadUrl
                prefs[UpdateCheckCachedSizeKey] = parsed.expectedBytes
                if (!parsed.expectedSha256.isNullOrBlank()) {
                    prefs[UpdateCheckCachedSha256Key] = parsed.expectedSha256
                } else {
                    prefs.remove(UpdateCheckCachedSha256Key)
                }
            }
            return parsed
        }
    }

    private fun fetchFallbackLatestFromList(): AppUpdateRelease? {
        val req = Request.Builder()
            .url(GITHUB_RELEASES_URL)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Mikasa-Updater/${BuildConfig.VERSION_NAME}")
            .build()
        return runCatching {
            apiClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val arr = JSONArray(resp.body?.string() ?: return@use null)
                var best: AppUpdateRelease? = null
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    if (obj.optBoolean("draft", false)) continue
                    val candidate = parseReleaseJson(obj) ?: continue
                    if (best == null || compareSemVer(candidate.versionName, best.versionName) > 0) {
                        best = candidate
                    }
                }
                best
            }
        }.getOrNull()
    }

    private suspend fun loadCachedRelease(): AppUpdateRelease? {
        val tag = context.dataStore.get(UpdateCheckCachedTagKey) ?: return null
        val version = context.dataStore.get(UpdateCheckCachedVersionKey) ?: return null
        val notes = context.dataStore.get(UpdateCheckCachedNotesKey).orEmpty()
        val url = context.dataStore.get(UpdateCheckCachedUrlKey) ?: return null
        val size = context.dataStore.get(UpdateCheckCachedSizeKey, 0L)
        val sha = context.dataStore.get(UpdateCheckCachedSha256Key)
        return AppUpdateRelease(
            tagName = tag,
            versionName = version,
            releaseNotes = notes,
            apkName = url.substringAfterLast('/'),
            downloadUrl = url,
            expectedBytes = size,
            expectedSha256 = sha,
            checksumUrl = null,
        )
    }

    private fun parseReleaseJson(json: JSONObject): AppUpdateRelease? {
        val tag = json.optString("tag_name")
        val title = json.optString("name")
        val notes = json.optString("body")
        val versionToken = resolveVersionToken(tag, title) ?: return null
        val assets = json.optJSONArray("assets") ?: return null

        val apkCandidates = mutableListOf<JSONObject>()
        var checksumAssetUrl: String? = null
        for (i in 0 until assets.length()) {
            val a = assets.optJSONObject(i) ?: continue
            val name = a.optString("name")
            val lower = name.lowercase()
            if (lower.endsWith(".apk")) {
                apkCandidates.add(a)
            } else if (lower.endsWith(".sha256") || lower == "checksums.txt") {
                checksumAssetUrl = a.optString("browser_download_url").takeIf { it.isNotBlank() }
            }
        }
        val chosen = apkCandidates.firstOrNull {
            val n = it.optString("name").lowercase()
            n.contains("mikasa") || n.contains("universal")
        } ?: apkCandidates.firstOrNull() ?: return null

        val apkName = chosen.optString("name")
        val downloadUrl = chosen.optString("browser_download_url").takeIf { it.isNotBlank() } ?: return null
        val size = chosen.optLong("size", 0L)
        val digestRaw = chosen.optString("digest")
        val shaFromDigest = digestRaw
            .removePrefix("sha256:")
            .trim()
            .takeIf { SHA256_REGEX.matches(it) }
            ?.lowercase()

        val specificChecksumUrl = (0 until assets.length())
            .asSequence()
            .mapNotNull { assets.optJSONObject(it) }
            .firstOrNull { it.optString("name").equals("$apkName.sha256", ignoreCase = true) }
            ?.optString("browser_download_url")
            ?.takeIf { it.isNotBlank() }
            ?: checksumAssetUrl

        return AppUpdateRelease(
            tagName = tag,
            versionName = versionToken,
            releaseNotes = notes,
            apkName = apkName,
            downloadUrl = downloadUrl,
            expectedBytes = size,
            expectedSha256 = shaFromDigest,
            checksumUrl = specificChecksumUrl,
        )
    }

    private fun resolveVersionToken(tag: String, title: String): String? {
        if (parseSemVer(tag) != null) return tag.removePrefix("v")
        val titleMatch = SEMVER_REGEX.find(title)
        if (titleMatch != null) return titleMatch.value.removePrefix("v")
        return null
    }

    fun startDownload(release: AppUpdateRelease) {
        if (downloadJob?.isActive == true) return
        downloadJob = scope.launch {
            purgeStaleUpdates(keepVersion = release.versionName)

            val expectedSize = release.expectedBytes
            val minRequired = maxOf((expectedSize * STORAGE_MULTIPLIER).toLong(), MIN_STORAGE_FLOOR_BYTES)
            val available = availableStorageBytes(updatesDir())
            if (available < minRequired) {
                val availMb = available / (1024 * 1024)
                val reqMb = minRequired / (1024 * 1024)
                _state.value = AppUpdateUiState.Error(
                    release = release,
                    message = "Low storage: ${availMb} MB available, at least ${reqMb} MB needed before downloading update.",
                    canRetry = true,
                )
                return@launch
            }

            val expectedSha = release.expectedSha256 ?: fetchRemoteSha256(release.checksumUrl, release.apkName)
            if (expectedSha.isNullOrBlank()) {
                _state.value = AppUpdateUiState.Error(
                    release = release,
                    message = "Release SHA-256 checksum is missing. Aborting install for security.",
                    canRetry = false,
                )
                return@launch
            }

            val staged = finalApkFile(release)
            if (staged.exists() && verifyAllChecks(staged, expectedSize, expectedSha) == null) {
                _state.value = AppUpdateUiState.ReadyToInstall(
                    release = release,
                    apkPath = staged.absolutePath,
                    needsPermission = !canInstallPackages(),
                )
                return@launch
            }

            val part = partApkFile(release)
            val meta = metaFile(release)

            var attempt = 0
            while (isActive && attempt < MAX_RETRY_ATTEMPTS) {
                try {
                    val existingMeta = readMeta(meta)
                    var resumeOffset = if (part.exists() && existingMeta?.sha256 == expectedSha) part.length() else 0L
                    if (expectedSize > 0L && resumeOffset >= expectedSize) {
                        if (resumeOffset > expectedSize) {
                            part.delete()
                            resumeOffset = 0L
                        }
                    }

                    val reqBuilder = Request.Builder()
                        .url(release.downloadUrl)
                        .header("User-Agent", "Mikasa-Updater/${BuildConfig.VERSION_NAME}")
                    if (resumeOffset > 0L) {
                        reqBuilder.header("Range", "bytes=$resumeOffset-")
                        if (!existingMeta?.etag.isNullOrBlank()) {
                            reqBuilder.header("If-Range", existingMeta!!.etag!!)
                        }
                    }

                    var progressedInAttempt = false
                    downloadClient.newCall(reqBuilder.build()).execute().use { resp ->
                        if (resp.code == 416) {
                            part.delete()
                            meta.delete()
                            throw IOException("Range mismatch, restarting clean download")
                        }
                        if (!resp.isSuccessful && resp.code != 206) {
                            throw IOException("HTTP ${resp.code} while downloading APK")
                        }

                        val isPartial = resp.code == 206
                        val append = isPartial && resumeOffset > 0L
                        if (!append && part.exists()) {
                            part.delete()
                            resumeOffset = 0L
                        }

                        val respEtag = resp.header("ETag")
                        if (!append) {
                            writeMeta(meta, respEtag, expectedSha)
                        }

                        val body = resp.body ?: throw IOException("Empty download stream")
                        val remaining = body.contentLength()
                        val total = when {
                            expectedSize > 0L -> expectedSize
                            remaining > 0L -> resumeOffset + remaining
                            else -> -1L
                        }

                        var downloaded = resumeOffset
                        val initialPct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0
                        _state.value = AppUpdateUiState.Downloading(
                            release = release,
                            downloadedBytes = downloaded,
                            totalBytes = total,
                            progressPercent = initialPct,
                            attempt = attempt,
                        )

                        FileOutputStream(part, append).use { fos ->
                            body.byteStream().use { input ->
                                val buf = ByteArray(32 * 1024)
                                var lastUiEmit = 0L
                                while (isActive) {
                                    val n = input.read(buf)
                                    if (n < 0) break
                                    fos.write(buf, 0, n)
                                    downloaded += n
                                    if (n > 0) progressedInAttempt = true
                                    val now = System.currentTimeMillis()
                                    if (now - lastUiEmit >= 120L) {
                                        lastUiEmit = now
                                        val pct = if (total > 0L) {
                                            ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                                        } else {
                                            0
                                        }
                                        _state.value = AppUpdateUiState.Downloading(
                                            release = release,
                                            downloadedBytes = downloaded,
                                            totalBytes = total,
                                            progressPercent = pct,
                                            attempt = attempt,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isActive) return@launch

                    _state.value = AppUpdateUiState.Verifying(release)
                    val failureReason = verifyAllChecks(part, expectedSize, expectedSha)
                    if (failureReason != null) {
                        part.delete()
                        meta.delete()
                        _state.value = AppUpdateUiState.Error(
                            release = release,
                            message = failureReason,
                            canRetry = !failureReason.contains("signature", ignoreCase = true),
                        )
                        return@launch
                    }

                    if (staged.exists()) staged.delete()
                    val moved = part.renameTo(staged)
                    if (!moved) {
                        part.copyTo(staged, overwrite = true)
                        part.delete()
                    }
                    meta.delete()

                    _state.value = AppUpdateUiState.ReadyToInstall(
                        release = release,
                        apkPath = staged.absolutePath,
                        needsPermission = !canInstallPackages(),
                    )
                    return@launch
                } catch (c: CancellationException) {
                    throw c
                } catch (e: Exception) {
                    if (progressedInAttempt) {
                        attempt = 0
                    } else {
                        attempt++
                    }
                    Timber.tag(TAG).w(e, "Download attempt $attempt failed")
                    if (attempt >= MAX_RETRY_ATTEMPTS) {
                        _state.value = AppUpdateUiState.Error(
                            release = release,
                            message = "Download interrupted after $MAX_RETRY_ATTEMPTS attempts. Tap Retry to resume.",
                            canRetry = true,
                        )
                        return@launch
                    }
                    val baseDelayMs = 1_000L shl (attempt - 1).coerceAtLeast(0)
                    val jitterMs = Random.nextLong(0L, 450L)
                    delay(baseDelayMs + jitterMs)
                }
            }
        }
    }

    private fun availableStorageBytes(dir: File): Long {
        return runCatching {
            val stat = StatFs(dir.absolutePath)
            stat.availableBytes
        }.getOrDefault(0L)
    }

    private fun fetchRemoteSha256(checksumUrl: String?, apkName: String): String? {
        if (checksumUrl.isNullOrBlank()) return null
        return runCatching {
            val req = Request.Builder()
                .url(checksumUrl)
                .header("User-Agent", "Mikasa-Updater/${BuildConfig.VERSION_NAME}")
                .build()
            apiClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val text = resp.body?.string().orEmpty()
                val lines = text.lineSequence().toList()
                val matchedLine = lines.firstOrNull { it.contains(apkName, ignoreCase = true) }
                    ?: lines.firstOrNull { SHA256_REGEX.containsMatchIn(it) }
                matchedLine?.let { SHA256_REGEX.find(it)?.groupValues?.get(1)?.lowercase() }
            }
        }.getOrNull()
    }

    private suspend fun isStagedApkValid(file: File, release: AppUpdateRelease): Boolean {
        val sha = release.expectedSha256 ?: fetchRemoteSha256(release.checksumUrl, release.apkName) ?: return false
        return verifyAllChecks(file, release.expectedBytes, sha) == null
    }

    private fun verifyAllChecks(file: File, expectedSize: Long, expectedSha256: String): String? {
        if (!file.exists() || file.length() <= 0L) {
            return "Downloaded APK file is empty or missing."
        }
        if (expectedSize > 0L && file.length() != expectedSize) {
            return "Incomplete APK download (${file.length()} / $expectedSize bytes)."
        }
        val actualSha = computeSha256(file)
        if (!actualSha.equals(expectedSha256, ignoreCase = true)) {
            return "APK SHA-256 verification failed. File deleted to protect your device."
        }
        val archiveInfo = getArchivePackageInfo(file)
            ?: return "Downloaded file is not a valid Android APK package."
        if (archiveInfo.packageName != context.packageName) {
            return "APK package ID (${archiveInfo.packageName}) does not match ${context.packageName}."
        }
        if (!signaturesMatchInstalled(archiveInfo)) {
            return "Signature mismatch: the new APK is signed with a different key than the installed Mikasa app."
        }
        return null
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(32 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(apkFile: File): PackageInfo? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_ACTIVITIES
        } else {
            PackageManager.GET_SIGNATURES or PackageManager.GET_ACTIVITIES
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledPackageInfo(): PackageInfo? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            pm.getPackageInfo(context.packageName, flags)
        }
    }

    private fun signaturesMatchInstalled(archiveInfo: PackageInfo): Boolean {
        val installed = getInstalledPackageInfo() ?: return false
        val installedDigests = extractCertDigests(installed)
        val archiveDigests = extractCertDigests(archiveInfo)
        if (installedDigests.isEmpty() || archiveDigests.isEmpty()) return false
        return installedDigests.any { it in archiveDigests }
    }

    @Suppress("DEPRECATION")
    private fun extractCertDigests(info: PackageInfo): Set<String> {
        val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            info.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return sigs.map { sig ->
            md.reset()
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    fun canInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun installOrRequestPermission() {
        val current = _state.value as? AppUpdateUiState.ReadyToInstall ?: return
        val apkFile = File(current.apkPath)
        if (!apkFile.exists()) {
            _state.value = AppUpdateUiState.Available(current.release)
            return
        }
        if (!canInstallPackages()) {
            pendingAutoInstallAfterPermission = true
            _state.value = current.copy(needsPermission = true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                    .setData(Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
            return
        }

        scope.launch {
            val sha = current.release.expectedSha256
                ?: fetchRemoteSha256(current.release.checksumUrl, current.release.apkName)
            val err = if (sha.isNullOrBlank()) {
                "Missing SHA-256 checksum."
            } else {
                verifyAllChecks(apkFile, current.release.expectedBytes, sha)
            }
            if (err != null) {
                apkFile.delete()
                _state.value = AppUpdateUiState.Error(
                    release = current.release,
                    message = err,
                    canRetry = false,
                )
                return@launch
            }

            withContext(Dispatchers.Main) {
                runCatching {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.FileProvider",
                        apkFile,
                    )
                    val intent = Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, APK_MIME_TYPE)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(intent)
                }.onFailure { e ->
                    Timber.tag(TAG).e(e, "Failed to launch installer")
                    _state.value = AppUpdateUiState.Error(
                        release = current.release,
                        message = "Unable to open Android installer: ${e.message}",
                        canRetry = false,
                    )
                }
            }
        }
    }

    fun onHostResume() {
        val current = _state.value
        if (current is AppUpdateUiState.ReadyToInstall) {
            val hasPerm = canInstallPackages()
            if (hasPerm != !current.needsPermission) {
                _state.value = current.copy(needsPermission = !hasPerm)
            }
            if (pendingAutoInstallAfterPermission && hasPerm) {
                pendingAutoInstallAfterPermission = false
                installOrRequestPermission()
            }
        } else {
            pendingAutoInstallAfterPermission = false
        }
    }

    fun remindMeLater() {
        downloadJob?.cancel()
        val release = when (val s = _state.value) {
            is AppUpdateUiState.Available -> s.release
            is AppUpdateUiState.Downloading -> s.release
            is AppUpdateUiState.Verifying -> s.release
            is AppUpdateUiState.ReadyToInstall -> s.release
            is AppUpdateUiState.Error -> s.release
            is AppUpdateUiState.Hidden -> null
        }
        _state.value = AppUpdateUiState.Hidden
        if (release != null) {
            scope.launch {
                context.dataStore.edit { prefs ->
                    prefs[UpdateDismissedVersionKey] = release.versionName
                    prefs[UpdateCooldownUntilKey] = System.currentTimeMillis() + REMIND_LATER_COOLDOWN_MS
                }
            }
        }
    }

    fun dismissError() {
        downloadJob?.cancel()
        _state.value = AppUpdateUiState.Hidden
    }

    private data class DownloadMeta(val etag: String?, val sha256: String)

    private fun readMeta(file: File): DownloadMeta? {
        if (!file.exists()) return null
        return runCatching {
            val obj = JSONObject(file.readText())
            DownloadMeta(
                etag = obj.optString("etag").takeIf { it.isNotBlank() },
                sha256 = obj.optString("sha256"),
            )
        }.getOrNull()
    }

    private fun writeMeta(file: File, etag: String?, sha256: String) {
        runCatching {
            val obj = JSONObject().apply {
                if (!etag.isNullOrBlank()) put("etag", etag)
                put("sha256", sha256)
            }
            file.writeText(obj.toString())
        }
    }
}
