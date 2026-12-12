package com.xbot.data.repository

import arrow.core.Either
import arrow.core.left
import com.xbot.common.error.AppError
import com.xbot.common.error.ErrorCode
import com.xbot.data.mapper.toDomain
import com.xbot.domain.models.User
import com.xbot.domain.repository.ProfileRepository
import com.xbot.network.api.ProfileApi
import org.koin.core.annotation.Singleton

@Singleton
internal class DefaultProfileRepository(private val profileApi: ProfileApi) : ProfileRepository {
    override suspend fun getProfile(): Either<AppError, User> = profileApi
        .getProfile()
        .map(com.xbot.network.models.dto.ProfileDto::toDomain)

    override suspend fun updateProfile(user: User): Either<AppError, User> = AppError(
        ErrorCode.NOT_IMPLEMENTED,
        message = "Profile update is not wired to SettingsApi yet"
    ).left()
}
