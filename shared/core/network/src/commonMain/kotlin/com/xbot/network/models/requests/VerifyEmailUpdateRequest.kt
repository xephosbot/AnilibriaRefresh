package com.xbot.network.models.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifyEmailUpdateRequest(@SerialName("verification_token") val verificationToken: String)
