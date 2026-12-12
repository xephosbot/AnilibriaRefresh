package com.xbot.data.repository

import arrow.core.Either
import arrow.core.raise.either
import com.xbot.common.error.AppError
import com.xbot.data.mapper.toDto
import com.xbot.domain.models.enums.SocialType
import com.xbot.domain.repository.AuthRepository
import com.xbot.network.api.AuthApi
import com.xbot.network.client.SessionStorage
import com.xbot.network.models.requests.ForgotPasswordRequest
import com.xbot.network.models.requests.LoginRequest
import com.xbot.network.models.requests.ResetPasswordRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Singleton

@Singleton
internal class DefaultAuthRepository(
    private val authApi: AuthApi,
    private val tokenStorage: SessionStorage
) : AuthRepository {

    override val authState: Flow<Boolean>
        get() = (tokenStorage as DefaultSessionStorage).tokenFlow.map { !it.isNullOrBlank() }

    override suspend fun login(login: String, password: String): Either<AppError, Unit> = either {
        val response = authApi.login(LoginRequest(login, password))
            .bind()

        response.token?.let { tokenStorage.saveToken(it) }
    }

    override suspend fun logout(): Either<AppError, Unit> = either {
        val result = authApi.logout()

        tokenStorage.clearToken()

        val _ = result.bind()
    }

    override suspend fun socialLogin(provider: SocialType): Either<AppError, Unit> = either {
        val state = authApi.socialLogin(provider.toDto())
            .bind().state

        val response = authApi.socialAuthenticate(state)
            .bind()

        response.token?.let { tokenStorage.saveToken(it) }
    }

    override suspend fun forgotPassword(email: String): Either<AppError, Unit> = authApi
        .forgotPassword(ForgotPasswordRequest(email))

    override suspend fun resetPassword(
        token: String,
        password: String,
        passwordConfirmation: String
    ): Either<AppError, Unit> = authApi
        .resetPassword(ResetPasswordRequest(token, password, passwordConfirmation))
}
