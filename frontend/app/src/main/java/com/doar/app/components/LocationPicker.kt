package com.doar.app.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.doar.app.navigator.Screen
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.viewmodel.LocationViewModel

@Composable
fun LocationPicker(
    modifier: Modifier = Modifier,
    label: String,
    onLocationSelected: (lat: Double, lon: Double, address: String) -> Unit,
    errorMessage: String?,
    viewModel: LocationViewModel,
    onClick: () -> Unit,
    radiusKm: Int? = null
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.latitude, state.longitude) {
        val lat = state.latitude
        val lon = state.longitude
        if (lat != null && lon != null) {
            if (state.address.isNotBlank()) {
                onLocationSelected.invoke(lat, lon, state.address)
            }
        }
    }

    LocationPickerField(
        address = state.address,
        onClick = onClick,
        label = label,
        isLoading = state.isLoading,
        errorMessage = errorMessage ?: state.error,
        modifier = modifier,
        radiusKm = radiusKm
    )
}