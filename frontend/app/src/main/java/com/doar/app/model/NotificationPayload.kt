package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationPayload(
    val title: String?,
    val body: String?,
    val type: String?,
    val data: Map<String, String>? = null
)