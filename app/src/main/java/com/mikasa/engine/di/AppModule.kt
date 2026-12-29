package com.mikasa.engine.di

import com.mikasa.engine.db.MusicDatabase
import com.mikasa.engine.db.daos.DatabaseDao
import com.mikasa.engine.db.daos.SpeedDialDao
import com.mikasa.music.db.MusicDatabase as PrimaryMusicDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Unifies com.mikasa.engine Hilt injection onto the primary Mikasa Room MusicDatabase.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMusicDatabase(primaryDb: PrimaryMusicDatabase): MusicDatabase =
        MusicDatabase.fromPrimary(primaryDb)

    @Provides
    @Singleton
    fun provideDatabaseDao(database: MusicDatabase): DatabaseDao = database

    @Provides
    @Singleton
    fun provideSpeedDialDao(database: MusicDatabase): SpeedDialDao = database.speedDial
}
