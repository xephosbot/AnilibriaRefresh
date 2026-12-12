package com.xbot.network.api

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.network.models.dto.ProfileDto
import com.xbot.network.models.requests.UpdateEmailRequest
import com.xbot.network.models.requests.UpdateLoginRequest
import com.xbot.network.models.requests.UpdateNicknameRequest
import com.xbot.network.models.requests.UpdatePasswordRequest
import com.xbot.network.models.requests.VerifyEmailUpdateRequest
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.POST

interface SettingsApi {
    @POST("accounts/users/me/settings/account/updateNickname")
    suspend fun updateNickname(@Body request: UpdateNicknameRequest): Either<AppError, ProfileDto>

    @POST("accounts/users/me/settings/account/updateLogin")
    suspend fun updateLogin(@Body request: UpdateLoginRequest): Either<AppError, ProfileDto>

    @POST("accounts/users/me/settings/account/updatePassword")
    suspend fun updatePassword(@Body request: UpdatePasswordRequest): Either<AppError, Unit>

    @POST("accounts/users/me/settings/account/sendVerificationTokenToUpdateEmail")
    suspend fun requestEmailUpdate(@Body request: UpdateEmailRequest): Either<AppError, Unit>

    @POST("accounts/users/me/settings/account/verifySentTokenToUpdateEmail")
    suspend fun verifyEmailUpdate(
        @Body request: VerifyEmailUpdateRequest
    ): Either<AppError, ProfileDto>

    @DELETE("accounts/users/me/settings/account/deleteAccount")
    suspend fun deleteAccount(): Either<AppError, Unit>

    @POST("accounts/users/me/settings/site/toggleIsWithVideoAds")
    suspend fun toggleVideoAds(): Either<AppError, ProfileDto>

    @POST("accounts/users/me/settings/site/toggleIsWithContentAds")
    suspend fun toggleContentAds(): Either<AppError, ProfileDto>

    @POST("accounts/users/me/settings/site/toggleIsWithVideoAdsAlways")
    suspend fun toggleVideoAdsAlways(): Either<AppError, ProfileDto>
}
