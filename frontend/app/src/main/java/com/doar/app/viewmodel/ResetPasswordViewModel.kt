package com.doar.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.PasswordRecoveryRequest
import com.doar.app.model.ResetPasswordRequest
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

data class ResetPasswordState(
    val identifier: String = "",
    val code: String = "",
    val newPassword: String = "",
    val error: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val apiService: PublicApiService,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResetPasswordState())
    val uiState = _uiState.asStateFlow()

    init {
        val identifier = savedStateHandle.get<String>("identifier") ?: ""
        _uiState.update { it.copy(identifier = identifier) }
    }

    fun onCodeChanged(value: String) {
        val filtered = value.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(code = filtered, error = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(newPassword = value, error = null) }
    }

    fun onSubmit() {
        if (_uiState.value.code.length != 6 || _uiState.value.newPassword.length < 8) {
            _uiState.update { it.copy(error = "Verifique o código e a senha (mín 8 caracteres)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = ResetPasswordRequest(
                identifier = _uiState.value.identifier,
                code = _uiState.value.code,
                newPassword = _uiState.value.newPassword
            )

            when (val result = safeApiCall.execute { apiService.resetPassword(request) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    AppMessageManager.showMessage(CustomMessage("Senha alterada com sucesso!", MessageType.SUCCESS))
                    navigator.navigateTo(Screen.Login.route)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun onResendCode() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = PasswordRecoveryRequest(_uiState.value.identifier)

            when (val result = safeApiCall.execute { apiService.forgotPassword(request) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    AppMessageManager.showMessage(CustomMessage("Código reenviado para o e-mail.", MessageType.INFO))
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