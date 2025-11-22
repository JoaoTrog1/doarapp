package com.doar.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NominatimResponse(
    @SerialName("display_name")
    val displayName: String? = null,
    val address: NominatimAddress?
)