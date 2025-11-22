package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val id: String,
    val name: String,
    val accessToken: String,
    val refreshToken: String
)
