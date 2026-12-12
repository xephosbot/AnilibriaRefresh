package com.xbot.network.security

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PinningConfig(
    @SerialName("mode") val mode: PinningMode,
    @SerialName("expires_at") val expiresAt: Long,
    @SerialName("pin_sets") val pinSets: List<PinSet>
) {
    fun normalizedOrNull(): PinningConfig? {
        val sets = pinSets.map { set ->
            PinSet(
                hosts = set.hosts.map { it.trim().lowercase() },
                pins = set.pins.map { it.trim() }
            )
        }
        val isValid = sets.isNotEmpty() && sets.all { set ->
            set.hosts.isNotEmpty() && set.pins.isNotEmpty() &&
                set.hosts.all(hostPattern::matches) && set.pins.all(pinFormat::matches)
        }
        return if (isValid) copy(pinSets = sets) else null
    }
}

@Serializable
internal data class PinSet(
    @SerialName("hosts") val hosts: List<String>,
    @SerialName("pins") val pins: List<String>
)

@Serializable
internal enum class PinningMode {
    @SerialName("off")
    OFF,

    @SerialName("report")
    REPORT,

    @SerialName("enforce")
    ENFORCE
}

private val hostPattern = Regex("""^(\*\.)?[a-z0-9-]+(\.[a-z0-9-]+)+$""")
private val pinFormat = Regex("""^sha256/[A-Za-z0-9+/]{43}=$""")
