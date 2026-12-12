package com.xbot.network.client

import io.ktor.client.utils.unwrapCancellationException
import java.net.SocketTimeoutException

internal actual fun Throwable.isPlatformTimeout(): Boolean =
    unwrapCancellationException() is SocketTimeoutException
