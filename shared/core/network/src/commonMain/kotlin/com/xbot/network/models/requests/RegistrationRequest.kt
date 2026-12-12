package com.xbot.network.models.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegistrationRequest(
    @SerialName("login") val login: String,
    @SerialName("email") val email: String,
    @SerialName("nickname") val nickname: String,
    @SerialName("password") val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String,
    @SerialName("recaptcha_token") val recaptchaToken: String
)
