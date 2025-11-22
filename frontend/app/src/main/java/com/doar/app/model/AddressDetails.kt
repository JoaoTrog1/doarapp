package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
data class AddressDetails(
    val road: String? = null,
    val suburb: String? = null,
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val state: String? = null
)