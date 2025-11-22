package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.doar.app.screen.LoginScreen
import com.doar.app.viewmodel.LoginViewModel

@Composable
fun LoginRoute(
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) {
            viewModel.onLoginSuccessNavigation()
        }
    }

    LoginScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = viewModel::onNavigateBack,
        onCreateAccountClick = viewModel::onCreateAccountClick,
        onForgotPasswordClick = viewModel::onForgotPasswordClick
    )
}