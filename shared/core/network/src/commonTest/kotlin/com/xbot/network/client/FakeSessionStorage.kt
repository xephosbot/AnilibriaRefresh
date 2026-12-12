package com.xbot.network.client

import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSessionStorage(initialToken: String? = null) : SessionStorage {
    override val token = MutableStateFlow(initialToken)

    override suspend fun saveToken(token: String) {
        this.token.value = token
    }

    override suspend fun getToken(): BearerTokens? = token.value?.let { BearerTokens(it, null) }

    override suspend fun clearToken() {
        token.value = null
    }
}
