package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class RequestNewRequest (
    val login: String
)