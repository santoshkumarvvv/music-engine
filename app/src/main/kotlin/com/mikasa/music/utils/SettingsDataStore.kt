package com.mikasa.music.utils

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.emptyPreferences
import okio.FileSystem
import okio.Path.Companion.toPath

fun createSettingsDataStore(path: String?): DataStore<Preferences> {
    val storePath = requireNotNull(path) { "Android settings path is required" }
    return DataStoreFactory.create(
        storage = OkioStorage(
            fileSystem = FileSystem.SYSTEM,
            serializer = PreferencesSerializer,
            producePath = { storePath.toPath() },
        ),
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    )
}
