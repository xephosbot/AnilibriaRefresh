package com.xbot.common.error

import kotlin.time.Duration

class AppError(
    val code: ErrorCode,
    override val message: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
    val httpStatus: Int? = null,
    val serverCode: String? = null,
    val retryAfter: Duration? = null,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    val category: ErrorCategory get() = code.category

    val isRetryable: Boolean get() = code.isRetryable

    override fun toString(): String = buildString {
        append("AppError(").append(code)
        httpStatus?.let { append(", status=").append(it) }
        serverCode?.let { append(", serverCode=").append(it) }
        message?.let { append(", message=").append(it) }
        if (fieldErrors.isNotEmpty()) append(", fields=").append(fieldErrors.keys)
        retryAfter?.let { append(", retryAfter=").append(it) }
        cause?.let { append(", cause=").append(it::class.simpleName) }
        append(')')
    }
}
