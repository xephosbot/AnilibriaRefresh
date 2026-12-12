package com.xbot.network.models.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserSessionDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("device") val device: Device? = null,
    @SerialName("browser") val browser: Browser? = null,
    @SerialName("location") val location: Location? = null,
    @SerialName("is_mobile") val isMobile: Boolean = false,
    @SerialName("is_desktop") val isDesktop: Boolean = false,
    @SerialName("ip_address") val ipAddress: String? = null,
    @SerialName("user_agent") val userAgent: String? = null,
    @SerialName("is_current") val isCurrent: Boolean = false,
    @SerialName("last_active") val lastActive: String? = null
) {
    @Serializable
    data class Device(
        @SerialName("name") val name: String? = null,
        @SerialName("version") val version: String? = null,
        @SerialName("platform") val platform: String? = null
    )

    @Serializable
    data class Browser(
        @SerialName("name") val name: String? = null,
        @SerialName("version") val version: String? = null
    )

    @Serializable
    data class Location(
        @SerialName("country") val country: String? = null,
        @SerialName("iso_code") val isoCode: String? = null
    )
}
