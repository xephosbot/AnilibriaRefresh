package com.xbot.network.endpoint

import arrow.core.Either
import com.xbot.common.error.ErrorCode
import com.xbot.network.Constants
import com.xbot.network.api.createAuthApi
import com.xbot.network.api.createReleasesApi
import com.xbot.network.client.EitherConverterFactory
import com.xbot.network.client.FakeSessionStorage
import com.xbot.network.client.configureAnilibertyClient
import com.xbot.network.models.requests.LoginRequest
import com.xbot.network.security.CertificatePinning
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException

class EndpointRoutingTest {

    private val registry = testEndpointRegistry(
        bundled = EndpointConfig(
            version = 1,
            issuedAt = 1000,
            api = listOf("https://mirror-a.example", "https://mirror-b.example"),
            images = listOf("https://img.example"),
            site = "https://mirror-a.example"
        )
    )
    private val blockedHosts = mutableSetOf<String>()
    private val requests = mutableListOf<HttpRequestData>()

    private val client = HttpClient(
        MockEngine { request ->
            requests += request
            if (request.url.host in blockedHosts) throw IOException("Connection reset by peer")
            respond("[]", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }
    ) {
        configureAnilibertyClient(
            json = testJson,
            sessionStorage = lazyOf(FakeSessionStorage(initialToken = "token")),
            endpoints = registry,
            pinning = CertificatePinning(config = { null }),
            retryDelay = {}
        )
    }

    private val ktorfit = Ktorfit.Builder()
        .baseUrl(Constants.BASE_URL_API)
        .httpClient(client)
        .converterFactories(EitherConverterFactory())
        .build()

    @Test
    fun apiRequestsGoToActiveMirror() = runTest {
        ktorfit.createReleasesApi().getLatestReleases(limit = 1)

        assertEquals("mirror-a.example", requests.single().url.host)
        assertEquals("/api/v1/anime/releases/latest", requests.single().url.encodedPath)
    }

    @Test
    fun blockedMirrorIsRetriedOnNextOneAndRemembered() = runTest {
        blockedHosts += "mirror-a.example"
        val api = ktorfit.createReleasesApi()

        val result = api.getLatestReleases(limit = 1)
        api.getLatestReleases(limit = 1)

        assertEquals(Either.Right(emptyList()), result)
        assertEquals(
            listOf("mirror-a.example", "mirror-b.example", "mirror-b.example"),
            requests.map {
                it.url.host
            }
        )
        assertEquals("https://mirror-b.example", registry.activeApiOrigin.value)
    }

    @Test
    fun failedPostSwitchesMirrorForNextRequestWithoutResending() = runTest {
        blockedHosts += "mirror-a.example"

        val error = ktorfit.createAuthApi().login(LoginRequest("user", "password")).leftOrNull()
        ktorfit.createReleasesApi().getLatestReleases(limit = 1)

        assertEquals(ErrorCode.NO_CONNECTION, error?.code)
        assertEquals(listOf("mirror-a.example", "mirror-b.example"), requests.map { it.url.host })
    }

    @Test
    fun foreignHostsAreNotRoutedAndGetNoToken() = runTest {
        client.get("https://evil.example/api/v1/accounts/users/me/profile")

        assertEquals("evil.example", requests.single().url.host)
        assertNull(requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun ownAccountRequestToMirrorCarriesToken() = runTest {
        client.get("accounts/users/me/favorites/ids")

        assertEquals("mirror-a.example", requests.single().url.host)
        assertEquals("Bearer token", requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun imageRequestsOnCanonicalHostAreNotRouted() = runTest {
        client.get("https://aniliberty.top/storage/releases/posters/1/poster.webp")

        assertEquals("aniliberty.top", requests.single().url.host)
    }

    @Test
    fun failingImageDoesNotSwitchApiMirror() = runTest {
        blockedHosts += "mirror-a.example"

        val _ = runCatching {
            client.get("https://mirror-a.example/storage/releases/posters/1/poster.webp")
        }

        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)
    }
}
