package com.xbot.network.models.enums

import com.xbot.network.utils.EnumSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable(with = ReleaseCommentStatusDto.Companion.Serializer::class)
enum class ReleaseCommentStatusDto(val value: String) {
    @SerialName("REMOVED_BY_AUTHOR")
    REMOVED_BY_AUTHOR("REMOVED_BY_AUTHOR"),

    @SerialName("REMOVED_BY_MODERATOR")
    REMOVED_BY_MODERATOR("REMOVED_BY_MODERATOR");

    override fun toString(): String = value

    companion object {
        object Serializer :
            KSerializer<ReleaseCommentStatusDto?> by
            EnumSerializer.create<ReleaseCommentStatusDto>()
    }
}
