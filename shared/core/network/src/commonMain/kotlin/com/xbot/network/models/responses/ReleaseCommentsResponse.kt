package com.xbot.network.models.responses

import com.xbot.network.models.dto.ReleaseCommentDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReleaseCommentsResponse(
    @SerialName("data") val data: List<ReleaseCommentDto>,
    @SerialName("meta") val meta: Meta
) {
    @Serializable
    data class Meta(
        @SerialName("cursor") val cursor: Cursor,
        @SerialName("comments_count") val commentsCount: Int? = null
    )

    @Serializable
    data class Cursor(
        @SerialName("next") val next: String?,
        @SerialName("has_more") val hasMore: Boolean
    )
}
