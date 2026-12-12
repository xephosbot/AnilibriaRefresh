package com.xbot.network.models.enums

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ViewHistoryStatusDto(val value: String) {
    @SerialName("unwatched")
    UNWATCHED("unwatched"),

    @SerialName("watched")
    WATCHED("watched");

    override fun toString(): String = value
}
