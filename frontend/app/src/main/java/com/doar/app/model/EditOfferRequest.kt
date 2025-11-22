package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class EditOfferRequest (
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val offerCategory: String,
    val imagesToKeep: List<String> = emptyList(),
    val deletedImageIds: List<String>
)