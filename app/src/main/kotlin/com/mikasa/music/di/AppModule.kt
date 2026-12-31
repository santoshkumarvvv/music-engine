package com.mikasa.music.di

import android.content.Context
import androidx.media3.database.DatabaseProvider
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import com.mikasa.music.constants.MaxSongCacheSizeKey
import com.mikasa.music.db.InternalDatabase
import com.mikasa.music.db.MusicDatabase
import com.mikasa.music.listentogether.ListenTogetherClient
import com.mikasa.music.listentogether.ListenTogetherManager
import com.mikasa.music.utils.dataStore
import com.mikasa.music.utils.get
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import timber.log.Timber
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope {
        val handler = CoroutineExceptionHandler { _, throwable ->
            Timber.tag("ApplicationScope").e(throwable, "Uncaught coroutine exception")
        }
        return CoroutineScope(SupervisorJob() + Dispatchers.Default + handler)
    }

    @Singleton
    @Provides
    fun provideDao(
        database: InternalDatabase,
    ) = database.dao

    @Singleton
    @Provides
    fun provideInternalDatabase(
        @ApplicationContext context: Context,
    ): InternalDatabase = InternalDatabase.buildInternal(context)

    @Singleton
    @Provides
    fun provideDatabase(
        internalDatabase: InternalDatabase,
    ): MusicDatabase = MusicDatabase(internalDatabase)

    @Singleton
    @Provides
    fun provideDatabaseProvider(
        @ApplicationContext context: Context,
    ): DatabaseProvider = StandaloneDatabaseProvider(context)

    @Singleton
    @Provides
    @PlayerCache
    fun providePlayerCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): SimpleCache {
        val cacheSize = runCatching { context.dataStore[MaxSongCacheSizeKey] }.getOrNull() ?: 512
        val evictor = when (cacheSize) {
            -1 -> NoOpCacheEvictor()
            else -> LeastRecentlyUsedCacheEvictor(cacheSize * 1024 * 1024L)
        }
        return try {
            SimpleCache(context.filesDir.resolve("exoplayer"), evictor, databaseProvider)
        } catch (t: Throwable) {
            Timber.tag("AppModule").e(t, "Primary player cache unavailable; using recovery cache")
            SimpleCache(context.cacheDir.resolve("exoplayer_recovery"), evictor, databaseProvider)
        }
    }

    @Singleton
    @Provides
    @DownloadCache
    fun provideDownloadCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): SimpleCache {
        return try {
            SimpleCache(context.filesDir.resolve("download"), NoOpCacheEvictor(), databaseProvider)
        } catch (t: Throwable) {
            Timber.tag("AppModule").e(t, "Primary download cache unavailable; using recovery cache")
            SimpleCache(context.cacheDir.resolve("download_recovery"), NoOpCacheEvictor(), databaseProvider)
        }
    }

    @Singleton
    @Provides
    fun provideListenTogetherClient(
        @ApplicationContext context: Context,
    ): ListenTogetherClient = ListenTogetherClient(context)

    @Singleton
    @Provides
    fun provideListenTogetherManager(
        @ApplicationContext context: Context,
        client: ListenTogetherClient,
    ): ListenTogetherManager = ListenTogetherManager(client, context)
}
