package com.xbot.network.client

import com.xbot.network.security.CertificatePinning
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

internal expect fun createPlatformHttpClient(
    pinning: CertificatePinning,
    configure: HttpClientConfig<*>.() -> Unit
): HttpClient
