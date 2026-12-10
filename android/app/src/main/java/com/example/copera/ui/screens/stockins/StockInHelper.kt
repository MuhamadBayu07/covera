package com.example.copera.ui.screens.stockins

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =====================================================
// STOCK IN - THEME AWARE PASTEL GALAXY COLORS
// =====================================================

internal val InBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background

internal val InSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

internal val InPink: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

internal val InPinkSoft: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

internal val InPinkPale: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)

internal val InRoseDark: Color
    @Composable get() = MaterialTheme.colorScheme.primary

internal val InPeach: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

internal val InPeachDark: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

internal val InLavender: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

internal val InLavenderDark: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

internal val InCream: Color
    @Composable get() = MaterialTheme.colorScheme.surface

internal val InText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

internal val InMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

internal val InBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outline

internal val InRed: Color
    @Composable get() = MaterialTheme.colorScheme.error

// =====================================================
// THEME AWARE GRADIENTS
// =====================================================

internal val InButtonBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            colors = listOf(
                colors.secondary,
                colors.primary,
                colors.tertiary
            )
        )
    }

internal val InCardBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            colors = listOf(
                colors.surfaceVariant,
                colors.surface,
                colors.tertiary.copy(alpha = 0.16f)
            )
        )
    }

internal val InSoftBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            colors = listOf(
                colors.surfaceVariant.copy(alpha = 0.85f),
                colors.surface,
                colors.tertiary.copy(alpha = 0.12f)
            )
        )
    }