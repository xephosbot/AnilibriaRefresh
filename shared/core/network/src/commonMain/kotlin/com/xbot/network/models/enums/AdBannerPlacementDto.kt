package com.xbot.network.models.enums

import com.xbot.network.utils.EnumSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable(with = AdBannerPlacementDto.Companion.Serializer::class)
enum class AdBannerPlacementDto(val value: String) {
    @SerialName("HOME_SUPPORT")
    HOME_SUPPORT("HOME_SUPPORT"),

    @SerialName("RELEASE_SIDEBAR")
    RELEASE_SIDEBAR("RELEASE_SIDEBAR");

    override fun toString(): String = value

    companion object {
        object Serializer :
            KSerializer<AdBannerPlacementDto?> by EnumSerializer.create<AdBannerPlacementDto>()
    }
}
