package com.epayco.countries.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    primaryContainer = BluePrimaryContainer,
    secondary = BlueSecondary,
    background = androidx.compose.ui.graphics.Color(0xFFF6F8FC),
    surface = androidx.compose.ui.graphics.Color(0xFFF6F8FC)
)

private val DarkColorScheme = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF8CC2FF),
    secondary = androidx.compose.ui.graphics.Color(0xFF9AB8FF),
    background = androidx.compose.ui.graphics.Color(0xFF0F1724),
    surface = androidx.compose.ui.graphics.Color(0xFF0F1724),
    surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF1A2433),
    onSurface = androidx.compose.ui.graphics.Color(0xFFE3EAF6),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFB8C4D9)
)

@Composable
fun CountriesAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
