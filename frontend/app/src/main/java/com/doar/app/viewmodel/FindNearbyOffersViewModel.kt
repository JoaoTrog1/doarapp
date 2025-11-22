package com.doar.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.FindNearbyOffer
import com.doar.app.navigator.AppNavigator
import com.doar.app.navigator.Screen
import com.doar.app.network.AuthRepository
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.network.PublicApiService
import com.doar.app.network.WebSocketService
import com.doar.app.util.AppMessageManager
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FindNearbyOffersScreenState(
    val findNearbyOffers: List<FindNearbyOffer> = emptyList(),

    val apiError: String? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,

    val page: Int = 0,
    val size: Int = 10,
    val totalPages: Int = 1,

    val radiusKm: Int = 10,
    val userLat: Double? = null,
    val userLon: Double? = null,

    val isUserLoggedIn: Boolean = false,
    val searchQuery: String = "",
    val categoryApiKey: String? = null
)

sealed interface FindNearbyOffersEvent {
    data class Refresh(val userLat: Double, val userLon: Double, val radius: Int) : FindNearbyOffersEvent
    data class SearchQueryChanged(val query: String) : FindNearbyOffersEvent
    data class OfferClicked(val offerId: String) : FindNearbyOffersEvent
    object LoadNextPage : FindNearbyOffersEvent

    object ManualRefresh : FindNearbyOffersEvent
    data class LocationChanged(val lat: Double, val lon: Double) : FindNearbyOffersEvent

    data class RadiusChanged(val radius: Int) : FindNearbyOffersEvent

    data class CategoryChanged(val apiKey: String?) : FindNearbyOffersEvent

    object Logout : FindNearbyOffersEvent
}

@HiltViewModel
class FindNearbyOffersViewModel @Inject constructor(
    private val  apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val authRepository: AuthRepository,
    private val webSocketService: WebSocketService,
    private val navigator: AppNavigator
) : ViewModel() {
    private val _uiState = MutableStateFlow(FindNearbyOffersScreenState())
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent = _navigationEvent.asSharedFlow()
    private val searchQueryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            authRepository.isLoggedIn.collect { isLoggedIn ->
                _uiState.update { it.copy(isUserLoggedIn = isLoggedIn) }
            }
        }
        searchQueryFlow
            .debounce(500L)
            .onEach { query ->
                _uiState.value.userLat?.let { lat ->
                    _uiState.value.userLon?.let { lon ->
                        refresh(lat, lon, _uiState.value.radiusKm, query)
                    }
                }
            }
            .launchIn(viewModelScope)

        webSocketService.notifications
            .onEach { payload ->
                val titleText = payload.title ?: "Nova Notificação"
                val messageText = payload.body ?: "Você tem uma nova mensagem."

                val action: () -> Unit = {
                    when (payload.type) {
                        "CHAT_MESSAGE" -> {
                            val offerId = payload.data?.get("offerId") ?: payload.data?.get("id")
                            val offerName = payload.data?.get("offerName") ?: "Chat"

                            if (offerId != null) {
                                navigator.navigateTo(Screen.OfferChat.createRoute(offerId, offerName))
                            }
                        }
                        "OFFER_REQUEST" -> {
                            navigator.navigateTo(Screen.Requests.route)
                        }
                    }
                }

                AppMessageManager.showMessage(
                    CustomMessage(
                        title = titleText,
                        text = messageText,
                        type = MessageType.NOTIFICATION,
                        onClick = action
                    )
                )
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: FindNearbyOffersEvent) {
        when (event) {
            is FindNearbyOffersEvent.Refresh -> refresh(
                userLat = event.userLat,
                userLon = event.userLon,
                radius = event.radius,
                query = _uiState.value.searchQuery
            )
            is FindNearbyOffersEvent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                searchQueryFlow.value = event.query
            }
            is FindNearbyOffersEvent.OfferClicked -> {
                viewModelScope.launch {
                    _navigationEvent.emit(event.offerId)
                }
            }
            FindNearbyOffersEvent.LoadNextPage -> loadNextPage()
            is FindNearbyOffersEvent.LocationChanged -> {
                refresh(event.lat, event.lon, _uiState.value.radiusKm, _uiState.value.searchQuery)
            }
            is FindNearbyOffersEvent.ManualRefresh -> {
                _uiState.value.userLat?.let { lat ->
                    _uiState.value.userLon?.let { lon ->
                        _uiState.update { it.copy(isRefreshing = true) }
                        refresh(lat, lon, _uiState.value.radiusKm, _uiState.value.searchQuery)
                    }
                }
            }
            is FindNearbyOffersEvent.RadiusChanged -> {
                _uiState.value.userLat?.let { lat ->
                    _uiState.value.userLon?.let { lon ->
                        refresh(lat, lon, event.radius, _uiState.value.searchQuery)
                    }
                }
            }
            is FindNearbyOffersEvent.CategoryChanged -> {
                _uiState.value.userLat?.let { lat ->
                    _uiState.value.userLon?.let { lon ->
                        _uiState.update { it.copy(categoryApiKey = event.apiKey) }
                        refresh(lat, lon, _uiState.value.radiusKm, _uiState.value.searchQuery, event.apiKey)
                    }
                }
            }
            is FindNearbyOffersEvent.Logout -> {
                viewModelScope.launch {
                    try {
                        apiService.logout()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        authRepository.clearTokens()
                    }
                }
            }
        }
    }

    private fun refresh(
        userLat: Double,
        userLon: Double,
        radius: Int,
        query: String? = _uiState.value.searchQuery,
        category: String? = _uiState.value.categoryApiKey
    ) {
        _uiState.update {
            it.copy(
                page = 0,
                findNearbyOffers = emptyList(),
                isLoading = true,
                apiError = null,
                userLat = userLat,
                userLon = userLon,
                radiusKm = radius,
                categoryApiKey = category
            )
        }
        fetchPage(userLat, userLon, 0, query, radius, category)
    }

    private fun loadNextPage() {
        val state = _uiState.value

        if (state.isLoading || state.page >= state.totalPages - 1) return
        if (state.userLat == null || state.userLon == null) return

        fetchPage(
            userLat = state.userLat,
            userLon = state.userLon,
            page = state.page + 1,
            query = state.searchQuery,
            radius = state.radiusKm,
            category = state.categoryApiKey
        )
    }

    private fun fetchPage(userLat: Double, userLon: Double, page: Int, query: String?, radius: Int, category: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, apiError = null) }

            when (val result = safeApiCall.execute {
                apiService.findNearbyOffers(
                    userLat = userLat,
                    userLon = userLon,
                    page = page,
                    size = _uiState.value.size,
                    radiusKm = radius.toDouble(),
                    name = query?.takeIf { it.isNotBlank() },
                    category = category
                )
            }) {
                is Resource.Success -> {
                    val pageResponse = result.data
                    if (pageResponse != null) {
                        _uiState.update { current ->
                            val newList =
                                if (page == 0) pageResponse.content
                                else (current.findNearbyOffers + pageResponse.content)

                            current.copy(
                                isLoading = false,
                                isRefreshing = false,
                                findNearbyOffers = newList,
                                page = pageResponse.page.number,
                                totalPages = pageResponse.page.totalPages,
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, findNearbyOffers = emptyList()) }
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, isRefreshing = false, apiError = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }
}