package com.xbot.network.models.responses

import com.xbot.network.models.dto.PaginationMetaDto
import com.xbot.network.models.dto.ViewHistoryItemDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ViewHistoryResponse(
    @SerialName("data") val data: List<ViewHistoryItemDto>,
    @SerialName("meta") val meta: Meta
) {
    @Serializable
    data class Meta(
        @SerialName("pagination") val pagination: PaginationMetaDto,
        @SerialName("counts") val counts: Map<String, Int> = emptyMap()
    )
}
