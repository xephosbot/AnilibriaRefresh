package com.xbot.network.security

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import platform.CoreFoundation.CFArrayGetCount
import platform.CoreFoundation.CFArrayGetValueAtIndex
import platform.CoreFoundation.CFDataGetBytePtr
import platform.CoreFoundation.CFDataGetLength
import platform.CoreFoundation.CFRelease
import platform.Foundation.NSURLAuthenticationChallenge
import platform.Foundation.NSURLAuthenticationMethodServerTrust
import platform.Foundation.NSURLCredential
import platform.Foundation.NSURLSessionAuthChallengeCancelAuthenticationChallenge
import platform.Foundation.NSURLSessionAuthChallengeDisposition
import platform.Foundation.NSURLSessionAuthChallengePerformDefaultHandling
import platform.Foundation.NSURLSessionAuthChallengeUseCredential
import platform.Foundation.credentialForTrust
import platform.Foundation.serverTrust
import platform.Security.SecCertificateCopyData
import platform.Security.SecCertificateRef
import platform.Security.SecTrustCopyCertificateChain
import platform.Security.SecTrustEvaluateWithError
import platform.Security.SecTrustRef

// Pins are checked only after SecTrustEvaluateWithError, on the evaluated chain.
@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal fun CertificatePinning.handleServerTrust(
    challenge: NSURLAuthenticationChallenge,
    completionHandler: (NSURLSessionAuthChallengeDisposition, NSURLCredential?) -> Unit
) {
    val space = challenge.protectionSpace
    val trust = space.serverTrust
    val host = space.host
    if (space.authenticationMethod != NSURLAuthenticationMethodServerTrust || trust == null ||
        !isPinned(host)
    ) {
        completionHandler(NSURLSessionAuthChallengePerformDefaultHandling, null)
        return
    }
    if (!SecTrustEvaluateWithError(trust, null)) {
        completionHandler(NSURLSessionAuthChallengePerformDefaultHandling, null)
        return
    }
    when (verify(host, trust.evaluatedChainDer())) {
        CertificatePinning.Verdict.REJECTED ->
            completionHandler(NSURLSessionAuthChallengeCancelAuthenticationChallenge, null)

        else ->
            completionHandler(
                NSURLSessionAuthChallengeUseCredential,
                NSURLCredential.credentialForTrust(trust)
            )
    }
}

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
private fun SecTrustRef.evaluatedChainDer(): List<ByteArray> {
    val chain = SecTrustCopyCertificateChain(this) ?: return emptyList()
    try {
        return (0 until CFArrayGetCount(chain)).mapNotNull { index ->
            val certificate: SecCertificateRef =
                CFArrayGetValueAtIndex(chain, index)?.reinterpret() ?: return@mapNotNull null
            val data = SecCertificateCopyData(certificate) ?: return@mapNotNull null
            try {
                CFDataGetBytePtr(data)?.readBytes(CFDataGetLength(data).toInt())
            } finally {
                CFRelease(data)
            }
        }
    } finally {
        CFRelease(chain)
    }
}
