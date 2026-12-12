package com.xbot.data.repository

import com.xbot.common.DispatcherProvider
import com.xbot.data.datasource.SecureTokenStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class DefaultSessionStorageTest {

    @Test
    fun readsTheStoredTokenOnceAndCachesIt() = runTest {
        val store = FakeTokenStore(stored = "persisted")
        val storage = storage(store)

        assertEquals("persisted", storage.token.first())
        assertEquals("persisted", storage.getToken()?.accessToken)
        assertEquals(1, store.reads)
    }

    @Test
    fun saveAndClearReachTheStoreAndTheFlow() = runTest {
        val store = FakeTokenStore(stored = null)
        val storage = storage(store)

        storage.saveToken("fresh")
        assertEquals("fresh", store.stored)
        assertEquals("fresh", storage.token.first())

        storage.clearToken()
        assertNull(store.stored)
        assertNull(storage.token.first())
        assertNull(storage.getToken())
    }

    @Test
    fun unreadableStoreMeansSignedOut() = runTest {
        val storage = storage(FakeTokenStore(stored = "x", failReads = true))

        assertNull(storage.token.first())
    }

    @Test
    fun failedWriteStillKeepsTheSessionInMemory() = runTest {
        val store = FakeTokenStore(stored = null, failWrites = true)
        val storage = storage(store)

        storage.saveToken("fresh")

        assertEquals("fresh", storage.getToken()?.accessToken)
        assertNull(store.stored)
    }

    private fun TestScope.storage(store: SecureTokenStore) = DefaultSessionStorage(
        store,
        SingleDispatcherProvider(StandardTestDispatcher(testScheduler))
    )
}

private class FakeTokenStore(
    var stored: String?,
    private val failReads: Boolean = false,
    private val failWrites: Boolean = false
) : SecureTokenStore {
    var reads = 0

    override suspend fun read(): String? {
        reads++
        check(!failReads) { "keystore unavailable" }
        return stored
    }

    override suspend fun write(token: String?) {
        check(!failWrites) { "keystore unavailable" }
        stored = token
    }
}

private class SingleDispatcherProvider(dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main = dispatcher
    override val io = dispatcher
    override val default = dispatcher
    override val unconfined = dispatcher
}
