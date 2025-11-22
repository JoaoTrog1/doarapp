package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class OfferImage(
    val id: String,
    val url: String
)