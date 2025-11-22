package com.doar.app.model

import kotlinx.serialization.Serializable


@Serializable
data class ApiResponse<T>(
   val success: Boolean,
   val timestamp: String,
   val message: String,
   val data: T? = null
)