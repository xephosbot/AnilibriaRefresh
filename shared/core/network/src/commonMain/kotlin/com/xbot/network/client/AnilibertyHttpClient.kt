package com.xbot.network.client

import co.touchlab.kermit.Logger as KermitLogger
import com.xbot.network.Constants
import com.xbot.network.endpoint.EndpointRegistry
import com.xbot.network.endpoint.installEndpointRouting
import com.xbot.network.endpoint.isApiPath
import com.xbot.network.security.CertificatePinning
import com.xbot.network.security.CertificatePinningException
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger as KtorLogger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.accept
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

internal fun HttpClientConfig<*>.configureAnilibertyClient(
    json: Json,
    sessionStorage: Lazy<SessionStorage>,
    endpoints: EndpointRegistry,
    pinning: CertificatePinning,
    retryDelay: suspend (Long) -> Unit = { delay(it.milliseconds) }
) {
    expectSuccess = true

    defaultRequest {
        url(Constants.BASE_URL_API)
        contentType(ContentType.Application.Json)
        accept(ContentType.Application.Json)
    }

    install(ContentNegotiation) {
        json(json)
    }

    installEndpointRouting(endpoints)

    installRetry(endpoints, pinning, retryDelay)

    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
        socketTimeoutMillis = SOCKET_TIMEOUT_MS
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
    }

    Auth {
        // There is no refresh endpoint, and the default refresh-on-401 would resend a failed login.
        reAuthorizeOnResponse { false }
        bearer {
            cacheTokens = false
            loadTokens { sessionStorage.value.getToken() }
            sendWithoutRequest { request ->
                request.requiresAuth() &&
                    endpoints.isTrustedHost(request.url.host)
            }
        }
    }

    Logging {
        logger = object : KtorLogger {
            private val log = KermitLogger.withTag("Ktor")

            override fun log(message: String) = log.i { message }
        }
        level = LogLevel.INFO
    }

    ContentEncoding {
        gzip()
    }

    HttpResponseValidator {
        handleResponseExceptionWithRequest { exception, request ->
            val status = (exception as? ResponseException)?.response?.status?.value
            val host = request.url.host
            when {
                status != null && request.hasRejectedSession(
                    status
                ) -> sessionStorage.value.clearToken()

                exception.isPinningFailure() -> Unit

                // Darwin reports a refused server trust only as a cancelled request.
                pinning.wasRejected(host) -> throw CertificatePinningException(host, exception)

                status == null && exception.isConnectionFailure() && request.url.isApiPath() ->
                    endpoints.reportConnectionFailure(host)
            }
        }
    }
}

// The API answers 403 (not 401) without a token, so Ktor never retries with one: send it upfront.
private fun HttpRequestBuilder.requiresAuth(): Boolean {
    val path = url.encodedPath
    return OWN_ACCOUNT_PATH in path ||
        path.endsWith(LOGOUT_PATH) ||
        authenticatedReleasePaths.any { it.containsMatchIn(path) }
}

// Own-account routes have no permission 403s: a rejected token there means a dead session.
private fun HttpRequest.hasRejectedSession(status: Int): Boolean =
    (status == HttpStatusCode.Unauthorized.value || status == HttpStatusCode.Forbidden.value) &&
        headers[HttpHeaders.Authorization] != null &&
        OWN_ACCOUNT_PATH in url.encodedPath

private val authenticatedReleasePaths = listOf(
    Regex("""/anime/releases/\d+/rating$"""),
    Regex("""/anime/releases/[^/]+/episodes/timecodes$"""),
    Regex("""/anime/releases/episodes/[^/]+/timecode$"""),
    Regex("""/anime/releases/[^/]+/comments(/|$)""")
)

private const val OWN_ACCOUNT_PATH = "/accounts/users/me/"
private const val LOGOUT_PATH = "/accounts/users/auth/logout"

private const val CONNECT_TIMEOUT_MS = 10_000L
private const val SOCKET_TIMEOUT_MS = 15_000L
private const val REQUEST_TIMEOUT_MS = 30_000L
