package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.Navigator
import com.doar.app.navigator.AppNavigator
import com.doar.app.navigator.Screen
import com.doar.app.screen.RequestsScreen
import com.doar.app.viewmodel.RequestsViewModel

@Composable
fun RequestsRoute(
    navigator: AppNavigator,
    navController: NavHostController,
    viewModel: RequestsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    RequestsScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = { navController.popBackStack() },
        onNavigateToLogin = {
            navigator.navigateTo(Screen.Login.route)
        },
        onNavigateToOfferChat = { offerId, offerName ->
            navigator.navigateTo(
                Screen.OfferChat.createRoute(offerId, offerName)
            )
        },
        navigator = navigator,
        navController = navController
    )
}