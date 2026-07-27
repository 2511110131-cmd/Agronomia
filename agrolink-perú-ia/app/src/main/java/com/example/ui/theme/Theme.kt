package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF00390A),
    primaryContainer = AgroGreenDark,
    onPrimaryContainer = Color(0xFFA5D6A7),
    secondary = HarvestYellow,
    onSecondary = Color(0xFF332B00),
    background = Color(0xFF121411),
    surface = Color(0xFF1B1D19),
    onBackground = Color(0xFFE2E3DD),
    onSurface = Color(0xFFE2E3DD),
)

private val LightColorScheme = lightColorScheme(
    primary = AgroGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = AgroGreenLight,
    onPrimaryContainer = AgroGreenDark,
    secondary = HarvestYellow,
    onSecondary = Color(0xFF1E1B4B),
    tertiary = EarthBrown,
    background = AgroBackground,
    surface = AgroSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    outline = SleekBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use rich custom Agro colors by default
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
