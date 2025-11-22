package com.doar.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.model.RequestsResponse
import com.doar.app.network.AuthRepository
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RequestsScreenState(
    val receivedRequests: List<RequestsResponse> = emptyList(),
    val receivedPage: Int = 0,
    val receivedTotalPages: Int = 1,
    val isReceivedLoading: Boolean = false,
    val receivedApiError: String? = null,

    val madeRequests: List<RequestsResponse> = emptyList(),
    val madePage: Int = 0,
    val madeTotalPages: Int = 1,
    val isMadeLoading: Boolean = false,
    val madeApiError: String? = null,

    val size: Int = 10,
    val userId: String? = null,
    val isUserLoggedIn: Boolean = false,
    val isActionLoading: Boolean = false
)

sealed interface RequestsEvent {
    object Refresh : RequestsEvent
    data class LoadReceivedPage(val page: Int) : RequestsEvent
    data class LoadMadePage(val page: Int) : RequestsEvent
    data class AcceptRequest(val offerId: String, val requestId: String) : RequestsEvent
    data class RejectRequest(val offerId: String, val requestId: String) : RequestsEvent
    data class CancelRequest(val offerId: String, val requestId: String) : RequestsEvent
}


@HiltViewModel
class RequestsViewModel @Inject constructor(
    private val apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestsScreenState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val userId = authRepository.getId()

            if (!userId.isNullOrBlank()) {
                _uiState.update { it.copy(userId = userId) }
                refresh()
            } else {
                _uiState.update { it.copy(receivedApiError = "BAD_CREDENTIALS") }
            }

            authRepository.isLoggedIn.collect { isLoggedIn ->
                _uiState.update { it.copy(isUserLoggedIn = isLoggedIn) }
            }
        }
    }

    fun onEvent(event: RequestsEvent) {
        when (event) {
            is RequestsEvent.Refresh -> refresh()
            is RequestsEvent.LoadReceivedPage -> fetchReceivedPage(event.page)
            is RequestsEvent.LoadMadePage -> fetchMadePage(event.page)
            is RequestsEvent.AcceptRequest -> acceptRequest(event.offerId, event.requestId)
            is RequestsEvent.RejectRequest -> rejectRequest(event.offerId, event.requestId)
            is RequestsEvent.CancelRequest -> cancelRequest(event.offerId, event.requestId)
        }
    }

    private fun refresh() {
        val state = _uiState.value
        if (state.userId.isNullOrBlank()) return

        _uiState.update {
            it.copy(
                receivedRequests = emptyList(),
                receivedPage = 0,
                receivedApiError = null,

                madeRequests = emptyList(),
                madePage = 0,
                madeApiError = null,
                isActionLoading = false
            )
        }

        fetchReceivedPage(0)
        fetchMadePage(0)
    }

    private fun fetchReceivedPage(page: Int) {
        val state = _uiState.value
        val userId = state.userId ?: return

        if (state.isReceivedLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isReceivedLoading = true, receivedApiError = null) }

            when (val result = safeApiCall.execute {
                apiService.receivedRequests(
                    userId = userId,
                    page = page,
                    size = state.size
                )
            }) {
                is Resource.Success -> {
                    val apiResponse = result.data
                    val pageData = apiResponse?.data

                    if (pageData != null) {
                        _uiState.update {
                            it.copy(
                                receivedRequests = if (page == 0) pageData.content else it.receivedRequests + pageData.content,
                                receivedPage = pageData.page.number,
                                receivedTotalPages = pageData.page.totalPages,
                                isReceivedLoading = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isReceivedLoading = false) }
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isReceivedLoading = false,
                            receivedApiError = result.message
                        )
                    }
                }

                is Resource.Loading -> {}
            }
        }
    }

    private fun fetchMadePage(page: Int) {
        val state = _uiState.value
        val userId = state.userId ?: return

        if (state.isMadeLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isMadeLoading = true, madeApiError = null) }

            when (val result = safeApiCall.execute {
                apiService.madeRequests(
                    userId = userId,
                    page = page,
                    size = state.size
                )
            }) {
                is Resource.Success -> {
                    val apiResponse = result.data
                    val pageData = apiResponse?.data

                    if (pageData != null) {
                        _uiState.update {
                            it.copy(
                                madeRequests = if (page == 0) pageData.content else it.madeRequests + pageData.content,
                                madePage = pageData.page.number,
                                madeTotalPages = pageData.page.totalPages,
                                isMadeLoading = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isMadeLoading = false) }
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isMadeLoading = false,
                            madeApiError = result.message
                        )
                    }
                }

                is Resource.Loading -> {}
            }
        }
    }

    private fun acceptRequest(offerId: String, requestId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, receivedApiError = null) }

            when (safeApiCall.execute { apiService.acceptRequest(offerId, requestId) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionLoading = false) }
                    refresh()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isActionLoading = false, receivedApiError = "Falha ao aceitar solicitação.")
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun rejectRequest(offerId: String, requestId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, receivedApiError = null) }

            when (safeApiCall.execute { apiService.rejectRequest(offerId, requestId) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionLoading = false) }
                    refresh()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isActionLoading = false, receivedApiError = "Falha ao recusar solicitação.")
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun cancelRequest(offerId: String, requestId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, madeApiError = null) }

            when (safeApiCall.execute { apiService.cancelRequest(offerId, requestId) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isActionLoading = false) }
                    refresh()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isActionLoading = false, madeApiError = "Falha ao cancelar solicitação.")
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }
}