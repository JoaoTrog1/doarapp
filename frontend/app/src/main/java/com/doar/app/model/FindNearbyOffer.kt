package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class FindNearbyOffer(
    val id: String,
    val name: String,
    val description: String,
    val distanceKm: Double,
    val offerCategory: String,
    val offerStatus: String,
    val images: List<OfferImage> = emptyList()
)
