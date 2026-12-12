package com.xbot.network.security

import android.net.http.X509TrustManagerExtensions
import arrow.core.Either
import arrow.core.getOrElse
import com.xbot.network.security.CertificatePinning.Verdict
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.util.Collections
import java.util.WeakHashMap
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.Response

// Network interceptor: runs after the handshake, before the token is written.
internal class CertificatePinningInterceptor(private val pinning: CertificatePinning) :
    Interceptor {

    private val trustManagerExtensions by lazy {
        val factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        factory.init(null as KeyStore?)
        X509TrustManagerExtensions(
            factory.trustManagers.filterIsInstance<X509TrustManager>().first()
        )
    }

    // A connection is checked once per pinning config, not on every request it carries.
    private val verifiedConnections = Collections.synchronizedMap(WeakHashMap<Connection, Any>())

    override fun intercept(chain: Interceptor.Chain): Response {
        val host = chain.request().url.host
        val connection = chain.connection()
        val handshake = connection?.handshake()
        val isVerified = verifiedConnections[connection] === pinning.configIdentity
        if (handshake != null && !isVerified && pinning.isPinned(host)) {
            val chainDer = validatedChain(handshake.peerCertificates, host)
            if (pinning.verify(host, chainDer) == Verdict.REJECTED) {
                throw CertificatePinningException(host)
            }
            verifiedConnections[connection] = pinning.configIdentity
        }
        return chain.proceed(chain.request())
    }

    // OkHttp's own AndroidCertificateChainCleaner passes "RSA" too: Android ignores authType here.
    private fun validatedChain(
        peer: List<java.security.cert.Certificate>,
        host: String
    ): List<ByteArray> = Either.catch {
        val served = peer.filterIsInstance<X509Certificate>().toTypedArray()
        trustManagerExtensions.checkServerTrusted(served, "RSA", host).map { it.encoded }
    }.getOrElse { emptyList() }
}
