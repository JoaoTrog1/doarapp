package com.doar.app.screen

import android.graphics.Color
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

@Composable
fun MapScreen() {
    var selectedLocation by remember { mutableStateOf<GeoPoint?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = selectedLocation?.let {
                "Coordenadas: Lat: ${it.latitude}, Lon: ${it.longitude}"
            } ?: "Clique longo no mapa para selecionar um local",
            modifier = Modifier.padding(16.dp)
        )

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                MapView(context).apply {

                    setMultiTouchControls(true)

                    controller.setCenter(GeoPoint(-25.4788, -50.6541))
                    controller.setZoom(15.0)

                    val circleCenter = GeoPoint(-25.475, -50.650)
                    val radiusInMeters = 500.0
                    val circle = Polygon().apply {
                        points = Polygon.pointsAsCircle(circleCenter, radiusInMeters)
                        fillColor = 0x440000FF
                        strokeColor = Color.BLUE
                        strokeWidth = 2f
                    }
                    overlays.add(circle)

                    val eventsReceiver = object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?) = false
                        override fun longPressHelper(p: GeoPoint?): Boolean {
                            p?.let {
                                selectedLocation = it
                            }
                            return true
                        }
                    }
                    val eventsOverlay = MapEventsOverlay(eventsReceiver)
                    overlays.add(0, eventsOverlay)
                }
            },
            update = { mapView ->

                mapView.overlays.removeAll { it is Marker }

                selectedLocation?.let {
                    val marker = Marker(mapView)
                    marker.position = it
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    mapView.overlays.add(marker)
                }

                mapView.invalidate()
            }
        )
    }
}