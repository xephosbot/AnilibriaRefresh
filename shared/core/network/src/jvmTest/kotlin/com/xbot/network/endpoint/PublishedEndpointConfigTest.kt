package com.xbot.network.endpoint

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class PublishedEndpointConfigTest {

    @Test
    fun publishedConfigIsSignedByTrustedKeyAndMatchesBundledDefaults() = runTest {
        val published = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { it.resolve("remote-config/endpoints.json") }
            .first { it.isFile }

        val config = SignedConfigVerifier(testJson).verify(published.readText())

        assertEquals(
            EndpointConfig.Bundled,
            config,
            "Run remote-config/sign.sh and copy issued_at into EndpointConfig.Bundled"
        )
    }
}
