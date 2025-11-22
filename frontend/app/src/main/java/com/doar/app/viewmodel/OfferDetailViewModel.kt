package com.doar.app.viewmodel

import android.location.Location
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.model.LocationRepository
import com.doar.app.model.Offer
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OfferDetailState(
    val offer: Offer? = null,
    val isLoading: Boolean = false,
    val apiError: String? = null,
    val isRequesting: Boolean = false,
    val requestSuccess: Boolean = false,
    val requestApiError: String? = null,

    val userLatitude: Double? = null,
    val userLongitude: Double? = null,
    val distanceInKm: Double? = null,

    val offerAddress: String? = null
)

sealed interface OfferDetailEvent {
    object OnRequestClicked : OfferDetailEvent
    object OnFeedbackMessageShown : OfferDetailEvent
}

@HiltViewModel
class OfferDetailViewModel @Inject constructor(
    private val apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val savedStateHandle: SavedStateHandle,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfferDetailState())
    val uiState = _uiState.asStateFlow()

    init {
        val offerId: String? = savedStateHandle["offerId"]
        val userLatString: String? = savedStateHandle["userLat"]
        val userLonString: String? = savedStateHandle["userLon"]
        val userLat: Double? = userLatString?.toDoubleOrNull()
        val userLon: Double? = userLonString?.toDoubleOrNull()
        if (userLat != null && userLon != null) {
            _uiState.update { it.copy(userLatitude = userLat, userLongitude = userLon) }
        }
        if (offerId != null) {
            fetchOfferDetails(offerId)
        } else {
            _uiState.update { it.copy(apiError = "ID da oferta não encontrado.") }
        }
    }

    fun onEvent(event: OfferDetailEvent) {
        when (event) {
            is OfferDetailEvent.OnRequestClicked -> createOfferRequest()
            is OfferDetailEvent.OnFeedbackMessageShown -> {
                _uiState.update { it.copy(requestApiError = null, requestSuccess = false) }
            }
        }
    }

    private fun fetchOfferDetails(offerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, apiError = null) }

            when (val result = safeApiCall.execute { apiService.getOfferById(offerId).data }) {
                is Resource.Success -> {
                    val offer = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            offer = offer
                        )
                    }
                    calculateDistance()
                    if (offer != null) {
                        fetchOfferAddress(offer)
                    }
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

    private fun fetchOfferAddress(offer: Offer) {
        viewModelScope.launch {
            locationRepository.getAddressFromCoordinates(offer.latitude, offer.longitude)
                .onSuccess { detailedAddress ->
                    _uiState.update { it.copy(offerAddress = detailedAddress.fullAddress) }
                }
                .onFailure {
                    _uiState.update { it.copy(offerAddress = "Endereço não disponível") }
                }
        }
    }

    private fun calculateDistance() {
        val state = _uiState.value
        val userLat = state.userLatitude ?: return
        val userLon = state.userLongitude ?: return
        val offer = state.offer ?: return

        val distanceResults = FloatArray(1)
        Location.distanceBetween(
            userLat, userLon,
            offer.latitude, offer.longitude,
            distanceResults
        )

        val distanceInKm = distanceResults[0] / 1000.0
        _uiState.update { it.copy(distanceInKm = distanceInKm) }
    }

    private fun createOfferRequest() {
        val offerId = _uiState.value.offer?.id ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isRequesting = true, requestApiError = null, requestSuccess = false) }

            when (val result = safeApiCall.execute { apiService.createOfferRequest(offerId) }) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isRequesting = false,
                            requestSuccess = true
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isRequesting = false,
                            requestApiError = result.message
                        )
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }
}