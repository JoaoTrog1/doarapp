package com.doar.app.model

import kotlinx.serialization.Serializable


@Serializable
data class SummaryUser(
    val id: String,
    val name: String
)