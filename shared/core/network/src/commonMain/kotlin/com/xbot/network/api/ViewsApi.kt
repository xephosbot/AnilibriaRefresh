package com.xbot.network.api

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.network.models.dto.TimecodeApi
import com.xbot.network.models.dto.ViewHistoryItemDto
import com.xbot.network.models.enums.ViewHistoryPeriodDto
import com.xbot.network.models.enums.ViewHistoryStatusDto
import com.xbot.network.models.requests.EpisodeIdRequest
import com.xbot.network.models.requests.TimecodeUpdateRequest
import com.xbot.network.models.responses.DataResponse
import com.xbot.network.models.responses.ViewHistoryResponse
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface ViewsApi {
    @GET("accounts/users/me/views/history")
    suspend fun getViewHistory(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("f[period]") period: ViewHistoryPeriodDto? = null,
        @Query("f[status]") status: ViewHistoryStatusDto? = null
    ): Either<AppError, ViewHistoryResponse>

    @DELETE("accounts/users/me/views/history/{viewId}")
    suspend fun deleteViewHistoryItem(@Path("viewId") viewId: Long): Either<AppError, Unit>

    @GET("accounts/users/me/views/continue")
    suspend fun getContinueWatching(
        @Query("limit") limit: Int? = null
    ): Either<AppError, DataResponse<ViewHistoryItemDto>>

    @GET("accounts/users/me/views/timecodes")
    suspend fun getTimecodes(
        @Query("since") since: String? = null
    ): Either<AppError, List<TimecodeApi>>

    @POST("accounts/users/me/views/timecodes")
    suspend fun updateTimecodes(
        @Body timecodes: List<TimecodeUpdateRequest>
    ): Either<AppError, Unit>

    @DELETE("accounts/users/me/views/timecodes")
    suspend fun deleteTimecodes(@Body episodeIds: List<EpisodeIdRequest>): Either<AppError, Unit>
}
