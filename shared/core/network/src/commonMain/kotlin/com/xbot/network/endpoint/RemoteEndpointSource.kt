package com.xbot.network.endpoint

import arrow.core.Either
import com.xbot.network.models.dto.AppStatusDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

internal interface RemoteEndpointSource {
    val signedConfigUrls: List<String>

    suspend fun fetchSignedConfig(url: String): String?

    suspend fun fetchAdvertisedOrigins(): List<String>?
}

internal class HttpRemoteEndpointSource(
    private val client: Lazy<HttpClient>,
    override val signedConfigUrls: List<String> = SignedConfigUrls
) : RemoteEndpointSource {

    override suspend fun fetchSignedConfig(url: String): String? = attempt {
        client.value.get(url).bodyAsText()
    }

    override suspend fun fetchAdvertisedOrigins(): List<String>? = attempt {
        client.value.get(APP_STATUS_PATH).body<AppStatusDto>().availableApiEndpoints
    }

    private suspend fun <T> attempt(block: suspend () -> T): T? =
        Either.catch { block() }.getOrNull()
}

// Two CDNs for one file: raw.githubusercontent.com is periodically throttled in Russia.
private val SignedConfigUrls = listOf(
    "https://raw.githubusercontent.com/xephosbot/AnilibriaRefresh/main/$CONFIG_PATH",
    "https://cdn.jsdelivr.net/gh/xephosbot/AnilibriaRefresh@main/$CONFIG_PATH"
)

private const val CONFIG_PATH = "remote-config/endpoints.json"

private const val APP_STATUS_PATH = "app/status"
