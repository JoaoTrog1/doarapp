package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.doar.app.navigator.AppNavigator
import com.doar.app.navigator.Screen
import com.doar.app.viewmodel.FindNearbyOffersEvent
import com.doar.app.viewmodel.FindNearbyOffersViewModel
import com.doar.app.screen.FindNearbyOfferScreen
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.viewmodel.LocationViewModel
import kotlinx.coroutines.flow.collectLatest
import org.osmdroid.util.GeoPoint

@Composable
fun FindNearbyOffersRoute(
    navigator: AppNavigator,
    navController: NavHostController,
    viewModel: FindNearbyOffersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val locationViewModel: LocationViewModel = hiltViewModel()
    val locationState by locationViewModel.uiState.collectAsState()
    val shouldShowInitialLoading by remember(state.findNearbyOffers.size, locationState.isLoading, locationState.latitude, locationState.longitude) {
        derivedStateOf {
            (locationState.isLoading || locationState.latitude == null || locationState.longitude == null) && state.findNearbyOffers.isEmpty()
        }
    }

    LaunchedEffect(locationState.latitude, locationState.longitude) {
        val lat = locationState.latitude
        val lon = locationState.longitude
        if (lat != null && lon != null) {
            val radius = state.radiusKm
            if (state.userLat != lat || state.userLon != lon) {
                viewModel.onEvent(FindNearbyOffersEvent.Refresh(lat, lon, radius))
            }
        }
    }

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        val pickedLat = savedStateHandle?.get<Double>("picked_lat")
        val pickedLon = savedStateHandle?.get<Double>("picked_lon")
        val pickedRadius = savedStateHandle?.get<Int>("picked_radius")

        if (pickedLat != null && pickedLon != null && pickedRadius != null) {
            viewModel.onEvent(FindNearbyOffersEvent.Refresh(pickedLat, pickedLon, pickedRadius))
            locationViewModel.onEvent(LocationEvent.UpdateLocationManually(GeoPoint(pickedLat, pickedLon)))
            savedStateHandle.remove<Double>("picked_lat")
            savedStateHandle.remove<Double>("picked_lon")
            savedStateHandle.remove<Int>("picked_radius")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collectLatest { offerId ->
            val userLat = state.userLat
            val userLon = state.userLon
            navigator.navigateTo(
                Screen.OfferDetail.createRoute(offerId, userLat, userLon)
            )
        }
    }
    FindNearbyOfferScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateToLogin = {
            navigator.navigateTo(Screen.Login.route)
        },
        onNavigateToOfferRegistration = {
            if (state.isUserLoggedIn) {
                navigator.navigateTo(Screen.CreateOffer.route)
            } else {
                navigator.navigateTo(Screen.Login.route)
            }
        },
        locationViewModel = locationViewModel,
        navController = navController,
        navigator = navigator,
        isInitialLocationLoading = shouldShowInitialLoading,
        onNavigateToProfile = {
            navigator.navigateTo(Screen.Profile.route)
        },
    )
}