package com.xbot.data.repository

import arrow.core.Either
import co.touchlab.kermit.Logger
import com.xbot.common.DispatcherProvider
import com.xbot.data.datasource.SecureTokenStore
import com.xbot.network.client.SessionStorage
import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Singleton

@Singleton
internal class DefaultSessionStorage(
    private val store: SecureTokenStore,
    private val dispatchers: DispatcherProvider
) : SessionStorage {

    private val log = Logger.withTag("Session")
    private val mutex = Mutex()
    private val cached = MutableStateFlow<String?>(null)

    @Volatile
    private var isLoaded = false

    override val token: Flow<String?> = flow { emitAll(loaded()) }

    override suspend fun getToken(): BearerTokens? = loaded().value?.let { BearerTokens(it, null) }

    override suspend fun saveToken(token: String) = update(token)

    override suspend fun clearToken() = update(null)

    private suspend fun loaded(): StateFlow<String?> {
        if (!isLoaded) {
            mutex.withLock {
                if (!isLoaded) {
                    cached.value = withContext(dispatchers.io) {
                        Either.catch { store.read() }
                            .onLeft { log.e(it) { "Failed to read the session, signing out" } }
                            .getOrNull()
                    }
                    isLoaded = true
                }
            }
        }
        return cached
    }

    // A failed write still updates the session in memory: it lasts until the app restarts.
    private suspend fun update(token: String?) = mutex.withLock {
        val _ = withContext(dispatchers.io) {
            Either.catch { store.write(token) }
                .onLeft { log.e(it) { "Failed to persist the session" } }
        }
        cached.value = token
        isLoaded = true
    }
}
