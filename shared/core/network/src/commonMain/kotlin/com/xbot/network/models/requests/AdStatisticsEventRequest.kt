package com.xbot.network.models.requests

import com.xbot.network.models.enums.AdStatisticsEventTypeDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdStatisticsEventRequest(
    @SerialName("event_type") val eventType: AdStatisticsEventTypeDto,
    @SerialName("ad_banner_id") val adBannerId: String? = null,
    @SerialName("media_promotion_id") val mediaPromotionId: String? = null
)
