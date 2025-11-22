package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.doar.app.screen.ResetPasswordScreen
import com.doar.app.viewmodel.ResetPasswordViewModel

@Composable
fun ResetPasswordRoute(
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    ResetPasswordScreen(
        state = state,
        onCodeChanged = viewModel::onCodeChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onSubmit = viewModel::onSubmit,
        onResend = viewModel::onResendCode,
        onBack = viewModel::onBack
    )
}