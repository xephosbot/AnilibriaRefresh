package com.xbot.network.api

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.network.models.dto.AdBannerDto
import com.xbot.network.models.dto.VastDto
import com.xbot.network.models.requests.AdStatisticsEventRequest
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST

interface AdsApi {
    @GET("media/vasts")
    suspend fun getVasts(): Either<AppError, List<VastDto>>

    @GET("media/manifest.xml")
    suspend fun getVastsChain(): Either<AppError, String>

    @GET("ads/banners")
    suspend fun getBanners(): Either<AppError, List<AdBannerDto>>

    @POST("ads/statistics/events/register")
    suspend fun registerEvent(@Body request: AdStatisticsEventRequest): Either<AppError, Unit>
}
