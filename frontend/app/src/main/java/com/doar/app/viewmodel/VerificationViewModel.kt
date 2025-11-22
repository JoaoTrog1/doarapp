package com.doar.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.R
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.RequestNewRequest
import com.doar.app.model.VerifyAccountRequest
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

data class VerificationScreenState(
    val codeValue: String = "",
    val login: String = "",
    val codeError: Int? = null,
    val apiError: String? = null,
    val isLoading: Boolean = false,
    val verificationSuccess: Boolean = false,
    val resendSuccess: Boolean = false
)

sealed interface VerificationEvent {
    data class CodeChanged(val value: String) : VerificationEvent
    object VerifyClicked : VerificationEvent
    object ResendCodeClicked : VerificationEvent
}

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val apiService: PublicApiService,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerificationScreenState())
    val uiState = _uiState.asStateFlow()

    init {
        val userLogin = savedStateHandle.get<String>("login") ?: ""
        _uiState.update { it.copy(login = userLogin) }
    }

    fun onEvent(event: VerificationEvent) {
        when (event) {
            is VerificationEvent.CodeChanged -> {
                codeChanged(event.value)
            }
            VerificationEvent.VerifyClicked -> {
                verify()
            }
            VerificationEvent.ResendCodeClicked -> {
                resendCode()
            }
        }
    }

    private fun codeChanged(value: String) {
        val filteredCode = value.filter { it.isDigit() }.take(6)
        _uiState.update {
            it.copy(
                codeValue = filteredCode,
                codeError = if (filteredCode.length == 6 || filteredCode.isEmpty())
                    null
                else
                    R.string.ERROR_VERIFICATION_CODE_SIZE
            )
        }
    }

    private fun verify() {
        if (validateForm()) {
            return
        }

        _uiState.update { it.copy(isLoading = true, apiError = null) }

        viewModelScope.launch {
            val request = VerifyAccountRequest(
                login = _uiState.value.login,
                code = _uiState.value.codeValue
            )

            when (val result = safeApiCall.execute { apiService.verifyAccount(request) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, verificationSuccess = true) }
                    AppMessageManager.showMessage(CustomMessage("Código de verificação validado com sucesso.", MessageType.SUCCESS));
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, apiError = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun resendCode() {
        _uiState.update { it.copy(isLoading = true, apiError = null, resendSuccess = false) }

        viewModelScope.launch {
            val request = RequestNewRequest(login = _uiState.value.login)

            when (val result = safeApiCall.execute { apiService.requestNew(request) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, resendSuccess = true) }
                    AppMessageManager.showMessage(CustomMessage("Código de verificação reenviado. Verifique seu e-mail.", MessageType.INFO));
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, apiError = result.message)
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun validateForm(): Boolean {
        val currentState = _uiState.value

        val codeError = when {
            currentState.codeValue.isBlank() -> R.string.ERROR_FIELD_REQUIRED
            currentState.codeValue.length != 6 -> R.string.ERROR_VERIFICATION_CODE_SIZE
            else -> null
        }

        _uiState.update { it.copy(codeError = codeError) }
        return codeError != null
    }

    fun onNavigateBack() {
        navigator.navigateUp()
    }

    fun onVerificationSuccessNavigation() {
        navigator.navigateTo(Screen.Login.route)
    }
}