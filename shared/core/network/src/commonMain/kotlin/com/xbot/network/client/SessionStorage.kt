package com.xbot.network.client

import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.flow.Flow

interface SessionStorage {
    val token: Flow<String?>

    suspend fun saveToken(token: String)

    suspend fun getToken(): BearerTokens?

    suspend fun clearToken()
}
