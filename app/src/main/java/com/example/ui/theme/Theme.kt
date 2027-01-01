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
    primary = DuoBlueTextDark,
    onPrimary = Color(0xFF0A2230),
    primaryContainer = DuoBlueSoftDark,
    onPrimaryContainer = Color(0xFFD8F3FF),
    secondary = DuoGreenTextDark,
    onSecondary = Color(0xFF0C2600),
    secondaryContainer = DuoGreenSoftDark,
    onSecondaryContainer = Color(0xFFD7FFB8),
    tertiary = DuoGoldTextDark,
    onTertiary = Color(0xFF332200),
    tertiaryContainer = Color(0xFF4A3600),
    onTertiaryContainer = Color(0xFFFFECB3),
    error = DuoRedTextDark,
    onError = Color(0xFF3B0909),
    errorContainer = DuoRedSoftDark,
    onErrorContainer = Color(0xFFFFDFE0),
    background = DuoDarkBg,
    surface = DuoDarkSurface,
    surfaceVariant = DuoDarkSurfaceVariant,
    onBackground = DuoDarkText,
    onSurface = DuoDarkText,
    onSurfaceVariant = DuoDarkMutedText,
    outline = DuoDarkBorder,
    outlineVariant = DuoDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = DuoBlueTextLight,
    onPrimary = Color.White,
    primaryContainer = DuoBlueSoftLight,
    onPrimaryContainer = Color(0xFF0A4D7C),
    secondary = DuoGreenTextLight,
    onSecondary = Color.White,
    secondaryContainer = DuoGreenSoftLight,
    onSecondaryContainer = Color(0xFF215200),
    tertiary = DuoOrangeTextLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0D4),
    onTertiaryContainer = Color(0xFF6B3700),
    error = DuoRedTextLight,
    onError = Color.White,
    errorContainer = DuoRedSoftLight,
    onErrorContainer = Color(0xFF8C1414),
    background = DuoLightBg,
    surface = DuoLightSurface,
    surfaceVariant = DuoLightSurfaceVariant,
    onBackground = DuoLightText,
    onSurface = DuoLightText,
    onSurfaceVariant = DuoLightMutedText,
    outline = DuoLightBorder,
    outlineVariant = DuoLightBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
