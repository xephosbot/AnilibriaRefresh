package com.xbot.network.security

import com.xbot.network.endpoint.EndpointConfig
import com.xbot.network.security.CertificatePinning.Verdict
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CertificatePinningTest {

    private val gtsRoot = Base64.decode(GTS_ROOT_R4_DER)
    private val isrgRoot = Base64.decode(ISRG_ROOT_X1_DER)
    private val rogueCertificate = byteArrayOf(0x30, 0x03, 0x02, 0x01, 0x00)

    private fun pinning(
        mode: PinningMode = PinningMode.ENFORCE,
        expiresAt: Long = 2_000,
        hosts: List<String> = listOf("example.top", "*.example.top"),
        pins: List<String> = listOf(GTS_ROOT_R4_PIN),
        now: Long = 1_000
    ) = CertificatePinning(config = {
        PinningConfig(mode, expiresAt, listOf(PinSet(hosts, pins)))
    }, nowSeconds = { now })

    @Test
    fun hashesSubjectPublicKeyInfoLikeOpenSsl() {
        assertEquals(GTS_ROOT_R4_PIN, spkiSha256Pin(gtsRoot))
        assertEquals(ISRG_ROOT_X1_PIN, spkiSha256Pin(isrgRoot))
        assertNull(spkiSha256Pin(rogueCertificate))
        assertNull(spkiSha256Pin(ByteArray(0)))
    }

    @Test
    fun chainReachingPinnedRootMatches() {
        assertEquals(
            Verdict.MATCHED,
            pinning().verify("example.top", listOf(rogueCertificate, gtsRoot))
        )
    }

    @Test
    fun foreignChainIsRejectedInEnforceMode() {
        val pinning = pinning()

        assertEquals(Verdict.REJECTED, pinning.verify("api.example.top", listOf(isrgRoot)))
        assertTrue(pinning.wasRejected("api.example.top"))

        assertEquals(Verdict.MATCHED, pinning.verify("api.example.top", listOf(gtsRoot)))
        assertFalse(pinning.wasRejected("api.example.top"))
    }

    @Test
    fun foreignChainIsOnlyReportedInReportMode() {
        val pinning = pinning(mode = PinningMode.REPORT)

        assertEquals(Verdict.REPORTED, pinning.verify("example.top", listOf(isrgRoot)))
        assertFalse(pinning.wasRejected("example.top"))
    }

    @Test
    fun offModeAndExpiredPinsDisableChecks() {
        assertEquals(
            Verdict.UNPINNED,
            pinning(mode = PinningMode.OFF).verify("example.top", listOf(isrgRoot))
        )
        assertEquals(Verdict.UNPINNED, pinning(now = 2_000).verify("example.top", listOf(isrgRoot)))
    }

    @Test
    fun wildcardCoversExactlyOneLabel() {
        val pinning = pinning()

        assertTrue(pinning.isPinned("example.top"))
        assertTrue(pinning.isPinned("CDN.example.top"))
        assertFalse(pinning.isPinned("a.b.example.top"))
        assertFalse(pinning.isPinned("notexample.top"))
        assertFalse(pinning.isPinned("raw.githubusercontent.com"))
    }

    @Test
    fun malformedPinningIsDroppedButEndpointsSurvive() {
        val config = EndpointConfig.Bundled.copy(
            pinning = PinningConfig(
                PinningMode.ENFORCE,
                2_000,
                listOf(PinSet(listOf("example.top"), listOf("md5/abc")))
            )
        ).normalizedOrNull()

        assertNotNull(config)
        assertNull(config.pinning)
        assertEquals(EndpointConfig.Bundled.api, config.api)
    }

    @Test
    fun bundledPinsAreWellFormedAndCoverEveryMirror() {
        val bundled = assertNotNull(BundledPinning.normalizedOrNull())
        val pinning = CertificatePinning(config = { bundled }, nowSeconds = { 0 })

        (EndpointConfig.Bundled.api + EndpointConfig.Bundled.images).forEach { origin ->
            assertTrue(pinning.isPinned(origin.removePrefix("https://")), origin)
        }
        assertEquals(Verdict.MATCHED, pinning.verify("aniliberty.top", listOf(gtsRoot)))
        assertEquals(Verdict.MATCHED, pinning.verify("cdn.anilibria.top", listOf(isrgRoot)))
    }
}
