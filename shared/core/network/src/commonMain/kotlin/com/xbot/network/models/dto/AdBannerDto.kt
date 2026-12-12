package com.xbot.network.models.dto

import com.xbot.network.models.enums.AdBannerPlacementDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdBannerDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String?,
    @SerialName("image") val image: ImageDto,
    @SerialName("ad_erid") val adErid: String?,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("button_url") val buttonUrl: String?,
    @SerialName("placement") val placement: AdBannerPlacementDto?,
    @SerialName("has_overlay") val hasOverlay: Boolean,
    @SerialName("button_title") val buttonTitle: String?,
    @SerialName("description") val description: String?,
    @SerialName("ad_company_itn") val adCompanyItn: String?,
    @SerialName("ad_company_name") val adCompanyName: String?
)
