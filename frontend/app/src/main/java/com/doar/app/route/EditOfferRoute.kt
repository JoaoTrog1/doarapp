package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.doar.app.navigator.AppNavigator
import com.doar.app.screen.EditOfferScreen
import com.doar.app.viewmodel.EditOfferViewModel

@Composable
fun EditOfferRoute(
    offerId: String,
    navigator: AppNavigator,
    navController: NavHostController,
    viewModel: EditOfferViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(offerId) {
        viewModel.loadOffer(offerId)
    }

    LaunchedEffect(state.offerSaved) {
        if (state.offerSaved) {
            viewModel.onNavigateBack()
        }
    }

    EditOfferScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = { navController.popBackStack() },
        navController = navController,
    )}