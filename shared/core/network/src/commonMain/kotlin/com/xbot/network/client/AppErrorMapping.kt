package com.xbot.network.client

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.common.error.ErrorCode
import com.xbot.network.security.CertificatePinningException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.utils.unwrapCancellationException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodedPath
import io.ktor.serialization.ContentConvertException
import io.ktor.util.network.UnresolvedAddressException
import kotlin.time.Duration.Companion.seconds
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal suspend fun Throwable.toAppError(): AppError {
    val error = unwrapCancellationException()
    return when {
        error is AppError -> error

        error is ResponseException -> error.response.toAppError(error)

        error.isPinningFailure() -> AppError(ErrorCode.INSECURE_CONNECTION, cause = error)

        error.isTimeout() -> AppError(ErrorCode.TIMEOUT, cause = error)

        error is SerializationException || error is ContentConvertException ->
            AppError(ErrorCode.MALFORMED_RESPONSE, cause = error)

        error.isNoConnection() -> AppError(ErrorCode.NO_CONNECTION, cause = error)

        else -> AppError(ErrorCode.UNKNOWN, cause = error)
    }
}

internal suspend fun HttpResponse.toAppError(cause: Throwable? = null): AppError {
    val status = status.value
    val body = parseErrorBody(Either.catch { bodyAsText() }.getOrNull())
    val code = when {
        status == 429 -> ErrorCode.RATE_LIMITED

        body.code != null -> ErrorCode.fromServerCode(body.code)

        status == 401 && call.request.url.encodedPath.endsWith(
            LOGIN_PATH
        ) -> ErrorCode.INVALID_CREDENTIALS

        // 403 means a missing or invalid token; real permission errors carry a `code`.
        status == 401 || status == 403 -> ErrorCode.UNAUTHORIZED

        status == 404 -> ErrorCode.NOT_FOUND

        status == 408 -> ErrorCode.TIMEOUT

        status == 422 -> ErrorCode.VALIDATION_FAILED

        status in 400..499 -> ErrorCode.BAD_REQUEST

        status.isTransientServerStatus() -> ErrorCode.SERVICE_UNAVAILABLE

        status in 500..599 -> ErrorCode.SERVER_ERROR

        else -> ErrorCode.UNKNOWN
    }
    return AppError(
        code = code,
        message = body.message,
        fieldErrors = body.fieldErrors,
        httpStatus = status,
        serverCode = body.code,
        retryAfter = headers[HttpHeaders.RetryAfter]?.toLongOrNull()?.seconds,
        cause = cause
    )
}

internal fun Throwable.isTimeout(): Boolean {
    val error = unwrapCancellationException()
    return error is HttpRequestTimeoutException ||
        error is ConnectTimeoutException ||
        error is SocketTimeoutException ||
        error.isPlatformTimeout()
}

internal fun Throwable.isNoConnection(): Boolean {
    val error = unwrapCancellationException()
    return error is IOException || error is UnresolvedAddressException
}

internal fun Throwable.isConnectionFailure(): Boolean =
    !isPinningFailure() && (isTimeout() || isNoConnection())

internal fun Throwable.isPinningFailure(): Boolean =
    generateSequence(this) { it.cause }.any { it is CertificatePinningException }

internal expect fun Throwable.isPlatformTimeout(): Boolean

// 502-504 from the origin and Cloudflare's 520-527 ("origin unreachable") are worth retrying.
internal fun Int.isTransientServerStatus(): Boolean =
    this in HttpStatusCode.BadGateway.value..HttpStatusCode.GatewayTimeout.value ||
        this in CLOUDFLARE_ORIGIN_ERROR_FIRST..CLOUDFLARE_ORIGIN_ERROR_LAST

private class ErrorBody(
    val code: String?,
    val message: String?,
    val fieldErrors: Map<String, List<String>>
)

// Seen live: {message}, {code,message}, 422 {errors:{field:[..]}}, {token:null,error}.
private fun parseErrorBody(text: String?): ErrorBody {
    val json =
        text?.let { runCatching { lenientJson.parseToJsonElement(it) }.getOrNull() } as? JsonObject
            ?: return ErrorBody(code = null, message = null, fieldErrors = emptyMap())

    val fieldErrors = (json["errors"] as? JsonObject).orEmpty().mapValues { entry ->
        (entry.value as? JsonArray).orEmpty().mapNotNull { it.stringOrNull() }
    }.filterValues { it.isNotEmpty() }

    val message = json["message"].stringOrNull()
        ?: json["error"].stringOrNull()
        ?: fieldErrors.values.firstOrNull()?.firstOrNull()

    return ErrorBody(
        code = json["code"].stringOrNull(),
        message = message?.takeIf { it.isNotBlank() },
        fieldErrors = fieldErrors
    )
}

private fun Any?.stringOrNull(): String? = (this as? JsonPrimitive)?.takeIf {
    it.isString
}?.contentOrNull

private val lenientJson = Json { isLenient = true }

private const val LOGIN_PATH = "/accounts/users/auth/login"
private const val CLOUDFLARE_ORIGIN_ERROR_FIRST = 520
private const val CLOUDFLARE_ORIGIN_ERROR_LAST = 527
