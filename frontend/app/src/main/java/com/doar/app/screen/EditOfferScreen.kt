package com.doar.app.screen

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.DropdownField
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.ui.theme.Dimens
import com.doar.app.components.ImagePicker
import com.doar.app.components.LocationPicker
import com.doar.app.navigator.Screen
import com.doar.app.viewmodel.EditOfferEvent
import com.doar.app.viewmodel.EditOfferScreenState
import com.doar.app.viewmodel.LocationViewModel
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.util.AppMessageManager

@Composable
fun EditOfferScreen(
    state: EditOfferScreenState,
    onEvent: (EditOfferEvent) -> Unit,
    onNavigateBack: () -> Unit,
    navController: NavController,
    locationViewModel: LocationViewModel = hiltViewModel()
) {
    val locationState by locationViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.offerSaved) {
        if (state.offerSaved) {
            AppMessageManager.showMessage(
                CustomMessage(
                    context.getString(R.string.OFFER_SAVED_SUCCESS),
                    MessageType.SUCCESS
                )
            )
        }
    }

    LaunchedEffect(state.offerLoaded, state.latitude, state.longitude) {
        if (state.offerLoaded && state.latitude != null && state.longitude != null) {
            if (locationState.latitude == null || locationState.longitude == null) {
                locationViewModel.onEvent(
                    LocationEvent.SetInitialLocation(
                        state.latitude,
                        state.longitude
                    )
                )
            }
        }
    }

    val pickedLat by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("picked_lat", null as Double?)
        ?.collectAsState() ?: remember { mutableStateOf(null) }

    val pickedLon by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("picked_lon", null as Double?)
        ?.collectAsState() ?: remember { mutableStateOf(null) }

    LaunchedEffect(pickedLat, pickedLon) {
        if (pickedLat != null && pickedLon != null) {
            val geoPoint = org.osmdroid.util.GeoPoint(pickedLat!!, pickedLon!!)
            locationViewModel.onEvent(LocationEvent.UpdateLocationManually(geoPoint))
            navController.currentBackStackEntry?.savedStateHandle?.remove<Double>("picked_lat")
            navController.currentBackStackEntry?.savedStateHandle?.remove<Double>("picked_lon")
        }
    }

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.EDIT_OFFER_TITLE),
                startIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.BACK),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            state.isLoading && !state.offerLoaded -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            state.apiError != null -> {
                Text(
                    text = state.apiError,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(Dimens.PaddingMedium).fillMaxWidth()
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.primary),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(topStart = Dimens.CornerRadiusExtraLarge, topEnd = Dimens.CornerRadiusExtraLarge)
                            )
                            .padding(Dimens.PaddingMedium)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        InputWithLabel(
                            value = state.nameValue,
                            onChangeValue = { onEvent(EditOfferEvent.NameChanged(it)) },
                            label = stringResource(id = R.string.TITLE_LABEL),
                            modifier = Modifier.fillMaxWidth(),
                            errorMessage = state.nameError?.let { stringResource(id = it) }
                        )

                        InputWithLabel(
                            value = state.descriptionValue,
                            onChangeValue = { onEvent(EditOfferEvent.DescriptionChanged(it)) },
                            label = stringResource(id = R.string.DESCRIPTION_LABEL),
                            modifier = Modifier.fillMaxWidth(),
                            errorMessage = state.descriptionError?.let { stringResource(id = it) },
                            singleLine = false,
                            minLines = 3
                        )

                        val selectedCategoryObject = state.categoryOptions.find {
                            it.apiKey == state.categoryValue
                        }

                        DropdownField(
                            label = "Categoria",
                            options = state.categoryOptions,
                            selectedValue = selectedCategoryObject,
                            onValueSelected = { category ->
                                onEvent(EditOfferEvent.CategoryChanged(category))
                            },
                            displayItem = { category -> stringResource(id = category.titleResId) },
                            modifier = Modifier.fillMaxWidth(),
                            errorMessage = state.categoryError?.let { stringResource(id = it) }
                        )

                        val imagesForDisplay: List<Any> =
                            state.existingImages.map { it.url } +
                                    state.newLocalImageUris

                        ImagePicker(
                            title = stringResource(R.string.IMAGES_LABEL),
                            selectedImages = imagesForDisplay,

                            onImageRemoved = { item ->
                                when (item) {
                                    is String -> {
                                        val remoteImage = state.existingImages.find { it.url == item }
                                        remoteImage?.let {
                                            onEvent(EditOfferEvent.RemoteImageRemoved(it.id))
                                        }
                                    }
                                    is Uri -> {
                                        onEvent(EditOfferEvent.LocalImageRemoved(item))
                                    }
                                }
                            },

                            onImagesSelected = { uris -> onEvent(EditOfferEvent.ImagesSelected(uris)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        LocationPicker(
                            label = stringResource(id = R.string.LOCATION_LABEL),
                            onLocationSelected = { lat, lon, address ->
                                onEvent(EditOfferEvent.LocationUpdated(lat, lon, address))
                            },
                            errorMessage = state.locationError?.let { stringResource(id = it) },
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val initialLat = state.latitude?.toFloat() ?: locationState.latitude?.toFloat()
                                val initialLon = state.longitude?.toFloat() ?: locationState.longitude?.toFloat()
                                val route = Screen.MapPicker.createRoute(lat = initialLat, lon = initialLon)
                                navController.navigate(route)
                            },
                            viewModel = locationViewModel
                        )

                        AppButton(
                            text = stringResource(id = R.string.SAVE_CHANGES_BUTTON_LABEL),
                            onClick = { onEvent(EditOfferEvent.SubmitClicked) },
                            isLoading = state.isLoading
                        )
                    }
                }
            }
        }
    }
}