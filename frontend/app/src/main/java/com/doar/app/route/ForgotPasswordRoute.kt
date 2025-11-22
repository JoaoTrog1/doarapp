package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.doar.app.screen.ForgotPasswordScreen
import com.doar.app.viewmodel.ForgotPasswordViewModel

@Composable
fun ForgotPasswordRoute(
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    ForgotPasswordScreen(
        state = state,
        onIdentifierChanged = viewModel::onIdentifierChanged,
        onSubmit = viewModel::onSubmit,
        onBack = viewModel::onBack
    )
}