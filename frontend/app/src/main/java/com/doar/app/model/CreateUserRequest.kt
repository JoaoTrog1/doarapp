package com.doar.app.model

import com.doar.app.network.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class CreateUserRequest (
    val name: String,
    val username: String,
    val password: String,
    val email: String,
    @Serializable(with = LocalDateSerializer::class)
    val birthDate: LocalDate
)