package com.xbot.network.models.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AdStatisticsEventTypeDto(val value: String) {
    @SerialName("AD_VAST_SHOW")
    AD_VAST_SHOW("AD_VAST_SHOW"),

    @SerialName("AD_VAST_REQUEST")
    AD_VAST_REQUEST("AD_VAST_REQUEST"),

    @SerialName("AD_BANNER_VIEW")
    AD_BANNER_VIEW("AD_BANNER_VIEW"),

    @SerialName("AD_BANNER_CLICK")
    AD_BANNER_CLICK("AD_BANNER_CLICK"),

    @SerialName("MEDIA_PROMOTION_VIEW")
    MEDIA_PROMOTION_VIEW("MEDIA_PROMOTION_VIEW"),

    @SerialName("MEDIA_PROMOTION_CLICK")
    MEDIA_PROMOTION_CLICK("MEDIA_PROMOTION_CLICK");

    override fun toString(): String = value
}
