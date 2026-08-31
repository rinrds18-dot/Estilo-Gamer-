package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import androidx.compose.material3.lightColorScheme

private val BentoColorScheme = lightColorScheme(
    primary = CyberPrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = GameSurfaceElevated,
    onPrimaryContainer = CyberPrimary,
    secondary = NeonCyan,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = BentoBlueBg,
    onSecondaryContainer = BentoBlueText,
    tertiary = NeonGold,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = GameBackground,
    onBackground = TextPrimary,
    surface = GameSurface,
    onSurface = TextPrimary,
    surfaceVariant = GameSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GameSurfaceBorder,
    error = NeonRose,
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun GameVerseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = GameBackground.toArgb()
                window.navigationBarColor = GameBackground.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = BentoColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    GameVerseTheme(darkTheme = darkTheme, content = content)
}
