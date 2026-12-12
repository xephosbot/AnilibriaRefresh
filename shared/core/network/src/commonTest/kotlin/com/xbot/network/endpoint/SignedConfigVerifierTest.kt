package com.xbot.network.endpoint

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class SignedConfigVerifierTest {

    @Test
    fun acceptsValidSignature() = runTest {
        val config = testVerifier.verify(SignedValid)

        assertEquals(2000, config?.issuedAt)
        assertEquals(listOf("https://mirror-a.example", "https://mirror-b.example"), config?.api)
    }

    @Test
    fun rejectsPayloadSwappedUnderAnotherSignature() = runTest {
        val payloadOfOld = SignedOld.substringAfter(""""payload":"""").substringBefore('"')
        val signatureOfValid = SignedValid.substringAfter(""""signature":"""").substringBefore('"')

        assertNull(testVerifier.verify(envelope(payloadOfOld, signatureOfValid)))
    }

    @Test
    fun rejectsUnknownKeyId() = runTest {
        val payload = SignedValid.substringAfter(""""payload":"""").substringBefore('"')
        val signature = SignedValid.substringAfter(""""signature":"""").substringBefore('"')

        assertNull(testVerifier.verify(envelope(payload, signature, keyId = "2026-12")))
    }

    @Test
    fun rejectsInsecureOriginEvenWhenSigned() = runTest {
        assertNull(testVerifier.verify(SignedHttp))
    }

    @Test
    fun rejectsUnsupportedSchemaVersion() = runTest {
        assertNull(testVerifier.verify(SignedV2))
    }

    @Test
    fun rejectsGarbage() = runTest {
        assertNull(testVerifier.verify("<html>rate limited</html>"))
        assertNull(testVerifier.verify("""{"key_id":"test","payload":"!!","signature":"??"}"""))
    }

    @Test
    fun normalizesOrigins() {
        assertEquals("https://a.example", normalizeOrigin("https://a.example/"))
        assertEquals("https://a.example:8443", normalizeOrigin(" https://a.example:8443 "))
        assertNull(normalizeOrigin("http://a.example"))
        assertNull(normalizeOrigin("https://a.example/api/v1/"))
        assertNull(normalizeOrigin("not a url"))
    }
}
