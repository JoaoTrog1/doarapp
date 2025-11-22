package com.doar.app.route

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.doar.app.navigator.AppNavigator
import com.doar.app.screen.OfferDetailScreen
import com.doar.app.viewmodel.LocationViewModel
import com.doar.app.viewmodel.OfferDetailEvent
import com.doar.app.viewmodel.OfferDetailViewModel

@Composable
fun OfferDetailRoute(
    navigator: AppNavigator,
    viewModel: OfferDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    val view = LocalView.current
    val window = (view.context as Activity).window
    val insetsController = WindowInsetsControllerCompat(window, view)

    DisposableEffect(Unit) {
        val wasLight = insetsController.isAppearanceLightStatusBars

        insetsController.isAppearanceLightStatusBars = true

        onDispose {
            insetsController.isAppearanceLightStatusBars = wasLight
        }
    }


    OfferDetailScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = {
            navigator.navigateUp()
        }
    )
}