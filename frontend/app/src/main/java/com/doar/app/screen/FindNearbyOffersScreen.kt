package com.doar.app.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.doar.app.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.doar.app.components.AppFloatingButton
import com.doar.app.components.AppModalBottomSheet
import com.doar.app.components.BottomNav
import com.doar.app.components.CustomMessage
import com.doar.app.components.CustomText
import com.doar.app.components.DropdownField
import com.doar.app.components.Header
import com.doar.app.components.LoginAlertBanner
import com.doar.app.components.MessageType
import com.doar.app.components.OfferCard
import com.doar.app.components.SearchTextField
import com.doar.app.components.SelectFieldWithLabel
import com.doar.app.components.Subtitle
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.util.AppMessageManager
import com.doar.app.viewmodel.FindNearbyOffersEvent
import com.doar.app.viewmodel.FindNearbyOffersScreenState
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.flow.distinctUntilChanged
import com.doar.app.components.LocationPicker
import com.doar.app.model.OfferCategory
import com.doar.app.navigator.AppNavigator
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.viewmodel.LocationViewModel
import com.doar.app.components.ProfileMenu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindNearbyOfferScreen(
    state: FindNearbyOffersScreenState,
    onEvent: (FindNearbyOffersEvent) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToOfferRegistration: () -> Unit,
    locationViewModel: LocationViewModel,

    navigator: AppNavigator,
    navController: NavHostController,
    isInitialLocationLoading: Boolean,
) {
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val locationState by locationViewModel.uiState.collectAsState()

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

    var showBottomSheet by remember { mutableStateOf(false) }
    var setShowBottomSheet = { showBottomSheet = !showBottomSheet }
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = state.isRefreshing)

    var tempSelectedCategoryApiKey by remember { mutableStateOf(state.categoryApiKey) }

    val loginAlertMessage = stringResource(id = R.string.LOGIN_ALERT)

    LaunchedEffect(listState, state.findNearbyOffers.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { index ->
                val totalItems = state.findNearbyOffers.size
                if (
                    index != null &&
                    index >= totalItems - 2 &&
                    !state.isLoading &&
                    totalItems > 0 &&
                    state.page < state.totalPages - 1
                ) {
                    onEvent(FindNearbyOffersEvent.LoadNextPage)
                }
            }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        topBar = {
            Header(
                title = stringResource(id = R.string.MAIN_TITLE),
                startIcon = {
                    Icon(
                        imageVector = Icons.Outlined.FilterAlt,
                        contentDescription = stringResource(id = R.string.FILTERS),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = { showBottomSheet = true },
                endIcon = {
                    ProfileMenu(
                        isUserLoggedIn = state.isUserLoggedIn,
                        onLoginClick = onNavigateToLogin,
                        onProfileClick = {
                            onNavigateToProfile()
                        },
                        onLogoutClick = {
                            onEvent(FindNearbyOffersEvent.Logout)
                        }
                    )
                },
                onEndIconClick = {},
                bottomContent = {
                    SearchTextField(
                        value = state.searchQuery,
                        onValueChange = { onEvent(FindNearbyOffersEvent.SearchQueryChanged(it)) },
                        onClear = { onEvent(FindNearbyOffersEvent.SearchQueryChanged("")) },
                        placeholderText = stringResource(id = R.string.SEARCH_PLACEHOLDER)
                    )
                }
            )
        },
        bottomBar = {
            Column {
                Divider(color = MaterialTheme.colorScheme.tertiary, thickness = 1.dp)

                if (!state.isUserLoggedIn) {
                    LoginAlertBanner(onLoginClick = onNavigateToLogin)
                } else {
                    BottomNav(
                        navigator = navigator,
                        navController = navController
                    )
                }

            }
        },
        floatingActionButton = {
            if (state.isUserLoggedIn) {
                AppFloatingButton(
                    onClick = onNavigateToOfferRegistration,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            contentDescription = null,
                        )
                    },
                    text = stringResource(R.string.CREATE_OFFER_BUTTON_LABEL)
                )
            }
        }
    ) { innerPadding ->
        SwipeRefresh(
            state = swipeRefreshState,
            onRefresh = { onEvent(FindNearbyOffersEvent.ManualRefresh) },

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(
                        RoundedCornerShape(
                            topStart = Dimens.CornerRadiusExtraLarge,
                            topEnd = Dimens.CornerRadiusExtraLarge
                        )
                    )
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if ((state.isLoading || isInitialLocationLoading) && state.findNearbyOffers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(
                            start = Dimens.PaddingMedium,
                            end = Dimens.PaddingMedium,
                            bottom = Dimens.PaddingMedium,
                            top = Dimens.PaddingMedium
                        )
                    ) {
                        item {
                            Subtitle("Encontre doações e serviços mais próximos de você")
                        }

                        if (state.findNearbyOffers.isEmpty() && !state.isLoading && !isInitialLocationLoading) {
                            item {
                                CustomText(
                                    "Nenhuma doação ou serviço encontrada.",
                                    MaterialTheme.colorScheme.secondary
                                )
                            }
                        } else {
                            items(state.findNearbyOffers) { offer ->
                                OfferCard(
                                    name = offer.name,
                                    category = offer.offerCategory,
                                    distance = offer.distanceKm,
                                    imageUrl = offer.images.firstOrNull()?.url,
                                    onClick = {
                                        if (state.isUserLoggedIn) {
                                            onEvent(FindNearbyOffersEvent.OfferClicked(offer.id))
                                        } else {
                                            AppMessageManager.showMessage(
                                                CustomMessage(
                                                    loginAlertMessage,
                                                    MessageType.INFO
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        if (state.isLoading && state.page > 0) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }

        AppModalBottomSheet(
            showBottomSheet = showBottomSheet,
            setShowBottomSheet = setShowBottomSheet,
            content = {
                Column(
                    modifier = Modifier.padding(Dimens.PaddingMedium),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium)
                ) {
                    Text(
                        text = stringResource(id = R.string.FILTERS),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = Dimens.PaddingSmall)
                    )

                    LocationPicker(
                        label = stringResource(id = R.string.LOCATION_LABEL),
                        onLocationSelected = { _, _, _ -> },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            state.userLat?.let { lat ->
                                state.userLon?.let { lon ->
                                    val route = "map_radius_screen?lat=$lat&lon=$lon&radius=${state.radiusKm}"
                                    navController.navigate(route)
                                }
                            }
                        },
                        viewModel = locationViewModel,
                        errorMessage = null,
                        radiusKm = state.radiusKm
                    )

                    DropdownField(
                        label = "Categoria",
                        options = OfferCategory.entries,
                        selectedValue = OfferCategory.entries.find { it.apiKey == tempSelectedCategoryApiKey },
                        onValueSelected = { category ->
                            tempSelectedCategoryApiKey = category.apiKey
                        },
                        displayItem = { category -> stringResource(id = category.titleResId) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
                    ) {
                        OutlinedButton(
                            onClick = {
                                tempSelectedCategoryApiKey = null
                                onEvent(FindNearbyOffersEvent.CategoryChanged(null))
                                setShowBottomSheet()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(id = R.string.CLEAR))
                        }
                        Button(
                            onClick = {
                                onEvent(FindNearbyOffersEvent.CategoryChanged(tempSelectedCategoryApiKey))
                                setShowBottomSheet()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(id = R.string.APPLY))
                        }
                    }
                }
            }
        )
    }
}
