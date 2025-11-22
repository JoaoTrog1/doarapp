package com.doar.app.model

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.doar.app.R
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.URL
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.net.URLEncoder

class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationRepository {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    override suspend fun getUserLocation(): Result<UserLocation> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return Result.failure(Exception(context.getString(R.string.ERROR_LOCATION_PERMISSION_DENIED)))
        }

        return try {
            val location = getCoordinates()
            val detailedAddressResult = getAddressFromCoordinates(location.latitude, location.longitude)
            val addressString: String = detailedAddressResult.fold(
                onSuccess = { detailedAddress -> detailedAddress.fullAddress },
                onFailure = { context.getString(R.string.ERROR_ADDRESS_NOT_FOUND) }
            )

            Result.success(UserLocation(location.latitude, location.longitude, addressString))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    @SuppressLint("MissingPermission")
    private suspend fun getCoordinates(): android.location.Location = suspendCancellableCoroutine { continuation ->
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    continuation.resume(location)
                } else {
                    continuation.resumeWithException(Exception(context.getString(R.string.ERROR_COORDINATES_UNAVAILABLE)))
                }
            }
            .addOnFailureListener { e ->
                continuation.resumeWithException(e)
            }
    }


    override suspend fun getAddressFromCoordinates(lat: Double, lon: Double): Result<DetailedAddress> {
        return withContext(Dispatchers.IO) {
            val nominatimJson = Json { ignoreUnknownKeys = true }
            try {
                val url = URL("https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lon")
                val connection = url.openConnection()
                connection.setRequestProperty("User-Agent", "com.doar.app/1.0")

                val responseText = connection.getInputStream().bufferedReader().readText()
                val response = nominatimJson.decodeFromString<NominatimResponse>(responseText)

                val address = response.address

                val roadWithNumber = listOfNotNull(address?.road, address?.houseNumber)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")

                val roadAndSuburb = listOfNotNull(roadWithNumber, address?.suburb)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")

                val cityOrTown = address?.city ?: address?.town ?: address?.village
                val cityAndState = listOfNotNull(cityOrTown, address?.state)
                    .filter { it.isNotBlank() }
                    .joinToString(" - ")

                val fullAddress = listOfNotNull(roadAndSuburb, cityAndState)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")

                if (fullAddress.isBlank()) {
                    Result.failure(Exception(context.getString(R.string.ERROR_FETCHING_ADDRESS)))
                } else {
                    val detailedAddress = DetailedAddress(
                        road = address?.road,
                        houseNumber = address?.houseNumber,
                        suburb = address?.suburb,
                        city = cityOrTown,
                        state = address?.state,
                        fullAddress = fullAddress
                    )
                    Result.success(detailedAddress)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(Exception(context.getString(R.string.ERROR_SEARCHING_LOCATION, e.message)))
            }
        }
    }

    override suspend fun searchLocationByName(query: String): Result<List<SearchedLocation>> {
        return withContext(Dispatchers.IO) {
            val nominatimJson = Json { ignoreUnknownKeys = true }
            try {
                val encodedQuery = URLEncoder.encode(query, "UTF-8")
                var urlString = "https://nominatim.openstreetmap.org/search?q=$encodedQuery&format=json&limit=5"

                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    try {
                        val location = getCoordinates()
                        val lat = location.latitude
                        val lon = location.longitude

                        val delta = 1.0
                        val viewBox = "${lon - delta},${lat + delta},${lon + delta},${lat - delta}"

                        urlString += "&viewbox=$viewBox"

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                urlString += "&countrycodes=br"

                val url = URL(urlString)
                val connection = url.openConnection()
                connection.setRequestProperty("User-Agent", "com.doar.app/1.0")

                val responseText = connection.getInputStream().bufferedReader().readText()
                val response = nominatimJson.decodeFromString<List<SearchedLocation>>(responseText)

                Result.success(response)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(Exception(context.getString(R.string.ERROR_SEARCHING_LOCATION, e.message)))
            }
        }
    }
}