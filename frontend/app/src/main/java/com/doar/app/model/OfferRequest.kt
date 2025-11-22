package com.doar.app.model

import android.R
import kotlinx.serialization.Serializable

@Serializable
data class OfferRequest(
    val id: String,
    val requestedAt: String,
    val status: String,
)