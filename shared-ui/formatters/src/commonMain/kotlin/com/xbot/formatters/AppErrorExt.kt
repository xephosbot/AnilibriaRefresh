package com.xbot.formatters

import com.xbot.common.error.AppError
import com.xbot.common.error.ErrorCategory
import com.xbot.common.error.ErrorCode
import com.xbot.resources.Res
import com.xbot.resources.StringResource
import com.xbot.resources.error_action_unavailable
import com.xbot.resources.error_bad_request
import com.xbot.resources.error_insecure_connection
import com.xbot.resources.error_invalid_credentials
import com.xbot.resources.error_malformed_response
import com.xbot.resources.error_no_connection
import com.xbot.resources.error_not_found
import com.xbot.resources.error_not_implemented
import com.xbot.resources.error_rate_limited
import com.xbot.resources.error_rate_limited_seconds
import com.xbot.resources.error_server
import com.xbot.resources.error_timeout
import com.xbot.resources.error_unauthorized
import com.xbot.resources.error_unknown
import com.xbot.resources.error_validation

fun Throwable.localizedMessage(): StringResource {
    val error = this as? AppError ?: return unknownError(this)
    return when {
        error.code == ErrorCode.UNKNOWN -> unknownError(error)

        error.code == ErrorCode.RATE_LIMITED -> error.rateLimitMessage()

        error.code == ErrorCode.BAD_REQUEST -> StringResource.Text(
            Res.string.error_bad_request,
            error.httpStatus ?: 0
        )

        // Framework messages like "Not found." are not for users; these codes carry text that is.
        error.code in userFacingServerTextCodes || error.category == ErrorCategory.BUSINESS ->
            error.message?.let(StringResource::String) ?: error.code.defaultText()

        else -> error.code.defaultText()
    }
}

private val userFacingServerTextCodes =
    setOf(ErrorCode.INVALID_CREDENTIALS, ErrorCode.VALIDATION_FAILED)

private fun ErrorCode.defaultText(): StringResource = when (this) {
    ErrorCode.NO_CONNECTION -> StringResource.Text(Res.string.error_no_connection)

    ErrorCode.TIMEOUT -> StringResource.Text(Res.string.error_timeout)

    ErrorCode.INSECURE_CONNECTION -> StringResource.Text(Res.string.error_insecure_connection)

    ErrorCode.UNAUTHORIZED -> StringResource.Text(Res.string.error_unauthorized)

    ErrorCode.INVALID_CREDENTIALS -> StringResource.Text(Res.string.error_invalid_credentials)

    ErrorCode.VALIDATION_FAILED -> StringResource.Text(Res.string.error_validation)

    ErrorCode.NOT_FOUND -> StringResource.Text(Res.string.error_not_found)

    ErrorCode.SERVER_ERROR, ErrorCode.SERVICE_UNAVAILABLE -> StringResource.Text(
        Res.string.error_server
    )

    ErrorCode.NOT_IMPLEMENTED -> StringResource.Text(Res.string.error_not_implemented)

    ErrorCode.MALFORMED_RESPONSE -> StringResource.Text(Res.string.error_malformed_response)

    else -> if (category == ErrorCategory.BUSINESS) {
        StringResource.Text(Res.string.error_action_unavailable)
    } else {
        StringResource.Text(Res.string.error_unknown, name)
    }
}

private fun AppError.rateLimitMessage(): StringResource {
    val seconds = retryAfter?.inWholeSeconds?.toInt()?.takeIf { it > 0 }
        ?: return StringResource.Text(Res.string.error_rate_limited)
    return StringResource.Plural(Res.plurals.error_rate_limited_seconds, seconds, seconds)
}

private fun unknownError(error: Throwable): StringResource {
    val name = generateSequence(error) { it.cause }.last()::class.simpleName ?: "Unknown"
    return StringResource.Text(Res.string.error_unknown, name)
}
