package com.doar.app.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.DropdownField
import com.doar.app.components.Header
import com.doar.app.components.InputWithLabel
import com.doar.app.ui.theme.Dimens
import com.doar.app.viewmodel.CreateOfferEvent
import com.doar.app.viewmodel.CreateOfferScreenState
import com.doar.app.components.ImagePicker
import com.doar.app.components.LocationPicker
import com.doar.app.navigator.Screen
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.viewmodel.LocationViewModel

@Composable
fun CreateOfferScreen(
    state: CreateOfferScreenState,
    onEvent: (CreateOfferEvent) -> Unit,
    onNavigateBack: () -> Unit,
    navController: NavController,
    locationViewModel: LocationViewModel
) {

    val locationState by locationViewModel.uiState.collectAsState()

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                locationViewModel.onEvent(LocationEvent.FetchCurrentUserLocation)
            }
        }
    )

    LaunchedEffect(Unit) {
        if (locationState.latitude == null && locationState.longitude == null) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                locationViewModel.onEvent(LocationEvent.FetchCurrentUserLocation)
            } else {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.CREATE_OFFER_TITLE),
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
                    onChangeValue = { onEvent(CreateOfferEvent.NameChanged(it)) },
                    label = stringResource(id = R.string.TITLE_LABEL),
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.nameError?.let { stringResource(id = it) }
                )

                InputWithLabel(
                    value = state.descriptionValue,
                    onChangeValue = { onEvent(CreateOfferEvent.DescriptionChanged(it)) },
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
                        onEvent(CreateOfferEvent.CategoryChanged(category))
                    },
                    displayItem = { category -> stringResource(id = category.titleResId) },
                    modifier = Modifier.fillMaxWidth(),
                    errorMessage = state.categoryError?.let { stringResource(id = it) }
                )


                ImagePicker(
                    title = stringResource(R.string.IMAGES_LABEL),
                    selectedImages = state.selectedImages,
                    onImagesSelected = { uris -> onEvent(CreateOfferEvent.ImagesSelected(uris)) },
                    onImageRemoved = { uri -> onEvent(CreateOfferEvent.ImageRemoved(uri as Uri)) },
                    modifier = Modifier.fillMaxWidth()
                )


                LocationPicker(
                    label = stringResource(id = R.string.LOCATION_LABEL),
                    onLocationSelected = { lat, lon, address ->
                        onEvent(CreateOfferEvent.LocationUpdated(lat, lon, address))
                    },
                    errorMessage = state.locationError?.let { stringResource(id = it) },
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val currentLat = locationState.latitude?.toFloat()
                        val currentLon = locationState.longitude?.toFloat()
                        val route = Screen.MapPicker.createRoute(lat = currentLat, lon = currentLon)
                        navController.navigate(route)
                    },
                    viewModel = locationViewModel
                )

                AppButton(
                    text = stringResource(id = R.string.CREATE_OFFER_BUTTON_LABEL),
                    onClick = { onEvent(CreateOfferEvent.SubmitClicked) },
                    isLoading = state.isLoading
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateOfferScreenPreview() {
    DoaappTheme {
        CreateOfferScreen(
            state = CreateOfferScreenState(),
            onEvent = {},
            onNavigateBack = {},
            navController = rememberNavController(),
            locationViewModel = hiltViewModel()
        )
    }
}