package com.xbot.network.security

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlin.io.encoding.Base64

// Parsed by hand so every platform hashes the same bytes as OkHttp and openssl.
internal fun spkiSha256Pin(certificateDer: ByteArray): String? {
    val spki = subjectPublicKeyInfo(certificateDer) ?: return null
    val digest = CryptographyProvider.Default.get(SHA256).hasher().hashBlocking(spki)
    return "sha256/" + Base64.encode(digest)
}

// TBSCertificate: [0] version?, serial, signature, issuer, validity, subject, spki, ...
private fun subjectPublicKeyInfo(der: ByteArray): ByteArray? = runCatching {
    val certificate = DerElement.read(der, 0)
    val tbs = DerElement.read(der, certificate.contentStart)
    var offset = tbs.contentStart
    var element = DerElement.read(der, offset)
    if (element.tag == EXPLICIT_VERSION_TAG) {
        offset = element.end
        element = DerElement.read(der, offset)
    }
    repeat(SPKI_FIELD_INDEX) {
        offset = element.end
        element = DerElement.read(der, offset)
    }
    check(element.tag == SEQUENCE_TAG && element.end <= tbs.end)
    der.copyOfRange(element.start, element.end)
}.getOrNull()

private class DerElement(val tag: Int, val start: Int, val contentStart: Int, val end: Int) {
    companion object {
        fun read(der: ByteArray, start: Int): DerElement {
            val tag = der[start].toInt() and BYTE_MASK
            var offset = start + 1
            val first = der[offset++].toInt() and BYTE_MASK
            val length = if (first and LONG_FORM_FLAG == 0) {
                first
            } else {
                val count = first and LONG_FORM_FLAG.inv() and BYTE_MASK
                check(count in 1..MAX_LENGTH_BYTES)
                var value = 0
                repeat(count) {
                    value =
                        (value shl Byte.SIZE_BITS) or (der[offset++].toInt() and BYTE_MASK)
                }
                value
            }
            val end = offset + length
            check(length >= 0 && end <= der.size)
            return DerElement(tag, start, offset, end)
        }
    }
}

private const val SEQUENCE_TAG = 0x30
private const val EXPLICIT_VERSION_TAG = 0xA0
private const val SPKI_FIELD_INDEX = 5
private const val BYTE_MASK = 0xFF
private const val LONG_FORM_FLAG = 0x80
private const val MAX_LENGTH_BYTES = 3
