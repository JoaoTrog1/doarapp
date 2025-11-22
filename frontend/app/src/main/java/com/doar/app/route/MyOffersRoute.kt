package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import com.doar.app.navigator.AppNavigator
import com.doar.app.navigator.Screen
import com.doar.app.screen.MyOffersScreen
import com.doar.app.viewmodel.MyOffersEvent
import com.doar.app.viewmodel.MyOffersViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MyOffersRoute(
    navigator: AppNavigator,
    navController: NavHostController,
    viewModel: MyOffersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collectLatest { offerId ->
            navigator.navigateTo(Screen.EditOffer.createRoute(offerId))
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onEvent(MyOffersEvent.Refresh)
        }
    }

    MyOffersScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = { navController.popBackStack() },
        onNavigateToLogin = {
            navigator.navigateTo(Screen.Login.route)
        },
        navigator = navigator,
        navController = navController
    )
}
