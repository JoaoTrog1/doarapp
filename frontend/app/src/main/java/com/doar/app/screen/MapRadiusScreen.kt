package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

private fun calculateZoomForRadius(radiusKm: Float): Double {
    val maxZoom = 16.0
    val scaleFactor = 1.0
    val effectiveRadius = if (radiusKm <= 0) 0.1f else radiusKm
    return maxZoom - scaleFactor * log2(effectiveRadius)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapRadiusScreen(
    initialCenter: GeoPoint,
    initialRadiusKm: Int,
    currentUserLocation: GeoPoint?,
    locationViewModel: LocationViewModel,
    onFilterApplied: (GeoPoint, Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }
    var selectedDistanceKm by remember { mutableStateOf(initialRadiusKm.toFloat()) }
    var centerGeoPoint by remember { mutableStateOf(initialCenter) }
    val locationState by locationViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val coroutineScope = rememberCoroutineScope()
    var isAnimating by remember { mutableStateOf(false) }

    val distances = listOf(5, 10, 20, 30)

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

    val primaryColor = MaterialTheme.colorScheme.primary
    val mapCircle = remember {
        Polygon().apply {
            fillColor = primaryColor.copy(alpha = 0.2f).toArgb()
            strokeColor = primaryColor.toArgb()
            strokeWidth = 2.0f
        }
    }

    fun updateGeographicCircle(mapView: MapView, center: GeoPoint, radiusKm: Float) {
        val radiusMeters = radiusKm * 1000.0
        val circlePoints = Polygon.pointsAsCircle(center, radiusMeters)
        mapCircle.points = circlePoints
        mapView.invalidate()
    }


    val mapListener = remember {
        object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                event?.source?.let { mapView ->
                    if (!isAnimating) {
                        centerGeoPoint = mapView.mapCenter as GeoPoint
                    }
                    updateGeographicCircle(mapView, mapView.mapCenter as GeoPoint, selectedDistanceKm)
                }
                return true
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                event?.source?.let { mapView ->
                    updateGeographicCircle(mapView, mapView.mapCenter as GeoPoint, selectedDistanceKm)
                }
                return true
            }
        }
    }

    Scaffold(
        topBar = {
            Header(
                title = stringResource(id = R.string.SELECT_LOCATION_TITLE),
                startIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.BACK), tint = MaterialTheme.colorScheme.onPrimary) },
                onStartIconClick = onNavigateBack,
                bottomContent = {
                    SearchTextField(
                        value = locationState.searchQuery,
                        onValueChange = { locationViewModel.onEvent(LocationEvent.SearchQueryChanged(it)) },
                        onClear = { locationViewModel.onEvent(LocationEvent.ClearSearch) },
                        placeholderText = stringResource(id = R.string.SEARCH_PLACEHOLDER)
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(
                                RoundedCornerShape(
                                    topStart = Dimens.CornerRadiusExtraLarge,
                                    topEnd = Dimens.CornerRadiusExtraLarge
                                )
                            ),
                        factory = { factoryContext ->
                            MapView(factoryContext).apply {
                                mapViewRef.value = this
                                setMultiTouchControls(true)
                                setBuiltInZoomControls(false)
                                addMapListener(mapListener)
                                controller.setCenter(centerGeoPoint)
                                controller.setZoom(calculateZoomForRadius(selectedDistanceKm))
                                post { updateGeographicCircle(this, centerGeoPoint, selectedDistanceKm) }
                                locationOverlay.enableMyLocation()
                                locationOverlay.disableFollowLocation()
                                overlays.add(mapCircle)
                                overlays.add(locationOverlay)
                            }
                        }
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_my_location_dot),
                        contentDescription = "Bolinha",
                        modifier = Modifier.align(Alignment.Center),
                        tint = Color.Unspecified
                    )

                    IconButton(
                        onClick = {
                            val locationToCenter = locationOverlay.myLocation ?: currentUserLocation
                            val mapView = mapViewRef.value
                            if (locationToCenter != null && mapView != null) {
                                centerGeoPoint = locationToCenter as GeoPoint
                                mapView.controller.animateTo(centerGeoPoint)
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

                    Text(
                        text = "© OpenStreetMap contributors",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(Dimens.PaddingSmall)
                            .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                            .padding(horizontal = Dimens.PaddingSmall, vertical = 2.dp)
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(Dimens.PaddingSmall),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
                    ) {
                        distances.forEach { distance ->
                            FilterChip(
                                selected = selectedDistanceKm.roundToInt() == distance,
                                onClick = {
                                    selectedDistanceKm = distance.toFloat()
                                    mapViewRef.value?.let { mapView ->
                                        val lockedCenter = centerGeoPoint
                                        val newZoom = calculateZoomForRadius(selectedDistanceKm)
                                        coroutineScope.launch {
                                            isAnimating = true
                                            mapView.controller.animateTo(lockedCenter, newZoom, 500L)
                                            delay(550L)
                                            isAnimating = false
                                        }
                                    }
                                },
                                label = { Text("$distance km") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.padding(horizontal = Dimens.PaddingLarge, vertical = Dimens.PaddingSmall),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${selectedDistanceKm.roundToInt()} km",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = selectedDistanceKm,
                            onValueChange = {
                                selectedDistanceKm = it
                                mapViewRef.value?.let { mapView ->
                                    updateGeographicCircle(mapView, centerGeoPoint, selectedDistanceKm)
                                }
                            },
                            valueRange = 1f..400f,
                            steps = 398,
                            onValueChangeFinished = {
                                mapViewRef.value?.let { mapView ->
                                    val lockedCenter = centerGeoPoint
                                    val newZoom = calculateZoomForRadius(selectedDistanceKm)
                                    coroutineScope.launch {
                                        isAnimating = true
                                        mapView.controller.animateTo(lockedCenter, newZoom, 500L)
                                        delay(550L)
                                        isAnimating = false
                                    }
                                }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                activeTickColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                                inactiveTickColor = Color.Transparent
                            )
                        )
                    }
                    AppButton(
                        text = stringResource(id = R.string.SELECT_LOCATION_BUTTON_LABEL),
                        onClick = {
                            onFilterApplied(centerGeoPoint, selectedDistanceKm.roundToInt())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Dimens.PaddingLarge, end = Dimens.PaddingLarge, bottom = Dimens.PaddingLarge)
                    )
                }
            }

            if (locationState.searchResults.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                ) {
                    items(locationState.searchResults, key = { it.placeId.toString() }) { location ->
                        ListItem(
                            headlineContent = { Text(location.name, fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text(location.displayName.removePrefix(location.name).trimStart(',', ' '), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.clickable {
                                val geoPoint = GeoPoint(location.lat.toDouble(), location.lon.toDouble())
                                centerGeoPoint = geoPoint
                                mapViewRef.value?.controller?.animateTo(geoPoint)
                                locationViewModel.onEvent(LocationEvent.ClearSearch)
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = Dimens.PaddingMedium), thickness = DividerDefaults.Thickness, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}