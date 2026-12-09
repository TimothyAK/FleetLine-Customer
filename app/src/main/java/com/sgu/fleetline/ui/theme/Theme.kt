package com.sgu.fleetline.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FleetlineLightColors = lightColorScheme(
    primary = ActionPrimary,
    onPrimary = TextOnPrimary,
    primaryContainer = SurfaceSelected,
    onPrimaryContainer = ActionPrimary,
    secondary = TextSecondary,
    onSecondary = TextOnPrimary,
    background = SurfaceCanvas,
    onBackground = TextPrimary,
    surface = SurfaceDefault,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceNotice,
    onSurfaceVariant = TextSecondary,
    outline = BorderSecondary,
    error = TextErrorTitle,
    onError = TextOnPrimary,
    errorContainer = SurfaceError,
    onErrorContainer = TextErrorBody,
)

private val FleetlineDarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkOnSurface,
    secondary = DarkOnSurfaceVariant,
    onSecondary = DarkSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnPrimary,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

@Composable
fun FleetlineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) FleetlineDarkColors else FleetlineLightColors,
        typography = FleetlineTypography,
        content = content,
    )
}
