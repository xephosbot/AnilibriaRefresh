package com.xbot.network.client

import com.xbot.network.security.CertificatePinning
import com.xbot.network.security.CertificatePinningInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp

internal actual fun createPlatformHttpClient(
    pinning: CertificatePinning,
    configure: HttpClientConfig<*>.() -> Unit
): HttpClient = HttpClient(OkHttp) {
    engine {
        addNetworkInterceptor(CertificatePinningInterceptor(pinning))
    }
    configure()
}
