package com.metrolist.innertube.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import timber.log.Timber

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mikasa_settings")

operator fun <T> DataStore<Preferences>.get(key: Preferences.Key<T>): T? =
    runBlocking { data.first()[key] }

fun reportException(throwable: Throwable) {
    Timber.e(throwable)
}
