package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(
    val message: String?,
    val error: Error?
)