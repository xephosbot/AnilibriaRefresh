package com.xbot.network.models.dto

import com.xbot.network.models.enums.ReleaseCommentStatusDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReleaseCommentDto(
    @SerialName("id") val id: String,
    @SerialName("parent_id") val parentId: String?,
    @SerialName("message") val message: String?,
    @SerialName("is_spoiler") val isSpoiler: Boolean,
    @SerialName("is_spoiler_by_moderator") val isSpoilerByModerator: Boolean,
    @SerialName("status") val status: ReleaseCommentStatusDto?,
    @SerialName("likes_count") val likesCount: Int,
    @SerialName("replies_count") val repliesCount: Int,
    @SerialName("is_liked") val isLiked: Boolean,
    @SerialName("is_editable") val isEditable: Boolean,
    @SerialName("edited_at") val editedAt: String?,
    @SerialName("created_at") val createdAt: String,
    @SerialName("author") val author: Author,
    @SerialName("replies") val replies: List<ReleaseCommentDto> = emptyList()
) {
    @Serializable
    data class Author(
        @SerialName("id") val id: Int?,
        @SerialName("nickname") val nickname: String?,
        @SerialName("avatar") val avatar: ImageDto
    )
}
