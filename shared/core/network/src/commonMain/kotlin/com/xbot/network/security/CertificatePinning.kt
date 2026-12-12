package com.xbot.network.security

import co.touchlab.kermit.Logger
import kotlin.time.Clock
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized

internal class CertificatePinning(
    private val config: () -> PinningConfig?,
    private val nowSeconds: () -> Long = { Clock.System.now().epochSeconds }
) {
    enum class Verdict { UNPINNED, MATCHED, REPORTED, REJECTED }

    private val log = Logger.withTag("CertificatePinning")
    private val lock = SynchronizedObject()
    private val reportedHosts = mutableSetOf<String>()
    private val rejectedHosts = mutableSetOf<String>()

    val configIdentity: Any? get() = config()

    fun isPinned(host: String): Boolean = pinsFor(host) != null

    fun verify(host: String, validatedChainDer: List<ByteArray>): Verdict {
        val pinned = pinsFor(host) ?: return Verdict.UNPINNED
        val chainPins = validatedChainDer.map { spkiSha256Pin(it) }
        val verdict = when {
            chainPins.any { it in pinned.second } -> Verdict.MATCHED
            pinned.first == PinningMode.ENFORCE -> Verdict.REJECTED
            else -> Verdict.REPORTED
        }
        val isFirstMismatch = synchronized(lock) {
            if (verdict == Verdict.REJECTED) rejectedHosts += host else rejectedHosts -= host
            verdict != Verdict.MATCHED && reportedHosts.add(host)
        }
        if (isFirstMismatch) {
            log.e { "Pin mismatch for $host (${pinned.first}), chain: ${chainPins.joinToString()}" }
        }
        return verdict
    }

    // Darwin surfaces a refused handshake only as a cancelled request.
    fun wasRejected(host: String): Boolean = synchronized(lock) { host in rejectedHosts }

    private fun pinsFor(host: String): Pair<PinningMode, Set<String>>? {
        val pinning = config()?.takeIf { it.mode != PinningMode.OFF && nowSeconds() < it.expiresAt }
        val normalizedHost = host.lowercase()
        val pins = pinning?.pinSets
            ?.filter { set -> set.hosts.any { pattern -> pattern.matchesHost(normalizedHost) } }
            ?.flatMapTo(mutableSetOf()) { it.pins }
        return if (pinning == null || pins.isNullOrEmpty()) null else pinning.mode to pins
    }
}

// `*.example.com` covers exactly one extra label, like OkHttp's CertificatePinner.
private fun String.matchesHost(host: String): Boolean = if (startsWith("*.")) {
    val suffix = substring(1)
    host.endsWith(suffix) && host.length > suffix.length && '.' !in host.dropLast(suffix.length)
} else {
    this == host
}
