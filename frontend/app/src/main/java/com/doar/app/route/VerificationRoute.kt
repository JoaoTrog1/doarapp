package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.doar.app.screen.VerificationScreen
import com.doar.app.viewmodel.VerificationViewModel

@Composable
fun VerificationRoute(
    viewModel: VerificationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.verificationSuccess) {
        if (state.verificationSuccess) {
            viewModel.onVerificationSuccessNavigation()
        }
    }

    VerificationScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = viewModel::onNavigateBack
    )
}