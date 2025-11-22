package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateOfferResponse(
    val id: String,
    val name: String,
    val description: String
)