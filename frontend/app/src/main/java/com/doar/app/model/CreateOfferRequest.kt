package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateOfferRequest(
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val offerCategory: String
)
