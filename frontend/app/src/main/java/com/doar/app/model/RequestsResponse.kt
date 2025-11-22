package com.doar.app.model

import kotlinx.serialization.Serializable

@Serializable
class RequestsResponse (
    val id: String,
    val requestedAt: String,
    val status: String,
    val requester: UserSummary,
    val offer: SummaryOffer,
    val owner: UserSummary
)

@Serializable
data class UserSummary(
    val id: String,
    val name: String
)

@Serializable
data class SummaryOffer(
    val id: String,
    val name: String,
    val offerCategory: String,
)

