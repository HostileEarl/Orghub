package com.example.organizationhub.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Map your custom colors to the light theme
private val LightColorScheme = lightColorScheme(
    primary = OrgGreenPrimary,
    primaryContainer = OrgGreenLight,
    secondary = OrgGreenPrimary,
    background = OrgBackground,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = OrgTextDark,
    onSurface = OrgTextDark
)

// Map your custom colors to the dark theme (optional, using similar colors for now)
private val DarkColorScheme = darkColorScheme(
    primary = OrgGreenPrimary,
    primaryContainer = OrgGreenLight,
    secondary = OrgGreenPrimary,
    background = OrgTextDark,
    surface = OrgTextDark,
    onPrimary = Color.White,
    onBackground = OrgBackground,
    onSurface = OrgBackground
)

@Composable
fun OrganizationHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor to false so it forces your green theme instead of the user's wallpaper colors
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
            // This changes the top status bar of the phone to match your green primary color!
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Ensure you have a Typography.kt file, Android Studio generates this by default
        content = content
    )
}