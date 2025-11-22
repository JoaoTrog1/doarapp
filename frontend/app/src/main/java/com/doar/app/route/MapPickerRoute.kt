package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.doar.app.screen.MapPickerScreen
import com.doar.app.viewmodel.LocationViewModel
import org.osmdroid.util.GeoPoint

@Composable
fun MapPickerRoute(
    navController: NavController,
    lat: Float,
    lon: Float
) {
    val locationViewModel: LocationViewModel = hiltViewModel()
    val locationState by locationViewModel.uiState.collectAsState()

    val initialPoint = if (lat != -1f && lon != -1f) {
        GeoPoint(lat.toDouble(), lon.toDouble())
    } else {
        null
    }

    val currentUserLocationPoint = if (locationState.latitude != null && locationState.longitude != null) {
        GeoPoint(locationState.latitude!!, locationState.longitude!!)
    } else {
        null
    }

    MapPickerScreen(
        initialCenter = initialPoint,
        currentUserLocation = currentUserLocationPoint,
        locationViewModel = locationViewModel,
        onNavigateBack = { navController.popBackStack() },
        onLocationSelected = { geoPoint ->
            val previousBackStackEntry = navController.previousBackStackEntry
            previousBackStackEntry?.savedStateHandle?.set("picked_lat", geoPoint.latitude)
            previousBackStackEntry?.savedStateHandle?.set("picked_lon", geoPoint.longitude)
            navController.popBackStack()
        }
    )
}