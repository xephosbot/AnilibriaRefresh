package com.xbot.network.api

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.network.models.dto.UserSessionDto
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path

interface SessionsApi {
    @GET("accounts/users/me/settings/sessions/fetchUserSessions")
    suspend fun getSessions(): Either<AppError, List<UserSessionDto>>

    @DELETE("accounts/users/me/settings/sessions/deleteUserSession/{sessionId}")
    suspend fun deleteSession(@Path("sessionId") sessionId: String): Either<AppError, Unit>

    @DELETE("accounts/users/me/settings/sessions/deleteAllOtherSessions")
    suspend fun deleteOtherSessions(): Either<AppError, Unit>
}
