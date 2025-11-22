package com.doar.app.route


import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.doar.app.screen.CreateOfferScreen
import com.doar.app.viewmodel.CreateOfferViewModel
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.viewmodel.LocationViewModel
import org.osmdroid.util.GeoPoint

@Composable
fun CreateOfferRoute(
    viewModel: CreateOfferViewModel = hiltViewModel(),
    navController: NavController,
    locationViewModel: LocationViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        val pickedLat = savedStateHandle?.get<Double>("picked_lat")
        val pickedLon = savedStateHandle?.get<Double>("picked_lon")

        if (pickedLat != null && pickedLon != null) {
            val geoPoint = GeoPoint(pickedLat, pickedLon)

            locationViewModel.onEvent(LocationEvent.UpdateLocationManually(geoPoint))

            savedStateHandle.remove<Double>("picked_lat")
            savedStateHandle.remove<Double>("picked_lon")
        }
    }

    CreateOfferScreen (
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = viewModel::onNavigateBack,
        navController = navController,
        locationViewModel = locationViewModel

    )
}