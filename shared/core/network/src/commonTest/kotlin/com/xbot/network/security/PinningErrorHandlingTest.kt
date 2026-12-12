package com.xbot.network.security

import com.xbot.common.error.ErrorCode
import com.xbot.network.Constants
import com.xbot.network.api.createReleasesApi
import com.xbot.network.client.EitherConverterFactory
import com.xbot.network.client.FakeSessionStorage
import com.xbot.network.client.configureAnilibertyClient
import com.xbot.network.endpoint.EndpointConfig
import com.xbot.network.endpoint.testEndpointRegistry
import com.xbot.network.endpoint.testJson
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.request.HttpRequestData
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException

class PinningErrorHandlingTest {

    private val registry = testEndpointRegistry(
        bundled = EndpointConfig(
            version = 1,
            issuedAt = 1000,
            api = listOf("https://mirror-a.example", "https://mirror-b.example"),
            images = listOf("https://img.example"),
            site = "https://mirror-a.example"
        )
    )
    private val pinning = CertificatePinning(
        config = {
            PinningConfig(
                PinningMode.ENFORCE,
                Long.MAX_VALUE,
                listOf(PinSet(listOf("*.example"), listOf(GTS_ROOT_R4_PIN)))
            )
        }
    )
    private val requests = mutableListOf<HttpRequestData>()
    private var failure: (
        HttpRequestData
    ) -> Throwable = { CertificatePinningException(it.url.host) }

    private val api = Ktorfit.Builder()
        .baseUrl(Constants.BASE_URL_API)
        .httpClient(
            HttpClient(
                MockEngine { request ->
                    requests += request
                    throw failure(request)
                }
            ) {
                configureAnilibertyClient(
                    json = testJson,
                    sessionStorage = lazyOf(FakeSessionStorage()),
                    endpoints = registry,
                    pinning = pinning,
                    retryDelay = {}
                )
            }
        )
        .converterFactories(EitherConverterFactory())
        .build()
        .createReleasesApi()

    @Test
    fun interceptorRejectionIsInsecureAndNeitherRetriedNorFailedOver() = runTest {
        val error = api.getLatestReleases(limit = 1).leftOrNull()

        assertEquals(ErrorCode.INSECURE_CONNECTION, error?.code)
        assertFalse(assertNotNull(error).isRetryable)
        assertEquals(1, requests.size)
        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)
    }

    @Test
    fun cancelledChallengeOnRejectedHostIsReportedAsInsecure() = runTest {
        pinning.verify("mirror-a.example", listOf(Base64.decode(ISRG_ROOT_X1_DER)))
        failure = { IOException("NSURLErrorDomain Code=-999 cancelled") }

        val error = api.getLatestReleases(limit = 1).leftOrNull()

        assertEquals(ErrorCode.INSECURE_CONNECTION, error?.code)
        assertEquals(1, requests.size)
        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)
    }
}
