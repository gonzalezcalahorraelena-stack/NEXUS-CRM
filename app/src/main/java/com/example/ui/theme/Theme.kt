package com.example.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = VividInversePrimary,
    onPrimary = VividOnPrimaryFixed,
    primaryContainer = VividPrimary,
    onPrimaryContainer = VividOnPrimaryContainer,
    inversePrimary = VividPrimary,
    secondary = VividSecondaryFixedDim,
    onSecondary = VividOnSecondaryFixed,
    secondaryContainer = VividSecondary,
    onSecondaryContainer = VividOnSecondaryContainer,
    tertiary = VividTertiaryFixedDim,
    onTertiary = VividOnTertiaryFixed,
    tertiaryContainer = VividTertiary,
    onTertiaryContainer = VividOnTertiaryContainer,
    error = VividError,
    onError = VividOnError,
    errorContainer = VividErrorContainer,
    onErrorContainer = VividOnErrorContainer,
    background = BrandBackgroundDark,
    onBackground = VividInverseOnSurface,
    surface = BrandSurfaceDark,
    onSurface = VividInverseOnSurface,
    surfaceVariant = BrandSurfaceDarkVariant,
    onSurfaceVariant = VividOutlineVariant,
    outline = BrandBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = VividPrimary,
    onPrimary = VividOnPrimary,
    primaryContainer = VividPrimaryContainer,
    onPrimaryContainer = VividOnPrimaryContainer,
    inversePrimary = VividInversePrimary,
    secondary = VividSecondary,
    onSecondary = VividOnSecondary,
    secondaryContainer = VividSecondaryContainer,
    onSecondaryContainer = VividOnSecondaryContainer,
    tertiary = VividTertiary,
    onTertiary = VividOnTertiary,
    tertiaryContainer = VividTertiaryContainer,
    onTertiaryContainer = VividOnTertiaryContainer,
    error = VividError,
    onError = VividOnError,
    errorContainer = VividErrorContainer,
    onErrorContainer = VividOnErrorContainer,
    background = VividBackground,
    onBackground = VividOnBackground,
    surface = VividSurface,
    onSurface = VividOnSurface,
    surfaceVariant = VividSurfaceVariant,
    onSurfaceVariant = VividOnSurfaceVariant,
    outline = VividOutline,
    outlineVariant = VividOutlineVariant
)

@Composable
fun CrmNexusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MyApplicationTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

