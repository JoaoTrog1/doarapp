package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class SendChatMessage(
    val senderId: String,
    val senderName: String,
    val content: String,
)