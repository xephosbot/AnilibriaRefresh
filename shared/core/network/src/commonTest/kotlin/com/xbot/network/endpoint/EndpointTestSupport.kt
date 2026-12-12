// Signed base64 fixtures cannot be wrapped without breaking them.
@file:Suppress("MaxLineLength", "ktlint:standard:max-line-length")

package com.xbot.network.endpoint

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json

internal val testJson = Json { ignoreUnknownKeys = true }

// Throwaway key pair generated for these tests only; its private half was never stored.
internal const val TEST_KEY_ID = "test"
internal const val TEST_PUBLIC_KEY =
    "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEtLp5JOwp1eAQjaZhEXhLHmUsBHOxYUNypc8AgYvBZWnrvyp3eXt75tWIe5Wm6PfHS84ZB8BQnnX1xBhnqxHnfQ=="

internal fun envelope(payload: String, signature: String, keyId: String = TEST_KEY_ID) =
    """{"key_id":"$keyId","payload":"$payload","signature":"$signature"}"""

internal val SignedValid = envelope(
    payload = "eyJ2ZXJzaW9uIjoxLCJpc3N1ZWRfYXQiOjIwMDAsImFwaSI6WyJodHRwczovL21pcnJvci1hLmV4YW1wbGUiLCJodHRwczovL21pcnJvci1iLmV4YW1wbGUiXSwiaW1hZ2VzIjpbImh0dHBzOi8vaW1nLmV4YW1wbGUiXSwic2l0ZSI6Imh0dHBzOi8vc2l0ZS5leGFtcGxlIn0=",
    signature = "MEUCIQC12jpIZoaaISE6oVH3cKqKr3rLx6i4QBF4YNRFNufe1wIgIDl/LXLqN3AltZzcSd8vwKp4hDNMlMfTvhkTa8eZrv8="
)

internal val SignedOld = envelope(
    payload = "eyJ2ZXJzaW9uIjoxLCJpc3N1ZWRfYXQiOjUwMCwiYXBpIjpbImh0dHBzOi8vbWlycm9yLW9sZC5leGFtcGxlIl0sImltYWdlcyI6WyJodHRwczovL2ltZy5leGFtcGxlIl0sInNpdGUiOiJodHRwczovL3NpdGUuZXhhbXBsZSJ9",
    signature = "MEUCIFJ7gYNgDSd6Eha2TV7VzUHTFqfttESowj/D/cNGKhURAiEAuMBEyhDKP+jyW83rGSgFj8gfhNZ3un/jlNQeK7f+yzA="
)

internal val SignedHttp = envelope(
    payload = "eyJ2ZXJzaW9uIjoxLCJpc3N1ZWRfYXQiOjMwMDAsImFwaSI6WyJodHRwOi8vaW5zZWN1cmUuZXhhbXBsZSJdLCJpbWFnZXMiOlsiaHR0cHM6Ly9pbWcuZXhhbXBsZSJdLCJzaXRlIjoiaHR0cHM6Ly9zaXRlLmV4YW1wbGUifQ==",
    signature = "MEUCIG9C+uNiZWFvlr5f1SOrpN5gYa/yna1BqR37j7JIGRm6AiEAu6eAdK9hFpqCaitDSiyY+u2D95CHSv26KHROopJ14Po="
)

internal val SignedV2 = envelope(
    payload = "eyJ2ZXJzaW9uIjoyLCJpc3N1ZWRfYXQiOjMwMDAsImFwaSI6WyJodHRwczovL21pcnJvci1hLmV4YW1wbGUiXSwiaW1hZ2VzIjpbImh0dHBzOi8vaW1nLmV4YW1wbGUiXSwic2l0ZSI6Imh0dHBzOi8vc2l0ZS5leGFtcGxlIn0=",
    signature = "MEQCICpv7pDlvGnBESX7852BTGDn9lyQwY7AofWu9gsZMyTEAiBOhaohYyLZnTLvXer8ALFYYJr9PLks8dpXobPf7z4ACA=="
)

internal val testVerifier = SignedConfigVerifier(testJson, mapOf(TEST_KEY_ID to TEST_PUBLIC_KEY))

internal class FakeEndpointStorage(var state: String? = null) : EndpointStorage {
    override suspend fun read(): String? = state

    override suspend fun write(state: String) {
        this.state = state
    }
}

internal class FakeRemoteEndpointSource(var configs: Map<String, String?> = emptyMap(), var advertised: List<String>? = null) : RemoteEndpointSource {
    val fetchedUrls = mutableListOf<String>()
    override val signedConfigUrls =
        listOf("https://config-1.example/endpoints.json", "https://config-2.example/endpoints.json")

    override suspend fun fetchSignedConfig(url: String): String? {
        fetchedUrls += url
        return configs[url]
    }

    override suspend fun fetchAdvertisedOrigins(): List<String>? = advertised
}

internal fun testEndpointRegistry(bundled: EndpointConfig = EndpointConfig.Bundled, storage: EndpointStorage = FakeEndpointStorage(), remote: RemoteEndpointSource = FakeRemoteEndpointSource(), scope: CoroutineScope = CoroutineScope(Dispatchers.Unconfined), now: () -> Long = { 0L }) = EndpointRegistry(
    storage = storage,
    verifier = testVerifier,
    remote = remote,
    json = testJson,
    scope = scope,
    bundled = bundled,
    now = now
)
