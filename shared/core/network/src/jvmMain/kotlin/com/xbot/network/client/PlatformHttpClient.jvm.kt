package com.xbot.network.client

import com.xbot.network.security.CertificatePinning
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.cio.CIO

// CIO's TLS trust hook never learns the host, so desktop relies on the OS trust store alone.
internal actual fun createPlatformHttpClient(
    @Suppress("UNUSED_PARAMETER") pinning: CertificatePinning,
    configure: HttpClientConfig<*>.() -> Unit
): HttpClient = HttpClient(CIO) { configure() }
