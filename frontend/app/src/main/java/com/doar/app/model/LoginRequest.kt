package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val login: String,
    val password: String,
    val deviceInfo: DeviceInfo
)