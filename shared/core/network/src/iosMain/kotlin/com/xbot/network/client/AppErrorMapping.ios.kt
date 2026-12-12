package com.xbot.network.client

import io.ktor.client.engine.darwin.DarwinHttpRequestException
import io.ktor.client.utils.unwrapCancellationException
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorTimedOut

internal actual fun Throwable.isPlatformTimeout(): Boolean {
    val error =
        (unwrapCancellationException() as? DarwinHttpRequestException)?.origin ?: return false
    return error.domain == NSURLErrorDomain && error.code == NSURLErrorTimedOut
}
