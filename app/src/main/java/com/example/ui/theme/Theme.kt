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
    primary = PurpleAccent,
    onPrimary = PurpleDarkText,
    primaryContainer = PurplePrimary,
    onPrimaryContainer = PurpleLightContainer,
    secondary = PurpleLightContainer,
    onSecondary = PurpleDarkText,
    background = SlateDarkBackground,
    onBackground = Color.White,
    surface = SlateDarkSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2B1D45),
    onSurfaceVariant = PurpleAccent,
    outline = M3BorderColor
)

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = PurpleLightContainer,
    onPrimaryContainer = PurpleDarkText,
    secondary = PurplePrimary,
    onSecondary = Color.White,
    secondaryContainer = PurpleLightContainer,
    onSecondaryContainer = PurpleDarkText,
    tertiary = PurpleAccent,
    background = WarmBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = M3BorderColor
)

@Composable
fun KnowledgeAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve brand palette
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

