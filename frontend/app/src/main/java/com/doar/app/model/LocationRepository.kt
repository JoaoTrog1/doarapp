package com.doar.app.model

interface LocationRepository {
    suspend fun getUserLocation(): Result<UserLocation>
    suspend fun getAddressFromCoordinates(lat: Double, lon: Double): Result<DetailedAddress>
    suspend fun searchLocationByName(query: String): Result<List<SearchedLocation>>
}