package com.xbot.network.models.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateReleaseCommentRequest(
    @SerialName("message") val message: String,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("is_spoiler") val isSpoiler: Boolean = false
)
