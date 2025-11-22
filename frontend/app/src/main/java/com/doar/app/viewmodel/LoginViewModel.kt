package com.doar.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.navOptions
import com.doar.app.R
import com.doar.app.model.DeviceInfo
import com.doar.app.model.LoginRequest
import com.doar.app.navigator.AppNavigator
import com.doar.app.network.AuthRepository
import com.doar.app.navigator.Screen
import com.doar.app.network.PublicApiService
import com.doar.app.util.DeviceIdUtils
import com.doar.app.util.FcmTokenUtils
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginScreenState(
    val loginValue: String = "",
    val passwordValue: String = "",
    val loginError: Int? = null,
    val passwordError: Int? = null,
    val apiError: String? = null,
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false
)

sealed interface LoginEvent {
    data class LoginChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    object LoginClicked : LoginEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val apiService: PublicApiService,
    private val authRepository: AuthRepository,
    private val deviceIdUtils: DeviceIdUtils,
    private val fcmTokenUtils: FcmTokenUtils,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginScreenState())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.LoginChanged -> {
                _uiState.update { it.copy(loginValue = event.value, loginError = null) }
            }
            is LoginEvent.PasswordChanged -> {
                _uiState.update { it.copy(passwordValue = event.value, passwordError = null) }
            }
            LoginEvent.LoginClicked -> {
                submitForm()
            }
        }
    }

    private fun submitForm() {
        if (validateForm()) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val deviceId = deviceIdUtils.getOrGenerateDeviceId()
            val pushToken = fcmTokenUtils.getFcmToken()

            if (pushToken == null) {
                _uiState.update { it.copy(isLoading = false, apiError = R.string.GENERIC_MESSAGE.toString()) }
                return@launch
            }

            val deviceInfo = DeviceInfo(deviceId, pushToken)
            val loginRequest = LoginRequest(
                login = _uiState.value.loginValue,
                password = _uiState.value.passwordValue,
                deviceInfo = deviceInfo
            )

            when (val result = safeApiCall.execute { apiService.login(loginRequest) }) {
                is Resource.Success -> {
                    result.data?.data?.let { response ->
                        authRepository.saveTokens(
                            id = response.id,
                            name = response.name,
                            accessToken = response.accessToken,
                            refreshToken = response.refreshToken
                        )
                    }
                    _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    if (result.errorCode == "ACCOUNT_NOT_CONFIRMED") {
                        val emailToVerify = result.details?.get("email") ?: _uiState.value.loginValue
                        navigator.navigateTo(Screen.Verification.createRoute(emailToVerify))
                    } else {
                        _uiState.update { it.copy(apiError = result.message) }
                    }
                }
                is Resource.Loading -> {  }
            }
        }
    }

    private fun validateForm(): Boolean {
        val currentState = _uiState.value
        val loginError = if (currentState.loginValue.isBlank()){
            R.string.ERROR_FIELD_REQUIRED
        } else {
            null
        }
        val passwordError = if (currentState.passwordValue.isBlank()){
            R.string.ERROR_FIELD_REQUIRED
        } else {
            null
        }

        _uiState.update {
            it.copy(
                loginError = loginError,
                passwordError = passwordError
            )
        }

        return loginError != null || passwordError != null
    }

    fun onNavigateBack() {
        navigator.navigateUp()
    }

    fun onCreateAccountClick() {
        navigator.navigateTo(Screen.CreateAccount.route)
    }

    fun onLoginSuccessNavigation() {
        val options = navOptions {
            popUpTo(Screen.FindNearbyOffers.route) { inclusive = true }
        }
        navigator.navigateTo(Screen.FindNearbyOffers.route, options)
    }

    fun onForgotPasswordClick() {
        navigator.navigateTo(Screen.ForgotPassword.route)
    }
}