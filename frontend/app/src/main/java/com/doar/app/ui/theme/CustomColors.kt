package com.doar.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class CustomColors(
    val successContainer: Color,
    val onSuccessContainer: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val notificationContainer: Color,
    val onNotificationContainer: Color
)

val LightCustomColors = CustomColors(
    successContainer = LightSuccessContainer,
    onSuccessContainer = LightOnSuccessContainer,
    infoContainer = LightInfoContainer,
    onInfoContainer = LightOnInfoContainer,
    notificationContainer = LightNotificationContainer,
    onNotificationContainer = LightOnNotificationContainer
)

val DarkCustomColors = CustomColors(
    successContainer = DarkSuccessContainer,
    onSuccessContainer = DarkOnSuccessContainer,
    infoContainer = DarkInfoContainer,
    onInfoContainer = DarkOnInfoContainer,
    notificationContainer = DarkNotificationContainer,
    onNotificationContainer = DarkOnNotificationContainer
)

val LocalCustomColors = staticCompositionLocalOf { LightCustomColors }
