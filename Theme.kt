package com.pristineproperties.quotecalculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary          = Teal600,
    onPrimary        = White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal900,
    secondary        = Teal500,
    onSecondary      = White,
    background       = Slate100,
    onBackground     = Slate900,
    surface          = White,
    onSurface        = Slate700,
    surfaceVariant   = Slate50,
    onSurfaceVariant = Slate600,
    error            = ErrorRed,
    onError          = White,
    outline          = Slate300
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography  = AppTypography,
        content     = content
    )
}
