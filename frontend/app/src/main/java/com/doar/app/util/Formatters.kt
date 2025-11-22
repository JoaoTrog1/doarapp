package com.doar.app.util

import java.util.Locale
import kotlin.math.roundToInt

fun formatDistance(kilometers: Double): String {
    if (kilometers < 1.0) {
        val meters = (kilometers * 1000).roundToInt()
        if (meters > 0) {
            return "$meters m"
        }
    }

    val roundedToOneDecimal = (kilometers * 10).roundToInt() / 10.0

    return when {
        roundedToOneDecimal % 1 == 0.0 -> {
            val kmInt = roundedToOneDecimal.toInt()
            "$kmInt km"
        }

        else -> {
            String.format(Locale.US, "%.1f km", roundedToOneDecimal)
        }
    }
}