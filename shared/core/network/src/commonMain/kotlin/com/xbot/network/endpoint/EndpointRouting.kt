package com.xbot.network.endpoint

import com.xbot.network.Constants
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.encodedPath

// Install before Auth: its token check must see the rewritten host.
internal fun HttpClientConfig<*>.installEndpointRouting(registry: EndpointRegistry) {
    install(
        createClientPlugin("EndpointRouting") {
            onRequest { request, _ ->
                // Coil shares this client: only API calls are routed; images use `Endpoints.images`.
                if (request.url.host == canonicalApi.host && request.url.isApiPath()) {
                    registry.prepare()
                    request.url.pointTo(registry.activeApiOrigin.value)
                }
            }
        }
    )
}

internal fun URLBuilder.pointTo(origin: String) {
    val target = Url(origin)
    protocol = target.protocol
    host = target.host
    port = target.specifiedPort
}

internal fun URLBuilder.isApiPath(): Boolean = encodedPath.startsWith(canonicalApi.encodedPath)

internal fun Url.isApiPath(): Boolean = encodedPath.startsWith(canonicalApi.encodedPath)

private val canonicalApi = Url(Constants.BASE_URL_API)
