package com.doar.app.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.R
import com.doar.app.model.CreateUserRequest
import com.doar.app.navigator.AppNavigator
import com.doar.app.network.PublicApiService
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CreateAccountScreenState(
    val nameValue: String = "",
    val usernameValue: String = "",
    val emailValue: String = "",
    val passwordValue: String = "",
    val confirmPasswordValue: String = "",
    val birthDateValue: LocalDate = LocalDate.of(2000, 1, 1),
    val nameError: Int? = null,
    val usernameError: Int? = null,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val confirmPasswordError: Int? = null,
    val birthDateError: Int? = null,
    val isLoading: Boolean = false,
    val registrationSuccess: Boolean = false,
    val apiError: String? = null
)

sealed interface CreateAccountEvent {
    data class NameChanged(val value: String) : CreateAccountEvent
    data class UsernameChanged(val value: String) : CreateAccountEvent
    data class EmailChanged(val value: String) : CreateAccountEvent
    data class PasswordChanged(val value: String) : CreateAccountEvent
    data class ConfirmPasswordChanged(val value: String) : CreateAccountEvent
    data class BirthDateChanged(val value: LocalDate) : CreateAccountEvent
    object CreateAccountClicked : CreateAccountEvent
}

@HiltViewModel
class CreateAccountViewModel @Inject constructor(
    private val apiService: PublicApiService,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateAccountScreenState())
    val uiState = _uiState.asStateFlow()


    fun onEvent(event: CreateAccountEvent) {
        when (event) {
            is CreateAccountEvent.NameChanged -> _uiState.update { it.copy(nameValue = event.value, nameError = null) }
            is CreateAccountEvent.UsernameChanged -> _uiState.update { it.copy(usernameValue = event.value, usernameError = null) }
            is CreateAccountEvent.EmailChanged -> _uiState.update { it.copy(emailValue = event.value, emailError = null) }
            is CreateAccountEvent.PasswordChanged -> _uiState.update { it.copy(passwordValue = event.value, passwordError = null, confirmPasswordError = null) }
            is CreateAccountEvent.ConfirmPasswordChanged -> _uiState.update { it.copy(confirmPasswordValue = event.value, confirmPasswordError = null) }
            is CreateAccountEvent.BirthDateChanged -> _uiState.update { it.copy(birthDateValue = event.value, birthDateError = null) }
            CreateAccountEvent.CreateAccountClicked -> submitForm()
        }
    }

    private fun submitForm() {
        if (!validateAllFields()) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val currentState = _uiState.value

            val request = CreateUserRequest(
                name = currentState.nameValue,
                username = currentState.usernameValue,
                email = currentState.emailValue,
                password = currentState.passwordValue,
                birthDate = currentState.birthDateValue
            )

            when (val result = safeApiCall.execute { apiService.createUser(request) }) {
                is Resource.Success -> _uiState.update { it.copy(isLoading = false, registrationSuccess = true) }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, apiError = result.message) }
                else -> { }
            }
        }
    }

    private fun validateAllFields(): Boolean {
        val currentState = _uiState.value

        val nameError = if (currentState.nameValue.isBlank()) {
            R.string.ERROR_FIELD_REQUIRED
        } else if (currentState.nameValue.length < 3) {
            R.string.ERROR_NAME_TOO_SHORT
        } else {
            null
        }

        val usernameRegex = "^[a-zA-Z0-9._-]+$".toRegex()
        val usernameError = if (currentState.usernameValue.isBlank()) {
            R.string.ERROR_FIELD_REQUIRED
        } else if (currentState.usernameValue.length < 3) {
            R.string.ERROR_USERNAME_TOO_SHORT
        } else if (!usernameRegex.matches(currentState.usernameValue)) {
            R.string.ERROR_USERNAME_INVALID
        } else {
            null
        }

        val emailError = if (currentState.emailValue.isBlank()) {
            R.string.ERROR_FIELD_REQUIRED
        } else if (!Patterns.EMAIL_ADDRESS.matcher(currentState.emailValue).matches()) {
            R.string.ERROR_INVALID_EMAIL
        } else {
            null
        }

        val passwordError = if (currentState.passwordValue.isBlank()) {
            R.string.ERROR_FIELD_REQUIRED
        } else if (currentState.passwordValue.length < 8) {
            R.string.ERROR_PASSWORD_TOO_SHORT
        } else {
            null
        }

        val confirmPasswordError = if (passwordError == null && currentState.passwordValue != currentState.confirmPasswordValue) {
            R.string.ERROR_PASSWORDS_DO_NOT_MATCH
        } else {
            null
        }

        val tenYearsAgo = LocalDate.now().minusYears(10)
        val birthDateError = if (currentState.birthDateValue.isAfter(LocalDate.now())) {
            R.string.ERROR_DATE_IN_FUTURE
        } else if (currentState.birthDateValue.isAfter(tenYearsAgo)) {
            R.string.BIRTHDATE_ERROR_TOO_YOUNG
        } else {
            null
        }

        _uiState.update {
            it.copy(
                nameError = nameError,
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
                birthDateError = birthDateError
            )
        }

        return listOf(nameError, usernameError, emailError, passwordError, confirmPasswordError, birthDateError).all { it == null }
    }

    fun onAccountCreatedSuccess() {
        navigator.navigateUp()
    }

    fun onNavigateBack() {
        navigator.navigateUp()
    }
}