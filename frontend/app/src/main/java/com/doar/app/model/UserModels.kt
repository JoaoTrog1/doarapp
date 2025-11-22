package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val username: String,
    val email: String,
    val profilePicture: String? = null,
    val birthDate: String? = null,
    val confirmedAccount: Boolean,
    val role: String,
    val requestedDeletionAt: String? = null,
)

@Serializable
data class UpdateUserRequest(
    val name: String,
    val birthDate: String? = null
)

@Serializable
data class UpdateEmailRequest(
    val email: String
)

@Serializable
data class UpdateUsernameRequest(
    val username: String
)

@Serializable
data class ConfirmEmailChangeRequest(
    val code: String
)