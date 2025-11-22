package com.doar.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.MyOffersResponse
import com.doar.app.network.AuthRepository
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.util.AppMessageManager
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyOffersScreenState(
    val offers: List<MyOffersResponse> = emptyList(),

    val apiError: String? = null,
    val isLoading: Boolean = false,

    val page: Int = 0,
    val size: Int = 10,
    val totalPages: Int = 1,

    val userId: String? = null,
    val isUserLoggedIn: Boolean = false,
)

sealed class MyOffersEvent {
    data class OnEditOfferClick(val offerId: String) : MyOffersEvent()
    data class OnDeleteOfferClick(val offerId: String) : MyOffersEvent()
    object Refresh : MyOffersEvent()
    object LoadNextPage : MyOffersEvent()
}

@HiltViewModel
class MyOffersViewModel @Inject constructor(
    private val apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyOffersScreenState())
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            val userId = authRepository.getId()

            if (!userId.isNullOrBlank()) {
                _uiState.update { it.copy(userId = userId) }
                refresh()
            } else {
                _uiState.update { it.copy(apiError = "BAD_CREDENTIALS") }
            }

            authRepository.isLoggedIn.collect { isLoggedIn ->
                _uiState.update { it.copy(isUserLoggedIn = isLoggedIn) }
            }
        }
    }

    fun onEvent(event: MyOffersEvent) {
        when (event) {
            MyOffersEvent.Refresh -> refresh()
            MyOffersEvent.LoadNextPage -> loadNextPage()
            is MyOffersEvent.OnEditOfferClick -> {
                viewModelScope.launch {
                    _navigationEvent.emit(event.offerId)
                }
            }
            is MyOffersEvent.OnDeleteOfferClick -> deleteOffer(event.offerId)
        }
    }

    private fun refresh() {
        val state = _uiState.value
        if (state.userId.isNullOrBlank()) return

        _uiState.update {
            it.copy(
                offers = emptyList(),
                page = 0,
                apiError = null,
                isLoading = true
            )
        }
        fetchPage(0)
    }

    private fun loadNextPage() {
        val state = _uiState.value

        if (state.isLoading || state.page >= state.totalPages - 1) return
        fetchPage(state.page + 1)
    }

    private fun fetchPage(page: Int) {
        val state = _uiState.value
        val userId = state.userId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, apiError = null) }

            when (val result = safeApiCall.execute {
                apiService.myOffers(
                    userId = userId,
                    page = page,
                    size = state.size
                )
            }) {
                is Resource.Success -> {
                    val apiResponse = result.data
                    val pageData = apiResponse?.data

                    if (pageData != null) {
                        val newOffers =
                            if (page == 0) pageData.content
                            else state.offers + pageData.content

                        _uiState.update {
                            it.copy(
                                offers = newOffers,
                                page = pageData.page.number,
                                totalPages = pageData.page.totalPages,
                                isLoading = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, offers = emptyList()) }
                    }
                }

                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, apiError = result.message) }
                }

                is Resource.Loading -> {}
            }
        }
    }
    private fun deleteOffer(offerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, apiError = null) }

            when (val result = safeApiCall.execute {
                apiService.deleteOffer(offerId = offerId)
            }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    refresh()
                    AppMessageManager.showMessage(CustomMessage("Doação excluída com sucesso!", MessageType.SUCCESS))
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            apiError = result.message
                        )
                    }
                }

                is Resource.Loading -> {}
            }
        }
    }
}