package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class MyOffersResponse (
    val id: String,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val offerCategory: String,
    val offerStatus: String,
    val images: List<OfferImage> = emptyList()
)