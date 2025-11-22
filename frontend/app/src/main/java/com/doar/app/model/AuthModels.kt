package com.doar.app.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class PasswordRecoveryRequest(
    val identifier: String
)

@Keep
@Serializable
data class ResetPasswordRequest(
    val identifier: String,
    val code: String,
    val newPassword: String
)