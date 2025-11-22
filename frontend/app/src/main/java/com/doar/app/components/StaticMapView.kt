package com.doar.app.components

import android.content.Context
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon

private class NonInteractiveFrameLayout(context: Context) : FrameLayout(context) {
    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return true
    }
}

@Composable
fun StaticMapView(
    modifier: Modifier = Modifier,
    center: GeoPoint,
    circleRadiusInMeters: Double = 500.0
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    AndroidView(
        modifier = modifier,
        factory = { context ->
            NonInteractiveFrameLayout(context).apply {
                val mapView = MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(false)
                    setBuiltInZoomControls(false)
                }
                addView(mapView)
            }
        },
        update = { frameLayout ->
            val mapView = frameLayout.getChildAt(0) as MapView

            mapView.overlays.clear()

            val circle = Polygon().apply {
                points = Polygon.pointsAsCircle(center, circleRadiusInMeters)
                fillColor = primaryColor.copy(alpha = 0.2f).toArgb()
                strokeColor = primaryColor.toArgb()
                strokeWidth = 2.0f
            }
            mapView.overlays.add(circle)

            mapView.controller.setCenter(center)

            mapView.controller.setZoom(16.0)

            mapView.invalidate()
        }
    )
}