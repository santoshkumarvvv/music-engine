package com.mikasa.music

import com.iride.innertube.OfflineNetwork
import com.mikasa.music.constants.OfflineModeKey
import com.mikasa.music.utils.OfflineArtwork
import com.mikasa.music.utils.UpdateDownloader
import com.mikasa.music.ui.component.MikasaFolioWebView

import android.app.ActivityManager
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Process
import android.util.Log
import com.mikasa.music.ui.component.MikasaFolioToast as Toast
import androidx.datastore.preferences.core.edit
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.allowHardware
import coil3.request.crossfade
import com.iride.innertube.YouTube
import com.iride.innertube.models.YouTubeLocale
import com.iride.kugou.KuGou
import com.iride.lastfm.LastFM
import com.mikasa.music.BuildConfig
import com.mikasa.music.constants.*
import com.mikasa.music.data.remote.SearchGenreCardsEntryPoint
import com.mikasa.music.db.MusicDatabase
import com.mikasa.music.di.ApplicationScope
import com.mikasa.music.extensions.toEnum
import com.mikasa.music.extensions.toInetSocketAddress
import com.mikasa.music.lyrics.JapaneseDictManager
import com.mikasa.music.utils.CrashHandler
import com.mikasa.music.utils.DiagnosticLog
import com.mikasa.music.utils.GenreProvider
import com.mikasa.music.utils.MiniPlayerSnapshotStore
import com.mikasa.music.utils.NetworkConnectivityObserver
import com.mikasa.music.utils.PerformanceModes
import com.mikasa.music.utils.cipher.CipherDeobfuscator
import com.mikasa.music.utils.dataStore
import com.mikasa.music.utils.get
import com.mikasa.music.utils.keepPreferencesWarm
import com.mikasa.music.utils.preferencesSnapshot
import com.mikasa.music.utils.reportException
import com.mikasa.music.ui.component.dismissedAnchor
import com.mikasa.music.ui.component.ArtistArtworkEntryPoint
import com.mikasa.music.ui.component.persistablePlayerAnchor
import dagger.Lazy
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import timber.log.Timber
import java.net.Authenticator
import java.net.PasswordAuthentication
import java.net.Proxy
import java.util.Locale
import javax.inject.Inject

@HiltAndroidApp
class App :
    Application(),
    SingletonImageLoader.Factory {
    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    @Inject
    lateinit var connectivityObserver: Lazy<NetworkConnectivityObserver>

    @Inject
    lateinit var database: Lazy<MusicDatabase>

    private val isCrashRecoveryProcess by lazy {
        val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Application.getProcessName()
        } else {
            getSystemService(ActivityManager::class.java)?.runningAppProcesses
                ?.firstOrNull { it.pid == Process.myPid() }?.processName
        }
        processName == "$packageName:crash"
    }

    private val startupExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("MikasaApp", "Startup coroutine failed", throwable)
        runCatching { Timber.e(throwable, "Startup coroutine failed") }
    }

    private inline fun safeInit(label: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            Log.e("MikasaApp", "Non-fatal init failure in $label", t)
            runCatching { Timber.e(t, "Non-fatal init failure in %s", label) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (isCrashRecoveryProcess) return

        CrashHandler.install(this)

        safeInit("Timber") {
            if (BuildConfig.DEBUG) {
                Timber.plant(Timber.DebugTree())
            }
            Timber.plant(DiagnosticLog.tree)
        }
        safeInit("OfflineNetwork") {
            OfflineNetwork.setEnabled(dataStore.get(OfflineModeKey, false))
        }
        safeInit("PerformanceModes") {
            PerformanceModes.start(this, applicationScope)
        }
        safeInit("OfflineModeObserver") {
            applicationScope.launch(Dispatchers.Main + startupExceptionHandler) {
                dataStore.data
                    .map { it[OfflineModeKey] ?: false }
                    .distinctUntilChanged()
                    .catch { Timber.e(it, "OfflineMode flow failed") }
                    .collect { enabled ->
                        safeInit("OfflineModeApply") {
                            OfflineNetwork.setEnabled(enabled)
                            MikasaFolioWebView.setOfflineMode(enabled)
                            if (enabled) UpdateDownloader.pauseForOffline(this@App)
                        }
                    }
            }
        }
        safeInit("InnerTubeEngine") {
            com.mikasa.engine.InnerTubeEngine.attachContext(this)
        }
        safeInit("CipherDeobfuscator") {
            CipherDeobfuscator.initialize(this)
        }
        safeInit("GenreProvider") {
            GenreProvider.init(this)
        }
        safeInit("JapaneseDictManager") {
            JapaneseDictManager.init(this)
        }
        safeInit("keepPreferencesWarm") {
            dataStore.keepPreferencesWarm(applicationScope)
        }
        safeInit("ArtistArtworkLoader") {
            applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
                EntryPointAccessors.fromApplication(this@App, ArtistArtworkEntryPoint::class.java)
                    .artistArtworkLoader().restoreSelections()
            }
        }
        safeInit("playerAnchorCache") {
            playerAnchorCache = persistablePlayerAnchor(dataStore.get(PlayerAnchorKey, dismissedAnchor))
        }
        safeInit("MiniPlayerSnapshotStore") {
            MiniPlayerSnapshotStore.initialize(this)
            if (!dataStore.get(PersistentQueueKey, true)) MiniPlayerSnapshotStore.update(null)
        }
        if (BuildConfig.DEBUG) {
            safeInit("removeLibraryPreviewSong") {
                removeLibraryPreviewSong()
            }
        }
        safeInit("initializeSettings") {
            applicationScope.launch(startupExceptionHandler) {
                runCatching { initializeSettings() }
                    .onFailure { Timber.e(it, "initializeSettings failed") }
                applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
                    runCatching {
                        EntryPointAccessors.fromApplication(this@App, SearchGenreCardsEntryPoint::class.java)
                            .searchGenreCards().keepWarm(connectivityObserver.get().networkStatus)
                    }.onFailure { Timber.e(it, "SearchGenreCards.keepWarm failed") }
                }
                safeInit("observeSettingsChanges") { observeSettingsChanges() }
            }
        }
        safeInit("observeConnectivity") {
            observeConnectivity()
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (!isCrashRecoveryProcess && level >= TRIM_MEMORY_MODERATE) {
            safeInit("onTrimMemory") {
                coil3.SingletonImageLoader.get(this).memoryCache?.clear()
                EntryPointAccessors.fromApplication(this, ArtistArtworkEntryPoint::class.java)
                    .artistArtworkLoader().clearMemory()
            }
        }
    }

    private fun removeLibraryPreviewSong() {
        applicationScope.launch(Dispatchers.IO) {
            database.get().query {
                getSongByIdBlocking("mikasa-debug-local-track")?.let { delete(it.song) }
            }
        }
    }

    /**
     * Drop idle connections from the previous route and restore credentials for retries.
     */
    @OptIn(FlowPreview::class)
    private fun observeConnectivity() {
        val connectivity = runCatching { connectivityObserver.get() }
            .onFailure { Timber.e(it, "Failed to obtain NetworkConnectivityObserver") }
            .getOrNull() ?: return
        applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
            connectivity.networkChanged
                .debounce(300)
                .catch { Timber.e(it, "Connectivity observer flow failed") }
                .collectLatest {
                    YouTube.resetConnections()
                    if (connectivity.networkStatus.value) {
                        try {
                            val prefs = dataStore.data.first()
                            prefs[InnerTubeCookieKey]?.takeIf { it.isNotEmpty() }?.let { YouTube.cookie = it }
                            prefs[VisitorDataKey]?.takeIf { it.isNotEmpty() && it != "null" }?.let { YouTube.visitorData = it }
                            prefs[DataSyncIdKey]?.let { raw ->
                                YouTube.dataSyncId =
                                    raw.takeIf { !it.contains("||") }
                                        ?: raw.takeIf { it.endsWith("||") }?.substringBefore("||")
                                        ?: raw.substringAfter("||")
                            }
                            if (YouTube.visitorData.isNullOrEmpty() || YouTube.visitorData == "null") {
                                YouTube.visitorData().getOrNull()?.also { fresh ->
                                    YouTube.visitorData = fresh
                                    dataStore.edit { settings ->
                                        settings[VisitorDataKey] = fresh
                                    }
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Timber.w(e, "Could not restore account after network change")
                        }
                    }
                }
        }
    }

    internal suspend fun initializeSettings() {
        val settings = dataStore.data.first()
        val locale = Locale.getDefault()
        val languageTag = locale.language

        YouTube.locale =
            YouTubeLocale(
                gl =
                    settings[ContentCountryKey]?.takeIf { it != SYSTEM_DEFAULT }
                        ?: locale.country.takeIf { it in CountryCodeToName }
                        ?: "US",
                hl =
                    settings[ContentLanguageKey]?.takeIf { it != SYSTEM_DEFAULT }
                        ?: locale.language.takeIf { it in LanguageCodeToName }
                        ?: languageTag.takeIf { it in LanguageCodeToName }
                        ?: "en",
            )

        if (languageTag == "zh-TW") {
            KuGou.useTraditionalChinese = true
        }

        LastFM.initialize(
            apiKey = BuildConfig.LASTFM_API_KEY.takeIf { it.isNotEmpty() } ?: "",
            secret = BuildConfig.LASTFM_SECRET.takeIf { it.isNotEmpty() } ?: "",
        )

        if (settings[ProxyEnabledKey] == true) {
            val username = settings[ProxyUsernameKey].orEmpty()
            val password = settings[ProxyPasswordKey].orEmpty()
            val type = settings[ProxyTypeKey].toEnum(defaultValue = Proxy.Type.HTTP)

            if (username.isNotEmpty() || password.isNotEmpty()) {
                if (type == Proxy.Type.HTTP) {
                    YouTube.proxyAuth = Credentials.basic(username, password)
                } else {
                    Authenticator.setDefault(
                        object : Authenticator() {
                            override fun getPasswordAuthentication(): PasswordAuthentication =
                                PasswordAuthentication(username, password.toCharArray())
                        },
                    )
                }
            }
            try {
                settings[ProxyUrlKey]?.let {
                    YouTube.proxy = Proxy(type, it.toInetSocketAddress())
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@App, getString(R.string.failed_to_parse_proxy), Toast.LENGTH_SHORT).show()
                }
                reportException(e)
            }
        }

        YouTube.useLoginForBrowse = settings[UseLoginForBrowse] ?: true

        if (OptionalNotificationsEnabled) {
            val channel =
                NotificationChannel(
                    "updates",
                    getString(R.string.update_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = getString(R.string.update_channel_desc)
                }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun observeSettingsChanges() {
        applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
            dataStore.data
                .map { it[VisitorDataKey] }
                .distinctUntilChanged()
                .catch { Timber.e(it, "VisitorData flow failed") }
                .collect { visitorData ->
                    runCatching {
                        YouTube.visitorData = visitorData?.takeIf { it != "null" }
                            ?: YouTube.visitorData().getOrNull()?.also { newVisitorData ->
                                dataStore.edit { settings ->
                                    settings[VisitorDataKey] = newVisitorData
                                }
                            }
                    }.onFailure { Timber.w(it, "Failed to update visitorData") }
                }
        }

        applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
            dataStore.data
                .map { it[DataSyncIdKey] }
                .distinctUntilChanged()
                .catch { Timber.e(it, "DataSyncId flow failed") }
                .collect { dataSyncId ->
                    runCatching {
                        YouTube.dataSyncId =
                            dataSyncId?.let {
                                it.takeIf { !it.contains("||") }
                                    ?: it.takeIf { it.endsWith("||") }?.substringBefore("||")
                                    ?: it.substringAfter("||")
                            }
                    }.onFailure { Timber.w(it, "Failed to update dataSyncId") }
                }
        }

        applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
            dataStore.data
                .map { it[InnerTubeCookieKey] }
                .distinctUntilChanged()
                .catch { Timber.e(it, "Cookie flow failed") }
                .collect { cookie ->
                    try {
                        YouTube.cookie = cookie
                    } catch (e: Exception) {
                        Timber.e(e, "Could not parse cookie. Clearing existing cookie.")
                        runCatching { forgetAccount(this@App) }
                    }
                }
        }

        applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
            dataStore.data
                .map { it[LastFMSessionKey] }
                .distinctUntilChanged()
                .catch { Timber.e(it, "LastFM flow failed") }
                .collect { session ->
                    try {
                        LastFM.sessionKey = session
                    } catch (e: Exception) {
                        Timber.e("Error while loading last.fm session key. %s", e.message)
                    }
                }
        }

        applicationScope.launch(Dispatchers.IO + startupExceptionHandler) {
            dataStore.data
                .map { Triple(it[ContentCountryKey], it[ContentLanguageKey], it[AppLanguageKey]) }
                .distinctUntilChanged()
                .catch { Timber.e(it, "Locale flow failed") }
                .collect { (contentCountry, contentLanguage, appLanguage) ->
                    runCatching {
                        val systemLocale = Locale.getDefault()
                        val effectiveAppLocale =
                            appLanguage
                                ?.takeIf { it in FullyTranslatedAppLanguageNames }
                                ?.let { Locale.forLanguageTag(it) }
                                ?: systemLocale

                        YouTube.locale =
                            YouTubeLocale(
                                gl =
                                    contentCountry?.takeIf { it != SYSTEM_DEFAULT }
                                        ?: effectiveAppLocale.country.takeIf { it in CountryCodeToName }
                                        ?: systemLocale.country.takeIf { it in CountryCodeToName }
                                        ?: "US",
                                hl =
                                    contentLanguage?.takeIf { it != SYSTEM_DEFAULT }
                                        ?: effectiveAppLocale.toLanguageTag().takeIf { it in LanguageCodeToName }
                                        ?: effectiveAppLocale.language.takeIf { it in LanguageCodeToName }
                                        ?: "en",
                            )
                    }.onFailure { Timber.w(it, "Failed to update YouTube locale") }
                }
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return try {
            // Read synchronously from snapshot to avoid blocking Main thread (App.onCreate warms it)
            val cacheSize = preferencesSnapshot?.get(MaxImageCacheSizeKey) ?: 256
            OfflineArtwork.configure(ImageLoader.Builder(this), this)
                .apply {
                    crossfade(true)
                    allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
                    memoryCache {
                        MemoryCache
                            .Builder()
                            .maxSizePercent(context, 0.25)
                            .build()
                    }
                    if (cacheSize == 0) {
                        diskCachePolicy(CachePolicy.DISABLED)
                    } else {
                        runCatching {
                            diskCache(
                                DiskCache
                                    .Builder()
                                    .directory(cacheDir.resolve("coil"))
                                    .maxSizeBytes(cacheSize * 1024 * 1024L)
                                    .build(),
                            )
                        }.onFailure {
                            Timber.e(it, "Coil disk cache unavailable; disabling disk cache")
                            diskCachePolicy(CachePolicy.DISABLED)
                        }
                        networkCachePolicy(CachePolicy.ENABLED)
                    }
                }.build()
        } catch (t: Throwable) {
            Log.e("MikasaApp", "Failed to build primary ImageLoader; using minimal fallback", t)
            ImageLoader.Builder(context).build()
        }
    }

    companion object {
        @Volatile
        var playerAnchorCache: Int = dismissedAnchor
            private set

        fun setPlayerAnchorCache(value: Int) {
            playerAnchorCache = value
        }

        suspend fun forgetAccount(context: Context) {
            Timber.d("forgetAccount: Starting logout process")

            Timber.d("forgetAccount: Clearing DataStore preferences")
            context.dataStore.edit { settings ->
                settings.remove(InnerTubeCookieKey)
                settings.remove(VisitorDataKey)
                settings.remove(DataSyncIdKey)
                settings.remove(AccountNameKey)
                settings.remove(AccountEmailKey)
                settings.remove(AccountChannelHandleKey)
                settings.remove(AccountPhotoUrlKey)
            }
            Timber.d("forgetAccount: DataStore preferences cleared")

            Timber.d("forgetAccount: Clearing YouTube object auth state")
            Timber.d(
                "forgetAccount: Before - cookie=${YouTube.cookie?.take(
                    50,
                )}, visitorData=${YouTube.visitorData?.take(20)}, dataSyncId=${YouTube.dataSyncId?.take(20)}",
            )
            YouTube.cookie = null
            YouTube.visitorData = null
            YouTube.dataSyncId = null
            Timber.d(
                "forgetAccount: After - cookie=${YouTube.cookie}, visitorData=${YouTube.visitorData}, dataSyncId=${YouTube.dataSyncId}",
            )

            Timber.d("forgetAccount: Clearing WebView CookieManager")
            withContext(Dispatchers.Main) {
                android.webkit.CookieManager.getInstance().apply {
                    removeAllCookies { removed ->
                        Timber.d("forgetAccount: CookieManager.removeAllCookies callback: removed=$removed")
                    }
                    flush()
                }
            }
            Timber.d("forgetAccount: Logout process complete")
        }
    }
}
