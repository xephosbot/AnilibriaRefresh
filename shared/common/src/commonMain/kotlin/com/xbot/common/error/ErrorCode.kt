package com.xbot.common.error

import com.xbot.common.error.ErrorCategory.AUTH
import com.xbot.common.error.ErrorCategory.BUSINESS
import com.xbot.common.error.ErrorCategory.CONNECTION
import com.xbot.common.error.ErrorCategory.INTERNAL
import com.xbot.common.error.ErrorCategory.REQUEST
import com.xbot.common.error.ErrorCategory.SERVER

enum class ErrorCode(val category: ErrorCategory) {
    NO_CONNECTION(CONNECTION),
    TIMEOUT(CONNECTION),

    INSECURE_CONNECTION(CONNECTION),

    UNAUTHORIZED(AUTH),
    INVALID_CREDENTIALS(AUTH),

    BAD_REQUEST(REQUEST),
    NOT_FOUND(REQUEST),
    VALIDATION_FAILED(REQUEST),
    RATE_LIMITED(REQUEST),

    SERVER_ERROR(SERVER),
    SERVICE_UNAVAILABLE(SERVER),

    COMMENTS_ARE_CLOSED(BUSINESS),
    USER_IS_BANNED(BUSINESS),
    EMAIL_IS_NOT_VERIFIED(BUSINESS),
    ACCOUNT_IS_TOO_NEW(BUSINESS),
    COMMENTING_TOO_FAST(BUSINESS),
    MESSAGE_IS_DUPLICATE(BUSINESS),
    PARENT_IS_NOT_COMMENTABLE(BUSINESS),
    COMMENT_IS_NOT_PUBLISHED(BUSINESS),
    EDIT_WINDOW_IS_CLOSED(BUSINESS),
    IS_NOT_AUTHOR(BUSINESS),
    SELF_LIKE_IS_NOT_ALLOWED(BUSINESS),
    BUSINESS_RULE_VIOLATED(BUSINESS),

    MALFORMED_RESPONSE(INTERNAL),
    NOT_IMPLEMENTED(INTERNAL),
    UNKNOWN(INTERNAL);

    val isRetryable: Boolean
        get() = (category == CONNECTION && this != INSECURE_CONNECTION) ||
            category == SERVER ||
            this == RATE_LIMITED

    companion object {
        private val byServerCode = entries
            .filter { it.category == BUSINESS && it != BUSINESS_RULE_VIOLATED }
            .associateBy { it.name }

        fun fromServerCode(code: String): ErrorCode = byServerCode[code] ?: BUSINESS_RULE_VIOLATED
    }
}
