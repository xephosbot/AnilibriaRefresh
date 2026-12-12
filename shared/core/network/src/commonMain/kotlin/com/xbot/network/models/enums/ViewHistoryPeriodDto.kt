package com.xbot.network.models.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ViewHistoryPeriodDto(val value: String) {
    @SerialName("today")
    TODAY("today"),

    @SerialName("yesterday")
    YESTERDAY("yesterday"),

    @SerialName("week")
    WEEK("week"),

    @SerialName("month")
    MONTH("month");

    override fun toString(): String = value
}
