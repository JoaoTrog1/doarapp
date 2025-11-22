package com.doar.app.route

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.doar.app.screen.MapRadiusScreen
import com.doar.app.viewmodel.LocationViewModel
import org.osmdroid.util.GeoPoint

@Composable
fun MapRadiusRoute(
    navController: NavController,
    lat: Float,
    lon: Float,
    radius: Int
) {
    Log.d("MapRadiusDebug", "Mapa aberto com -> Lat: $lat, Lon: $lon, Radius: $radius")

    val locationViewModel: LocationViewModel = hiltViewModel()
    val locationState by locationViewModel.uiState.collectAsState()

    val initialPoint = GeoPoint(lat.toDouble(), lon.toDouble())

    val currentUserLocationPoint = if (locationState.latitude != null && locationState.longitude != null) {
        GeoPoint(locationState.latitude!!, locationState.longitude!!)
    } else {
        null
    }

    MapRadiusScreen(
        initialCenter = initialPoint,
        initialRadiusKm = radius,
        currentUserLocation = currentUserLocationPoint,
        locationViewModel = locationViewModel,
        onNavigateBack = { navController.popBackStack() },
        onFilterApplied = { geoPoint: GeoPoint, selectedRadius: Int ->
            val previousBackStackEntry = navController.previousBackStackEntry
            previousBackStackEntry?.savedStateHandle?.set("picked_lat", geoPoint.latitude)
            previousBackStackEntry?.savedStateHandle?.set("picked_lon", geoPoint.longitude)
            previousBackStackEntry?.savedStateHandle?.set("picked_radius", selectedRadius)
            navController.popBackStack()
        }
    )
}