package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.doar.app.screen.CreateAccountScreen
import com.doar.app.viewmodel.CreateAccountViewModel

@Composable
fun CreateAccountRoute(
    viewModel: CreateAccountViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()


    LaunchedEffect(state.registrationSuccess) {
        if (state.registrationSuccess) {
            viewModel.onAccountCreatedSuccess()
        }
    }

    CreateAccountScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = viewModel::onNavigateBack
    )
}