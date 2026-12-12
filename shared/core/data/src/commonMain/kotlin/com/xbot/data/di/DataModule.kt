package com.xbot.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

@Module(includes = [DataPlatformModule::class])
@Configuration
@ComponentScan("com.xbot.data")
class DataModule {

    @Singleton
    internal fun createDataStore(dir: DataStoreDirWrapper): DataStore<Preferences> =
        dir.preferencesDataStore(SETTINGS_FILE_NAME)
}

internal fun DataStoreDirWrapper.preferencesDataStore(fileName: String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { path.resolve(fileName) }
    )

private const val SETTINGS_FILE_NAME = "settings.preferences_pb"
