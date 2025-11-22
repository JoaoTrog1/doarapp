package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserResponse(
    val id: String,
    val name: String,
    val username: String,
    val email: String,
    val birthDate: String,
    val confirmedAccount: Boolean,
    val role: String
)