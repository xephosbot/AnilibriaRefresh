package com.xbot.network.models.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserLocationDto(
    @SerialName("ip") val ip: String?,
    @SerialName("country") val country: String?,
    @SerialName("iso_code") val isoCode: String?,
    @SerialName("timezone") val timezone: String?,
    @SerialName("parameters") val parameters: Parameters? = null
) {
    @Serializable
    data class Parameters(
        @SerialName("should_hide_torrents") val shouldHideTorrents: Boolean = false,
        @SerialName("is_government_request") val isGovernmentRequest: Boolean = false
    )
}
