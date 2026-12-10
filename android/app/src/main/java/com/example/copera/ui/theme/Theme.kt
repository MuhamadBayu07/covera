
package com.example.copera.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CoperaLightScheme = lightColorScheme(
    primary = CoperaRoseDark,
    onPrimary = CoperaSurface,
    secondary = CoperaPink,
    onSecondary = CoperaText,
    tertiary = CoperaLavenderDark,
    background = CoperaBackground,
    onBackground = CoperaText,
    surface = CoperaSurface,
    onSurface = CoperaText,
    surfaceVariant = CoperaPinkPale,
    onSurfaceVariant = CoperaMuted,
    outline = CoperaBorder,
    error = CoperaRed
)

private val CoperaDarkScheme = darkColorScheme(
    primary = CoperaDarkPink,
    onPrimary = CoperaDarkBackground,
    secondary = CoperaDarkLavender,
    onSecondary = CoperaDarkBackground,
    tertiary = CoperaPeach,
    background = CoperaDarkBackground,
    onBackground = CoperaDarkText,
    surface = CoperaDarkSurface,
    onSurface = CoperaDarkText,
    surfaceVariant = CoperaDarkPinkSoft,
    onSurfaceVariant = CoperaDarkMuted,
    outline = CoperaDarkBorder,
    error = CoperaRed
)

@Composable
fun COPERATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            CoperaDarkScheme
        } else {
            CoperaLightScheme
        },
        content = content
    )
}