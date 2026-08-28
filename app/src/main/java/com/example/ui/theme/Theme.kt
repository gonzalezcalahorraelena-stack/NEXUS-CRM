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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BentoPrimary,
    onPrimary = Color.White,
    primaryContainer = BentoHeroOnContainer,
    onPrimaryContainer = BentoHeroContainer,
    secondary = BentoBadgeSkyText,
    onSecondary = Color.White,
    secondaryContainer = BrandSurfaceDarkVariant,
    onSecondaryContainer = Color(0xFFEADDFF),
    tertiary = BentoBadgeMintText,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2B2930),
    onTertiaryContainer = BentoBadgeMint,
    background = BrandBackgroundDark,
    onBackground = Color(0xFFE6E0E9),
    surface = BrandSurfaceDark,
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = BrandSurfaceDarkVariant,
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = BrandBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimary,
    onPrimary = Color.White,
    primaryContainer = BentoHeroContainer,
    onPrimaryContainer = BentoHeroOnContainer,
    secondary = BentoTextPrimary,
    onSecondary = Color.White,
    secondaryContainer = BentoSurfaceVariant,
    onSecondaryContainer = BentoTextPrimary,
    tertiary = StatusWon,
    onTertiary = Color.White,
    tertiaryContainer = BentoBadgeMint,
    onTertiaryContainer = BentoBadgeMintText,
    background = BentoBackground,
    onBackground = BentoTextPrimary,
    surface = BentoSurface,
    onSurface = BentoTextPrimary,
    surfaceVariant = BentoSurfaceVariant,
    onSurfaceVariant = BentoTextSecondary,
    outline = BentoBorder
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
