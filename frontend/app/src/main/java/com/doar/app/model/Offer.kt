package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class Offer(
    val id: String,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val offerCategory: String,
    val offerStatus: String,
    val images: List<OfferImage> = emptyList()
)