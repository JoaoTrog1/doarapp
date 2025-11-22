package com.doar.app.model

import kotlinx.serialization.Serializable


@Serializable
data class MessageDTO(
    val id: String,
    val message: String,
    val sentAt: String,
    val senderId: String?,
    val senderName: String?
)