package com.xbot.network.client

import com.xbot.network.security.CertificatePinning
import com.xbot.network.security.handleServerTrust
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.darwin.Darwin

internal actual fun createPlatformHttpClient(
    pinning: CertificatePinning,
    configure: HttpClientConfig<*>.() -> Unit
): HttpClient = HttpClient(Darwin) {
    engine {
        handleChallenge { _, _, challenge, completionHandler ->
            pinning.handleServerTrust(challenge, completionHandler)
        }
    }
    configure()
}
