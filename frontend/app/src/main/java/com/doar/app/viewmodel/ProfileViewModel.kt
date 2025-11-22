package com.doar.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.ApiResponse
import com.doar.app.model.ConfirmEmailChangeRequest
import com.doar.app.model.UpdateUserRequest
import com.doar.app.model.UpdateEmailRequest
import com.doar.app.model.UpdateUsernameRequest
import com.doar.app.model.User
import com.doar.app.navigator.AppNavigator
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.util.AppMessageManager
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val editName: String = "",
    val editBirthDate: String = "",
    val showEmailDialog: Boolean = false,
    val showUsernameDialog: Boolean = false,
    val showConfirmEmailDialog: Boolean = false,
    val editEmail: String = "",
    val editUsername: String = "",
    val confirmationCode: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val showDeleteDialog: Boolean = false
)

sealed interface ProfileEvent {
    object LoadProfile : ProfileEvent
    object BackClicked : ProfileEvent
    data class NameChanged(val name: String) : ProfileEvent
    data class BirthDateChanged(val date: String) : ProfileEvent
    data class EmailChanged(val email: String) : ProfileEvent
    data class UsernameChanged(val username: String) : ProfileEvent
    data class ConfirmationCodeChanged(val code: String) : ProfileEvent
    object OpenEmailDialog : ProfileEvent
    object DismissEmailDialog : ProfileEvent
    object SaveEmail : ProfileEvent
    object OpenUsernameDialog : ProfileEvent
    object DismissUsernameDialog : ProfileEvent
    object SaveUsername : ProfileEvent
    object OpenConfirmEmailDialog : ProfileEvent
    object DismissConfirmEmailDialog : ProfileEvent
    object ConfirmEmailChange : ProfileEvent
    object SavePersonalData : ProfileEvent
    object OpenDeleteDialog : ProfileEvent
    object DismissDeleteDialog : ProfileEvent
    object RequestDeletion : ProfileEvent
    object CancelDeletion : ProfileEvent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileState())
    val uiState = _uiState.asStateFlow()

    private val usernameRegex = "^[a-zA-Z0-9._-]+$".toRegex()
    private val emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}\$".toRegex()


    init {
        onEvent(ProfileEvent.LoadProfile)
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.LoadProfile -> loadProfile()
            ProfileEvent.BackClicked -> navigator.navigateUp()

            is ProfileEvent.NameChanged -> _uiState.update { it.copy(editName = event.name) }
            is ProfileEvent.BirthDateChanged -> _uiState.update { it.copy(editBirthDate = event.date) }
            is ProfileEvent.EmailChanged -> _uiState.update { it.copy(editEmail = event.email, emailError = validateEmail(event.email)) }
            is ProfileEvent.UsernameChanged -> _uiState.update { it.copy(editUsername = event.username, usernameError = validateUsername(event.username)) }
            is ProfileEvent.ConfirmationCodeChanged -> _uiState.update { it.copy(confirmationCode = event.code) }

            ProfileEvent.OpenEmailDialog -> _uiState.update { it.copy(showEmailDialog = true, editEmail = it.user?.email ?: "", emailError = null) }
            ProfileEvent.DismissEmailDialog -> _uiState.update { it.copy(showEmailDialog = false) }
            ProfileEvent.SaveEmail -> requestEmailChange()

            ProfileEvent.OpenUsernameDialog -> _uiState.update { it.copy(showUsernameDialog = true, editUsername = it.user?.username ?: "", usernameError = null) }
            ProfileEvent.DismissUsernameDialog -> _uiState.update { it.copy(showUsernameDialog = false) }
            ProfileEvent.SaveUsername -> saveUsername()

            ProfileEvent.OpenConfirmEmailDialog -> _uiState.update { it.copy(showConfirmEmailDialog = true, confirmationCode = "") }
            ProfileEvent.DismissConfirmEmailDialog -> _uiState.update { it.copy(showConfirmEmailDialog = false) }
            ProfileEvent.ConfirmEmailChange -> confirmEmailChange()

            ProfileEvent.SavePersonalData -> savePersonalData()

            ProfileEvent.OpenDeleteDialog -> _uiState.update { it.copy(showDeleteDialog = true) }
            ProfileEvent.DismissDeleteDialog -> _uiState.update { it.copy(showDeleteDialog = false) }
            ProfileEvent.RequestDeletion -> requestDeletion()
            ProfileEvent.CancelDeletion -> cancelDeletion()
        }
    }

    private fun requestDeletion() {
        _uiState.update { it.copy(isLoading = true, showDeleteDialog = false) }

        viewModelScope.launch {
            when (val result = safeApiCall.execute<ApiResponse<Void>> { apiService.requestAccountDeletion() }) {
                is Resource.Success -> {
                    AppMessageManager.showMessage(CustomMessage("Exclusão agendada. Você tem 7 dias para reverter.", MessageType.SUCCESS))
                    loadProfile()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun cancelDeletion() {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            when (val result = safeApiCall.execute<ApiResponse<Void>> { apiService.cancelAccountDeletion() }) {
                is Resource.Success -> {
                    AppMessageManager.showMessage(CustomMessage("Exclusão cancelada com sucesso!", MessageType.SUCCESS))
                    loadProfile()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }


    private fun validateUsername(username: String): String? {
        return when {
            username.isBlank() -> "O nome de usuário é obrigatório."
            username.length < 3 -> "Mínimo de 3 caracteres."
            !usernameRegex.matches(username) -> "Caracteres inválidos (use a-z, 0-9, ., _, -)."
            else -> null
        }
    }

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "O e-mail é obrigatório."
            !emailRegex.matches(email) -> "Formato de e-mail inválido."
            else -> null
        }
    }


    private fun requestEmailChange() {
        val state = _uiState.value
        val emailError = validateEmail(state.editEmail)

        if (emailError != null || state.user == null) {
            _uiState.update { it.copy(emailError = emailError ?: "Erro desconhecido.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, showEmailDialog = false) }

        viewModelScope.launch {
            val request = UpdateEmailRequest(email = state.editEmail)

            when (val result = safeApiCall.execute<ApiResponse<Void>> { apiService.requestEmailChange(request) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, editEmail = "", emailError = null) }
                    AppMessageManager.showMessage(CustomMessage("Verifique a caixa de entrada do NOVO e-mail para confirmar a alteração. Um código foi enviado.", MessageType.SUCCESS))
                    onEvent(ProfileEvent.OpenConfirmEmailDialog)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun saveUsername() {
        val state = _uiState.value
        val usernameError = validateUsername(state.editUsername)

        if (usernameError != null || state.user == null) {
            _uiState.update { it.copy(usernameError = usernameError ?: "Erro desconhecido.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, showUsernameDialog = false) }

        viewModelScope.launch {
            val request = UpdateUsernameRequest(username = state.editUsername)

            when (val result = safeApiCall.execute<ApiResponse<Void>> { apiService.updateUsername(request) }) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = it.user?.copy(username = state.editUsername),
                            usernameError = null
                        )
                    }
                    AppMessageManager.showMessage(CustomMessage("Nome de usuário atualizado!", MessageType.SUCCESS))
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }


    private fun loadProfile() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = safeApiCall.execute<ApiResponse<User>> { apiService.getMe() }) {
                is Resource.Success -> {
                    result.data?.data?.let { user ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                user = user,
                                editName = user.name,
                                editBirthDate = user.birthDate ?: ""
                            )
                        }
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun savePersonalData() {
        val state = _uiState.value
        if (state.editName.isBlank() || state.editBirthDate.isBlank()) return
        if (state.user == null) return

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val request = UpdateUserRequest(
                name = state.editName,
                birthDate = state.editBirthDate
            )

            when (val result = safeApiCall.execute<ApiResponse<User>> { apiService.updateMe(request) }) {
                is Resource.Success -> {
                    result.data?.data?.let { updatedUser ->
                        _uiState.update { it.copy(isLoading = false, user = updatedUser) }
                        AppMessageManager.showMessage(CustomMessage("Dados pessoais atualizados!", MessageType.SUCCESS))
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun confirmEmailChange() {
        val state = _uiState.value
        if (state.confirmationCode.isBlank() || state.user == null) return

        _uiState.update { it.copy(isLoading = true, showConfirmEmailDialog = false) }

        viewModelScope.launch {
            val request = ConfirmEmailChangeRequest(code = state.confirmationCode)

            when (val result = safeApiCall.execute<ApiResponse<Void>> { apiService.confirmEmailChange(request) }) {
                is Resource.Success -> {
                    loadProfile()
                    AppMessageManager.showMessage(CustomMessage("E-mail alterado com sucesso!", MessageType.SUCCESS))
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }
}