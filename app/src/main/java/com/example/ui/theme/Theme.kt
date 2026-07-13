package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PremiumDarkPrimary,
    secondary = PremiumDarkSecondary,
    tertiary = PremiumDarkTertiary,
    background = PremiumDarkBackground,
    surface = PremiumDarkSurface,
    surfaceVariant = PremiumDarkSurfaceVariant,
    onBackground = PremiumDarkOnBackground,
    onSurface = PremiumDarkOnSurface,
    onPrimary = PremiumDarkBackground,
    onSecondary = PremiumDarkBackground,
    onTertiary = PremiumDarkBackground
)

private val LightColorScheme = lightColorScheme(
    primary = PremiumLightPrimary,
    secondary = PremiumLightSecondary,
    tertiary = PremiumLightTertiary,
    background = PremiumLightBackground,
    surface = PremiumLightSurface,
    surfaceVariant = PremiumLightSurfaceVariant,
    onBackground = PremiumLightOnBackground,
    onSurface = PremiumLightOnSurface,
    onPrimary = PremiumLightSurface,
    onSecondary = PremiumLightSurface,
    onTertiary = PremiumLightSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set default dynamicColor to false to preserve our premium custom theme colors
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
