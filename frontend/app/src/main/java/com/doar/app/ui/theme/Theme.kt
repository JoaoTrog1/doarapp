package com.doar.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BlueDark,
    onPrimary = White,
    secondary = White,
    background = AppBackgroundDark,
    onBackground = White,
    surfaceVariant = BlueDarker,
    outline = NeutralGray,

    surface = AppBackgroundDark,
    onSurface = NeutralGray,
    surfaceContainer = AppBackgroundDark,

    tertiary = AppContainerBackgroundDark,
    tertiaryContainer = AppContainerBackgroundDark,
    onTertiaryContainer = White
)

private val LightColorScheme = lightColorScheme(
    primary = BlueDark,
    onPrimary = White,
    secondary = DarkGray,
    background = AppBackgroundLight,
    onBackground = Black,
    surfaceVariant = BlueLight,
    outline = NeutralGray,

    surface = AppBackgroundLight,
    onSurface = Black,
    surfaceContainer = AppBackgroundLight,

    tertiary = AppContainerBackgroundLight,
    tertiaryContainer = AppContainerBackgroundLight,
    onTertiaryContainer = Black

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

object CustomTheme {
    val colors: CustomColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCustomColors.current
}


@Composable
fun DoaappTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    CompositionLocalProvider(LocalCustomColors provides if (darkTheme) DarkCustomColors else LightCustomColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

