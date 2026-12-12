package com.xbot.network.endpoint

import arrow.core.Either
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDSA
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlin.io.encoding.Base64
import kotlinx.serialization.json.Json

internal class SignedConfigVerifier(
    private val json: Json,
    private val trustedKeys: Map<String, String> = TrustedEndpointKeys
) {
    suspend fun verify(signedConfig: String): EndpointConfig? = Either.catch {
        val envelope = json.decodeFromString<SignedEndpointConfig>(signedConfig)
        val publicKey = trustedKeys[envelope.keyId]?.let { Base64.decode(it) }
        val payload = Base64.decode(envelope.payload)
        if (publicKey != null && isSigned(publicKey, payload, Base64.decode(envelope.signature))) {
            json.decodeFromString<EndpointConfig>(payload.decodeToString()).normalizedOrNull()
        } else {
            null
        }
    }.getOrNull()

    private suspend fun isSigned(
        publicKey: ByteArray,
        payload: ByteArray,
        signature: ByteArray
    ): Boolean = CryptographyProvider.Default.get(ECDSA)
        .publicKeyDecoder(EC.Curve.P256)
        .decodeFromByteArray(EC.PublicKey.Format.DER, publicKey)
        .signatureVerifier(SHA256, ECDSA.SignatureFormat.DER)
        .tryVerifySignature(payload, signature)
}

internal val TrustedEndpointKeys: Map<String, String> = mapOf(
    "2026-12" to "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAExPrrVUo+M5IoZ53CVfgXDygfXlW6x+4rkfQd" +
        "A1oxJoZVvq38qsYP4eLR6Wy+irBlLrGIUoZ0KG3NYQMIn3Ufrg=="
)
