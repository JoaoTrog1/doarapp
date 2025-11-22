package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class VerifyAccountRequest (
    val login: String,
    val code: String
)