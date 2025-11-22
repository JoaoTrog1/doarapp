package com.doar.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
    @SerialName("sender")
    val senderRaw: String? = null,

    val senderId: String? = null,
    val senderName: String? = null,

    val content: String? = null,
    val timestamp: Long? = null,
    val type: String? = null
)