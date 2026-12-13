package com.metrolist.innertube.di

import android.content.Context
import com.metrolist.innertube.db.MusicDatabase
import com.metrolist.innertube.db.daos.DatabaseDao
import com.metrolist.innertube.db.daos.SpeedDialDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Real Dagger Hilt SingletonComponent Module providing Room MusicDatabase & DatabaseDao.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMusicDatabase(@ApplicationContext context: Context): MusicDatabase =
        MusicDatabase.getInstance(context)

    @Provides
    @Singleton
    fun provideDatabaseDao(database: MusicDatabase): DatabaseDao = database

    @Provides
    @Singleton
    fun provideSpeedDialDao(database: MusicDatabase): SpeedDialDao = database.speedDial
}
