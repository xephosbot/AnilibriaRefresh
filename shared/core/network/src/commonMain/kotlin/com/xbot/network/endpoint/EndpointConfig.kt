package com.xbot.network.endpoint

import com.xbot.network.security.BundledPinning
import com.xbot.network.security.PinningConfig
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class EndpointConfig(
    @SerialName("version") val version: Int,
    @SerialName("issued_at") val issuedAt: Long,
    @SerialName("api") val api: List<String>,
    @SerialName("images") val images: List<String>,
    @SerialName("site") val site: String,
    @SerialName("pinning") val pinning: PinningConfig? = null
) {
    // An invalid pinning block only disables pinning; the endpoints themselves still apply.
    fun normalizedOrNull(): EndpointConfig? {
        if (version != SUPPORTED_VERSION) return null
        val api = api.mapNotNull(::normalizeOrigin).distinct()
        val images = images.mapNotNull(::normalizeOrigin).distinct()
        val site = normalizeOrigin(site)
        return if (api.isEmpty() || images.isEmpty() || site == null) {
            null
        } else {
            copy(api = api, images = images, site = site, pinning = pinning?.normalizedOrNull())
        }
    }

    fun toEndpoints(extraApi: List<String> = emptyList()) =
        Endpoints(api = (api + extraApi).distinct(), images = images, site = site)

    companion object {
        const val SUPPORTED_VERSION = 1

        // Keep in sync with remote-config/endpoints.payload.json when shipping new defaults.
        val Bundled = EndpointConfig(
            version = SUPPORTED_VERSION,
            issuedAt = 1_797_106_635,
            api = listOf(
                "https://aniliberty.top",
                "https://anilibria.top",
                "https://api.anilibria.app"
            ),
            images = listOf(
                "https://aniliberty.top",
                "https://cdn.anilibria.top",
                "https://anilibria.top"
            ),
            site = "https://aniliberty.top",
            pinning = BundledPinning
        )
    }
}

@Serializable
internal data class SignedEndpointConfig(
    @SerialName("key_id") val keyId: String,
    @SerialName("payload") val payload: String,
    @SerialName("signature") val signature: String
)

@Serializable
internal data class PersistedEndpointState(
    @SerialName("signed_config") val signedConfig: String? = null,
    @SerialName("advertised_api") val advertisedApi: List<String> = emptyList(),
    @SerialName("active_api") val activeApi: String? = null,
    @SerialName("refreshed_at") val refreshedAtMillis: Long = 0
)

// Only bare https origins: they decide where the bearer token goes.
internal fun normalizeOrigin(value: String): String? {
    val url = runCatching { Url(value.trim()) }.getOrNull()
    val isBareOrigin = url != null &&
        url.encodedPath.trimEnd('/').isEmpty() && url.parameters.isEmpty() && url.fragment.isEmpty()
    return when {
        url == null || !isBareOrigin -> null
        url.protocol != URLProtocol.HTTPS || url.host.isBlank() -> null
        url.specifiedPort in setOf(0, URLProtocol.HTTPS.defaultPort) -> "https://${url.host}"
        else -> "https://${url.host}:${url.specifiedPort}"
    }
}
