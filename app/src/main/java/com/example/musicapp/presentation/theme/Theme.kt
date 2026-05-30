package com.example.musicapp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = MusicPrimary,
    onPrimary = MusicOnPrimary,
    primaryContainer = MusicPrimaryContainer,
    onPrimaryContainer = MusicOnPrimaryContainer,
    secondary = MusicSecondary,
    onSecondary = MusicOnPrimary,
    secondaryContainer = MusicSecondaryContainer,
    onSecondaryContainer = MusicOnSecondaryContainer,
    tertiary = MusicTertiary,
    background = MusicBackground,
    surface = MusicSurface,
    surfaceVariant = MusicSurfaceVariant,
    onBackground = MusicOnBackground,
    onSurface = MusicOnSurface,
    onSurfaceVariant = MusicOnSurfaceVariant,
    error = MusicError
)

private val LightColorScheme = lightColorScheme(
    primary = MusicPrimaryDark,
    onPrimary = MusicOnPrimary,
    primaryContainer = MusicLightPrimaryContainer,
    onPrimaryContainer = MusicLightOnPrimaryContainer,
    secondary = MusicPrimaryDark,
    onSecondary = MusicOnPrimary,
    secondaryContainer = MusicLightSecondaryContainer,
    onSecondaryContainer = MusicLightOnSecondaryContainer,
    tertiary = MusicPrimaryDark,
    background = MusicLightBackground,
    surface = MusicLightSurface,
    surfaceVariant = MusicLightSurfaceVariant,
    onBackground = MusicLightOnBackground,
    onSurface = MusicLightOnSurface,
    onSurfaceVariant = MusicLightOnSurfaceVariant,
    error = MusicError
)

@Composable
fun MusicAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
