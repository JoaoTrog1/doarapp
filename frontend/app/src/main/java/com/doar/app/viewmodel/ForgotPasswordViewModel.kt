package com.doar.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.PasswordRecoveryRequest
import com.doar.app.navigator.AppNavigator
import com.doar.app.navigator.Screen
import com.doar.app.network.PublicApiService
import com.doar.app.util.AppMessageManager
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForgotPasswordState(
    val identifier: String = "",
    val error: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val apiService: PublicApiService,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordState())
    val uiState = _uiState.asStateFlow()

    fun onIdentifierChanged(value: String) {
        _uiState.update { it.copy(identifier = value, error = null) }
    }

    fun onSubmit() {
        if (_uiState.value.identifier.isBlank()) {
            _uiState.update { it.copy(error = "Preencha o e-mail ou nome de usuário") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = PasswordRecoveryRequest(_uiState.value.identifier)

            when (val result = safeApiCall.execute { apiService.forgotPassword(request) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    val email = result.data?.data?.get("email") ?: _uiState.value.identifier
                    navigator.navigateTo(Screen.ResetPassword.createRoute(email))
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun onBack() {
        navigator.navigateUp()
    }
}