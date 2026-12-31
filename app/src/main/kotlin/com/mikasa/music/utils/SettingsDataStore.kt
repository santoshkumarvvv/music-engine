package com.mikasa.music.utils

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okio.FileSystem
import okio.Path.Companion.toPath

/** Fallback DataStore used if the preferences directory is corrupt or inaccessible. */
internal class InMemoryPreferencesDataStore : DataStore<Preferences> {
    private val mutex = Mutex()
    private val state = MutableStateFlow<Preferences>(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        mutex.withLock {
            val updated = transform(state.value)
            state.value = updated
            updated
        }
}

fun createSettingsDataStore(path: String?): DataStore<Preferences> {
    return try {
        val storePath = requireNotNull(path) { "Android settings path is required" }
        DataStoreFactory.create(
            storage = OkioStorage(
                fileSystem = FileSystem.SYSTEM,
                serializer = PreferencesSerializer,
                producePath = { storePath.toPath() },
            ),
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        )
    } catch (t: Throwable) {
        Log.e("SettingsDataStore", "Falling back to in-memory preferences DataStore", t)
        InMemoryPreferencesDataStore()
    }
}
