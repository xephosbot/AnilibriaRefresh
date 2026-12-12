package com.xbot.data.datasource

import arrow.core.Either
import co.touchlab.kermit.Logger
import com.github.javakeyring.Keyring

// macOS Keychain, Windows Credential Manager, Secret Service or KWallet on Linux.
internal class KeyringTokenStore : SecureTokenStore {

    private val log = Logger.withTag("Session")

    private val keyring: Keyring? by lazy {
        Either.catch { Keyring.create() }
            .onLeft { log.w(it) { "No OS keyring, the session lasts until the app quits" } }
            .getOrNull()
    }

    @Volatile
    private var inMemoryToken: String? = null

    // java-keyring reports a missing entry as an exception, like any other failure.
    override suspend fun read(): String? = keyring
        ?.let { ring -> Either.catch { ring.getPassword(SERVICE, ACCOUNT) }.getOrNull() }
        ?: inMemoryToken

    override suspend fun write(token: String?) {
        inMemoryToken = token
        val ring = keyring ?: return
        if (token == null) {
            val _ = Either.catch { ring.deletePassword(SERVICE, ACCOUNT) }
        } else {
            ring.setPassword(SERVICE, ACCOUNT, token)
        }
    }
}

private const val SERVICE = "Aniliberty Refresh"
private const val ACCOUNT = "session"
