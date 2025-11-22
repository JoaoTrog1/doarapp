package com.doar.app.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.Header
import com.doar.app.components.SearchTextField
import com.doar.app.ui.theme.Dimens
import com.doar.app.viewmodel.LocationEvent
import com.doar.app.viewmodel.LocationViewModel
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@SuppressLint("LocalContextResourcesRead")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapPickerScreen(
    initialCenter: GeoPoint?,
    currentUserLocation: GeoPoint?,
    locationViewModel: LocationViewModel,
    onLocationSelected: (GeoPoint) -> Unit,
    onNavigateBack: () -> Unit
) {
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }
    val locationState by locationViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val locationOverlay = remember(context) {
        val myLocationDot = ContextCompat.getDrawable(context, R.drawable.ic_my_location_dot)
        val myLocationBitmap = myLocationDot?.toBitmap(
            width = myLocationDot.intrinsicWidth,
            height = myLocationDot.intrinsicHeight
        )
        val overlay = MyLocationNewOverlay(GpsMyLocationProvider(context), MapView(context))
        myLocationBitmap?.let {
            overlay.setPersonIcon(it)
            overlay.setDirectionArrow(it, it)
        }
        overlay
    }

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.SELECT_LOCATION_TITLE),
                startIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.BACK),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = onNavigateBack,
                bottomContent = {
                    SearchTextField(
                        value = locationState.searchQuery,
                        onValueChange = { locationViewModel.onEvent(LocationEvent.SearchQueryChanged(it)) },
                        onClear = { locationViewModel.onEvent(LocationEvent.ClearSearch) },
                        placeholderText = stringResource(id = R.string.SEARCH_PLACEHOLDER),
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = Dimens.CornerRadiusExtraLarge, topEnd = Dimens.CornerRadiusExtraLarge)),
                factory = { factoryContext ->
                    MapView(factoryContext).apply {
                        mapViewRef.value = this
                        setMultiTouchControls(true)
                        setBuiltInZoomControls(false)

                        val centerPoint = initialCenter ?: currentUserLocation ?: GeoPoint(0.0, 0.0)
                        controller.setCenter(centerPoint)
                        controller.setZoom(16.0)

                        locationOverlay.enableMyLocation()
                        locationOverlay.disableFollowLocation()
                        overlays.add(locationOverlay)
                    }
                },
                update = { mapView ->
                    mapView.invalidate()
                }
            )

            Icon(
                painter = painterResource(id = R.drawable.ic_location_pin),
                contentDescription = stringResource(id = R.string.LOCATION_LABEL),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(55.dp)
                    .padding(bottom = 24.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            IconButton(
                onClick = {
                    val locationToCenter = locationOverlay.myLocation ?: currentUserLocation
                    locationToCenter?.let {
                        mapViewRef.value?.controller?.animateTo(it, 18.0, 1000L)
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Dimens.PaddingMedium)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = stringResource(id = R.string.CENTER_ON_MY_LOCATION_BUTTON),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "© OpenStreetMap contributors",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(Dimens.PaddingSmall)
                        .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                        .padding(horizontal = Dimens.PaddingSmall, vertical = 2.dp)
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    AppButton(
                        text = stringResource(id = R.string.SELECT_LOCATION_BUTTON_LABEL),
                        onClick = {
                            mapViewRef.value?.mapCenter?.let { onLocationSelected(it as GeoPoint) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.PaddingLarge)
                    )
                }
            }

            if (locationState.searchResults.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                ) {
                    items(locationState.searchResults, key = { it.placeId }) { location ->
                        ListItem(
                            headlineContent = { Text(location.name, fontWeight = FontWeight.SemiBold) },
                            supportingContent = {
                                val subtitle = location.displayName.removePrefix(location.name).trimStart(',', ' ')
                                Text(
                                    text = subtitle,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            modifier = Modifier.clickable {
                                val geoPoint = GeoPoint(location.lat.toDouble(), location.lon.toDouble())
                                mapViewRef.value?.controller?.animateTo(geoPoint)
                                locationViewModel.onEvent(LocationEvent.ClearSearch)
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Dimens.PaddingMedium),
                            thickness = DividerDefaults.Thickness,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}