package com.xbot.network.endpoint

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.test.runTest

class EndpointRegistryTest {

    private val bundled = EndpointConfig(
        version = 1,
        issuedAt = 1000,
        api = listOf("https://bundled.example"),
        images = listOf("https://bundled-img.example"),
        site = "https://bundled.example"
    )
    private val storage = FakeEndpointStorage()
    private val remote = FakeRemoteEndpointSource()

    private fun registry(now: Long = 0) = testEndpointRegistry(bundled, storage, remote, now = {
        now
    })

    @Test
    fun startsFromBundledConfig() = runTest {
        val registry = registry()

        registry.prepare()

        assertEquals(listOf("https://bundled.example"), registry.endpoints.value.api)
        assertEquals("https://bundled.example", registry.activeApiOrigin.value)
    }

    @Test
    fun newerSignedConfigIsAppliedAndSurvivesRestartOffline() = runTest {
        remote.configs = mapOf(remote.signedConfigUrls.first() to SignedValid)
        registry().refresh()

        remote.configs = emptyMap()
        val restarted = registry()
        restarted.prepare()

        assertEquals(
            listOf("https://mirror-a.example", "https://mirror-b.example"),
            restarted.endpoints.value.api
        )
        assertEquals(listOf("https://img.example"), restarted.endpoints.value.images)
        assertEquals("https://mirror-a.example", restarted.activeApiOrigin.value)
    }

    @Test
    fun tamperedPrimaryFallsBackToSecondSource() = runTest {
        val tampered = SignedValid.replace(""""key_id":"test"""", """"key_id":"evil"""")
        remote.configs =
            mapOf(remote.signedConfigUrls[0] to tampered, remote.signedConfigUrls[1] to SignedValid)
        val registry = registry()

        registry.refresh()

        assertEquals(remote.signedConfigUrls, remote.fetchedUrls)
        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)
    }

    @Test
    fun olderSignedConfigCannotRollBack() = runTest {
        remote.configs = mapOf(remote.signedConfigUrls.first() to SignedOld)
        val registry = registry()

        registry.refresh()

        assertEquals(listOf("https://bundled.example"), registry.endpoints.value.api)
    }

    @Test
    fun advertisedMirrorsAreAppendedAndInsecureOnesDropped() = runTest {
        remote.advertised =
            listOf("https://bundled.example", "https://advertised.example/", "http://plain.example")
        val registry = registry()

        registry.refresh()

        assertEquals(
            listOf("https://bundled.example", "https://advertised.example"),
            registry.endpoints.value.api
        )
        assertTrue(registry.isTrustedHost("advertised.example"))
        assertFalse(registry.isTrustedHost("plain.example"))
    }

    @Test
    fun newSignedConfigMovesOffMirrorTheBackendStillAdvertises() = runTest {
        remote.advertised = listOf("https://bundled.example")
        val registry = registry()
        registry.refresh()
        assertEquals("https://bundled.example", registry.activeApiOrigin.value)

        remote.configs = mapOf(remote.signedConfigUrls.first() to SignedValid)
        registry.refresh()

        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)
        assertEquals(
            listOf(
                "https://mirror-a.example",
                "https://mirror-b.example",
                "https://bundled.example"
            ),
            registry.endpoints.value.api
        )
    }

    @Test
    fun connectionFailureRotatesThroughMirrorsAndPersists() = runTest {
        remote.configs = mapOf(remote.signedConfigUrls.first() to SignedValid)
        val registry = registry()
        registry.refresh()

        registry.reportConnectionFailure("mirror-a.example")
        assertEquals("https://mirror-b.example", registry.activeApiOrigin.value)

        registry.reportConnectionFailure("mirror-a.example")
        assertEquals(
            "https://mirror-b.example",
            registry.activeApiOrigin.value,
            "stale report must be ignored"
        )

        registry.reportConnectionFailure("mirror-b.example")
        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)

        registry.reportConnectionFailure("mirror-a.example")
        val restarted = registry()
        restarted.prepare()
        assertEquals("https://mirror-b.example", restarted.activeApiOrigin.value)
    }

    @Test
    fun staleStateTriggersOneBackgroundRefresh() = runTest {
        remote.configs = mapOf(remote.signedConfigUrls.first() to SignedValid)
        val registry = registry(now = 7.hours.inWholeMilliseconds)

        registry.prepare()
        registry.prepare()

        assertEquals(1, remote.fetchedUrls.size)
        assertEquals("https://mirror-a.example", registry.activeApiOrigin.value)
        assertNotNull(storage.state)
    }

    @Test
    fun failedRefreshIsNotRetriedOnEveryRequest() = runTest {
        val registry = registry(now = 7.hours.inWholeMilliseconds)

        registry.prepare()
        registry.prepare()

        assertEquals(remote.signedConfigUrls, remote.fetchedUrls)
    }

    @Test
    fun trustsOnlyConfiguredHosts() = runTest {
        val registry = registry()

        assertTrue(registry.isTrustedHost("bundled.example"))
        assertTrue(registry.isTrustedHost("bundled-img.example"))
        assertFalse(registry.isTrustedHost("evil.example"))
    }
}
