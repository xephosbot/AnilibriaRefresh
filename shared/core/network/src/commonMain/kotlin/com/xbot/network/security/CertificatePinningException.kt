package com.xbot.network.security

import kotlinx.io.IOException

// Must stay an IOException: OkHttp kills its dispatcher thread on anything else.
class CertificatePinningException(val host: String, cause: Throwable? = null) :
    IOException("Certificate chain for $host matches no pinned key", cause)
