package com.xbot.data.repository

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.xbot.data.di.DataStoreDirWrapper
import com.xbot.data.di.preferencesDataStore
import com.xbot.network.endpoint.EndpointStorage
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Singleton

@Singleton
internal class DefaultEndpointStorage(dir: DataStoreDirWrapper) : EndpointStorage {

    private val dataStore by lazy { dir.preferencesDataStore(ENDPOINTS_FILE_NAME) }
    private val key = stringPreferencesKey("network_endpoint_state")

    override suspend fun read(): String? = dataStore.data.first()[key]

    override suspend fun write(state: String) {
        val _ = dataStore.edit { preferences -> preferences[key] = state }
    }
}

private const val ENDPOINTS_FILE_NAME = "endpoints.preferences_pb"
