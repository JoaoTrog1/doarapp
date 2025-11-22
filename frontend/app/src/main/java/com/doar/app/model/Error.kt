package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class Error(
    val status: Int,
    val code: String?,
    val path: String,
    val details: Map<String, String>? = null
)