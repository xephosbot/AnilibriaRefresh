package com.xbot.network.client

import com.xbot.network.endpoint.EndpointRegistry
import com.xbot.network.endpoint.isApiPath
import com.xbot.network.endpoint.pointTo
import com.xbot.network.security.CertificatePinning
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.utils.unwrapCancellationException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException

internal fun HttpClientConfig<*>.installRetry(
    endpoints: EndpointRegistry,
    pinning: CertificatePinning,
    delay: suspend (Long) -> Unit
) {
    install(HttpRequestRetry) {
        maxRetries = MAX_RETRIES
        retryIf { request, response ->
            request.method in idempotentMethods &&
                response.isTransientFailure()
        }
        retryOnExceptionIf { request, cause ->
            request.method in idempotentMethods &&
                cause.isTransientFailure() &&
                !pinning.wasRejected(request.url.host)
        }
        exponentialDelay(
            base = BACKOFF_BASE,
            baseDelayMs = BASE_DELAY_MS,
            maxDelayMs = MAX_DELAY_MS,
            randomizationMs = JITTER_MS,
            respectRetryAfterHeader = true
        )
        delay(delay)
        modifyRequest { request ->
            // Every mirror is the same backend: retry an unreachable domain on the next one.
            val isApiRequest = request.url.isApiPath() && endpoints.isApiHost(request.url.host)
            if (cause?.isConnectionFailure() == true && isApiRequest) {
                endpoints.reportConnectionFailure(request.url.host)
                request.url.pointTo(endpoints.activeApiOrigin.value)
            }
        }
    }
}

private fun HttpResponse.isTransientFailure(): Boolean = when (status) {
    HttpStatusCode.TooManyRequests ->
        (headers[HttpHeaders.RetryAfter]?.toLongOrNull() ?: Long.MAX_VALUE) <=
            MAX_RETRY_AFTER_SECONDS

    HttpStatusCode.RequestTimeout -> true

    else -> status.value.isTransientServerStatus()
}

// A whole-request timeout already used the full budget; repeating it triples the wait.
private fun Throwable.isTransientFailure(): Boolean {
    val error = unwrapCancellationException()
    return when {
        isPinningFailure() -> false
        error is HttpRequestTimeoutException -> false
        isTimeout() -> true
        error is CancellationException -> false
        else -> isNoConnection()
    }
}

private val idempotentMethods = setOf(
    HttpMethod.Get,
    HttpMethod.Head,
    HttpMethod.Options,
    HttpMethod.Put,
    HttpMethod.Delete
)

private const val MAX_RETRIES = 2
private const val BACKOFF_BASE = 2.0
private const val BASE_DELAY_MS = 500L
private const val MAX_DELAY_MS = 4_000L
private const val JITTER_MS = 250L
private const val MAX_RETRY_AFTER_SECONDS = 3L
