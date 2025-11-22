package com.doar.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.R
import com.doar.app.model.DetailedAddress
import com.doar.app.model.LocationRepository
import com.doar.app.model.SearchedLocation
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import javax.inject.Inject

data class LocationState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<SearchedLocation> = emptyList()
)

sealed interface LocationEvent {
    object FetchCurrentUserLocation : LocationEvent
    data class UpdateLocationManually(val geoPoint: GeoPoint) : LocationEvent
    data class SearchQueryChanged(val query: String) : LocationEvent
    object ClearSearch : LocationEvent
    data class SetInitialLocation(val latitude: Double, val longitude: Double) : LocationEvent
}

@OptIn(FlowPreview::class)
@HiltViewModel
class LocationViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationState())
    val uiState = _uiState.asStateFlow()

    init {
        _uiState
            .onEach { state ->
                if (state.searchQuery.length < 2) {
                    _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
                    return@onEach
                }

                _uiState.update { it.copy(isSearching = true) }

                locationRepository.searchLocationByName(state.searchQuery)
                    .onSuccess { results ->
                        _uiState.update { it.copy(searchResults = results, isSearching = false) }
                    }
                    .onFailure {
                        _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
                    }
            }
            .debounce(500L)
            .distinctUntilChanged { old, new -> old.searchQuery == new.searchQuery }
            .launchIn(viewModelScope)
    }


    fun onEvent(event: LocationEvent) {
        when (event) {
            is LocationEvent.FetchCurrentUserLocation -> fetchUserLocation()
            is LocationEvent.UpdateLocationManually -> onLocationManuallyChanged(event.geoPoint)
            is LocationEvent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
            }
            is LocationEvent.ClearSearch -> {
                _uiState.update { it.copy(searchQuery = "", searchResults = emptyList()) }
            }
            is LocationEvent.SetInitialLocation -> {
                setInitialLocation(event.latitude, event.longitude)
            }
        }
    }

    suspend fun getAddressForLocation(geoPoint: GeoPoint): Result<DetailedAddress> {
        return locationRepository.getAddressFromCoordinates(geoPoint.latitude, geoPoint.longitude)
    }

    private fun fetchUserLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            locationRepository.getUserLocation()
                .onSuccess { userLocation ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latitude = userLocation.latitude,
                            longitude = userLocation.longitude,
                            address = userLocation.address
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    private fun onLocationManuallyChanged(geoPoint: GeoPoint) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            locationRepository.getAddressFromCoordinates(geoPoint.latitude, geoPoint.longitude)
                .onSuccess { address ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latitude = geoPoint.latitude,
                            longitude = geoPoint.longitude,
                            address = address.fullAddress,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latitude = geoPoint.latitude,
                            longitude = geoPoint.longitude,
                            address = context.getString(R.string.LOCATION_NOT_FOUND),
                            error = error.message
                        )
                    }
                }
        }
    }

    private fun setInitialLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            locationRepository.getAddressFromCoordinates(latitude, longitude)
                .onSuccess { address ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latitude = latitude,
                            longitude = longitude,
                            address = address.fullAddress,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latitude = latitude,
                            longitude = longitude,
                            address = context.getString(R.string.LOCATION_NOT_FOUND),
                            error = error.message
                        )
                    }
                }
        }
    }
}