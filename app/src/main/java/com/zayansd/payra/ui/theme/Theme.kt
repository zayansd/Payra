package com.zayansd.payra.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = PayraNavy,
    onPrimary = PayraSurface,
    primaryContainer = PayraIconBg,
    onPrimaryContainer = PayraNavy,
    secondary = PayraTeal,
    onSecondary = PayraSurface,
    secondaryContainer = PayraGreenLight,
    onSecondaryContainer = PayraTealDark,
    tertiary = PayraGreen,
    onTertiary = PayraSurface,
    background = PayraBackground,
    onBackground = PayraTextPrimary,
    surface = PayraSurface,
    onSurface = PayraTextPrimary,
    surfaceVariant = PayraCardBg,
    onSurfaceVariant = PayraTextSecondary,
    error = PayraError,
    onError = PayraSurface,
    outline = PayraDivider,
    outlineVariant = PayraDivider
)

private val DarkColorScheme = darkColorScheme(
    primary = PayraTeal,
    onPrimary = PayraBackgroundDark,
    primaryContainer = PayraDarkNavy,
    onPrimaryContainer = PayraTeal,
    secondary = PayraTeal,
    onSecondary = PayraBackgroundDark,
    secondaryContainer = PayraDarkNavy,
    onSecondaryContainer = PayraTeal,
    tertiary = PayraGreen,
    onTertiary = PayraBackgroundDark,
    background = PayraBackgroundDark,
    onBackground = PayraSurface,
    surface = PayraSurfaceDark,
    onSurface = PayraSurface,
    surfaceVariant = PayraCardBgDark,
    onSurfaceVariant = PayraTextHint,
    error = PayraError,
    onError = PayraSurface,
    outline = Color(0xFF374151),
    outlineVariant = Color(0xFF1F2937)
)

private fun Color(value: Long) = androidx.compose.ui.graphics.Color(value)

@Composable
fun PayraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PayraTypography,
        content = content
    )
}
