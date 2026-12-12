package com.xbot.network.models.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateReleaseCommentRequest(
    @SerialName("message") val message: String,
    @SerialName("is_spoiler") val isSpoiler: Boolean
)
