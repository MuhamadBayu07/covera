
package com.example.copera.ui.screens.stockadjustments

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

internal val AdjIsDark: Boolean
    @Composable get() = MaterialTheme.colorScheme.background.luminance() < 0.5f

internal val AdjSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

internal val AdjPink: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

internal val AdjPinkSoft: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

internal val AdjPinkPale: Color
    @Composable get() = if (AdjIsDark) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    } else Color(0xFFFBF0F5)

internal val AdjRoseDark: Color
    @Composable get() = MaterialTheme.colorScheme.primary

internal val AdjCream: Color
    @Composable get() = MaterialTheme.colorScheme.surface

internal val AdjText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

internal val AdjMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

internal val AdjBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outline

internal val AdjGreen: Color
    @Composable get() = if (AdjIsDark) Color(0xFF9BCFAE) else Color(0xFF548C70)

internal val AdjRed: Color
    @Composable get() = if (AdjIsDark) Color(0xFFE5A0A8) else Color(0xFFC46F78)

internal val AdjBackgroundBrush: Brush
    @Composable get() = if (AdjIsDark) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.background,
                Color(0xFF29212F),
                Color(0xFF302633),
                MaterialTheme.colorScheme.background
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFFFF9F7),
                Color(0xFFFBF2F7),
                Color(0xFFF4EFF9),
                Color(0xFFFFF8F4)
            )
        )
    }

internal val AdjHeroBrush: Brush
    @Composable get() = if (AdjIsDark) {
        Brush.linearGradient(
            listOf(Color(0xFF493441), Color(0xFF3D334B), Color(0xFF44343D))
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFF8E8F0), Color(0xFFEDE5F6), Color(0xFFFFF0E8))
        )
    }

internal val AdjButtonBrush: Brush
    @Composable get() = if (AdjIsDark) {
        Brush.horizontalGradient(
            listOf(Color(0xFFB77D9D), Color(0xFFA77A9C), Color(0xFF927FAE))
        )
    } else {
        Brush.horizontalGradient(
            listOf(Color(0xFFDDA9C1), Color(0xFFC994B4), Color(0xFFB99ACF))
        )
    }

internal val AdjCardBrush: Brush
    @Composable get() = if (AdjIsDark) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.surface,
                Color(0xFF352A38),
                Color(0xFF302633)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFFFFEFF), Color(0xFFFFF9FC), Color(0xFFF9F5FC))
        )
    }

internal val AdjSoftBrush: Brush
    @Composable get() = if (AdjIsDark) {
        Brush.linearGradient(
            listOf(Color(0xFF493441), Color(0xFF40354D), Color(0xFF44343D))
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFF9EAF1), Color(0xFFF0EAF8), Color(0xFFFFF2EB))
        )
    }

@Composable
internal fun AdjustmentGalaxyBackground(
    modifier: Modifier = Modifier
) {
    val isDark = AdjIsDark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AdjBackgroundBrush)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val glowOne = if (isDark) Color(0xFF8C648D) else Color(0xFFE9D7EE)
            val glowTwo = if (isDark) Color(0xFF875D75) else Color(0xFFF4D8E5)

            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        glowOne.copy(alpha = if (isDark) 0.18f else 0.40f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                    radius = size.width * 0.48f
                ),
                radius = size.width * 0.48f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        glowTwo.copy(alpha = if (isDark) 0.16f else 0.36f),
                        Color.Transparent
                    ),
                    radius = size.width * 0.43f,
                    center = Offset(size.width * 0.04f, size.height * 0.58f)
                ),
                radius = size.width * 0.43f,
                center = Offset(size.width * 0.04f, size.height * 0.58f)
            )
        }

        AdjustmentSparkles(Modifier.fillMaxSize())
    }
}

@Composable
private fun AdjustmentSparkles(modifier: Modifier = Modifier) {
    val sparkleColor = if (AdjIsDark) Color(0xFFDCC6E4) else Color.White

    Canvas(modifier) {
        val stars = listOf(
            Offset(size.width * 0.10f, size.height * 0.10f),
            Offset(size.width * 0.84f, size.height * 0.08f),
            Offset(size.width * 0.92f, size.height * 0.31f),
            Offset(size.width * 0.07f, size.height * 0.43f),
            Offset(size.width * 0.78f, size.height * 0.57f),
            Offset(size.width * 0.16f, size.height * 0.78f),
            Offset(size.width * 0.89f, size.height * 0.86f)
        )

        stars.forEachIndexed { index, point ->
            val radius = if (index % 2 == 0) 2.4f else 1.6f

            drawCircle(
                color = sparkleColor.copy(alpha = 0.78f),
                radius = radius,
                center = point
            )
            drawLine(
                sparkleColor.copy(alpha = 0.58f),
                Offset(point.x - 5f, point.y),
                Offset(point.x + 5f, point.y),
                strokeWidth = 1.2f
            )
            drawLine(
                sparkleColor.copy(alpha = 0.58f),
                Offset(point.x, point.y - 5f),
                Offset(point.x, point.y + 5f),
                strokeWidth = 1.2f
            )
        }
    }
}

@Composable
internal fun AdjustmentGalaxyIllustration(modifier: Modifier = Modifier) {
    val dark = AdjIsDark

    val glowCenter = if (dark) Color(0xFF9B789F).copy(alpha = 0.30f)
    else Color.White.copy(alpha = 0.82f)

    val glowMiddle = if (dark) Color(0xFF745779).copy(alpha = 0.16f)
    else Color(0xFFEAD9F0).copy(alpha = 0.18f)

    val platformColor = if (dark) Color(0xFFB99BC2).copy(alpha = 0.38f)
    else Color(0xFFBDA5D0).copy(alpha = 0.50f)

    val platformFill = if (dark) Color(0xFF8B6C91).copy(alpha = 0.22f)
    else Color(0xFFBFA7C5).copy(alpha = 0.22f)

    val leftFront = if (dark) Color(0xFF9C6E88) else Color(0xFFE9BFD0)
    val leftFrontEnd = if (dark) Color(0xFF704D69) else Color(0xFFD49AB5)
    val leftSideColor = if (dark) Color(0xFF76536F) else Color(0xFFBD829F)
    val leftTopStart = if (dark) Color(0xFFC99BB6) else Color(0xFFFFE5ED)
    val leftTopEnd = if (dark) Color(0xFF9D7799) else Color(0xFFEBC9D9)

    val rightFront = if (dark) Color(0xFF81749F) else Color(0xFFDCCFEF)
    val rightFrontEnd = if (dark) Color(0xFF625779) else Color(0xFFBCA9D6)
    val rightSideColor = if (dark) Color(0xFF625579) else Color(0xFF9D89BD)
    val rightTopStart = if (dark) Color(0xFFC0B0D5) else Color(0xFFF5EEFF)
    val rightTopEnd = if (dark) Color(0xFF8D7C9F) else Color(0xFFDCD0EE)

    val highlight = if (dark) Color(0xFFE7D6E9).copy(alpha = 0.65f)
    else Color(0xFFFFF2F5).copy(alpha = 0.8f)

    val orbOuter = if (dark) Color(0xFFB69BC5) else Color(0xFFBCA3D4)
    val orbInnerStart = if (dark) Color(0xFFD8C3E2) else Color(0xFFFFFEFF)
    val orbInnerEnd = if (dark) Color(0xFF6F5B7D) else Color(0xFFF2E5F4)
    val orbBorder = if (dark) Color(0xFFD0B4D5) else Color(0xFFD6B7CE)
    val symbolColor = if (dark) Color(0xFF74516F) else Color(0xFF95627F)
    val starColor = if (dark) Color(0xFFE3D1EA) else Color.White

    Canvas(modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                listOf(glowCenter, glowMiddle, Color.Transparent),
                center = Offset(w * 0.52f, h * 0.48f),
                radius = w * 0.47f
            ),
            radius = w * 0.47f,
            center = Offset(w * 0.52f, h * 0.48f)
        )

        drawOval(
            color = platformColor,
            topLeft = Offset(w * 0.12f, h * 0.68f),
            size = Size(w * 0.78f, h * 0.18f),
            style = Stroke(width = 2.2f)
        )
        drawOval(
            color = platformFill,
            topLeft = Offset(w * 0.22f, h * 0.77f),
            size = Size(w * 0.58f, h * 0.10f)
        )

        drawRoundRect(
            brush = Brush.linearGradient(listOf(leftFront, leftFrontEnd)),
            topLeft = Offset(w * 0.17f, h * 0.43f),
            size = Size(w * 0.27f, h * 0.29f),
            cornerRadius = CornerRadius(9f, 9f)
        )

        val leftSide = Path().apply {
            moveTo(w * 0.44f, h * 0.43f)
            lineTo(w * 0.54f, h * 0.35f)
            lineTo(w * 0.54f, h * 0.65f)
            lineTo(w * 0.44f, h * 0.72f)
            close()
        }
        drawPath(leftSide, color = leftSideColor)

        val leftTop = Path().apply {
            moveTo(w * 0.17f, h * 0.43f)
            lineTo(w * 0.27f, h * 0.35f)
            lineTo(w * 0.54f, h * 0.35f)
            lineTo(w * 0.44f, h * 0.43f)
            close()
        }
        drawPath(leftTop, brush = Brush.linearGradient(listOf(leftTopStart, leftTopEnd)))

        drawLine(
            highlight,
            Offset(w * 0.30f, h * 0.40f),
            Offset(w * 0.30f, h * 0.71f),
            strokeWidth = 5f
        )

        drawRoundRect(
            brush = Brush.linearGradient(listOf(rightFront, rightFrontEnd)),
            topLeft = Offset(w * 0.56f, h * 0.49f),
            size = Size(w * 0.25f, h * 0.25f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        val rightSide = Path().apply {
            moveTo(w * 0.81f, h * 0.49f)
            lineTo(w * 0.89f, h * 0.42f)
            lineTo(w * 0.89f, h * 0.67f)
            lineTo(w * 0.81f, h * 0.74f)
            close()
        }
        drawPath(rightSide, color = rightSideColor)

        val rightTop = Path().apply {
            moveTo(w * 0.56f, h * 0.49f)
            lineTo(w * 0.64f, h * 0.42f)
            lineTo(w * 0.89f, h * 0.42f)
            lineTo(w * 0.81f, h * 0.49f)
            close()
        }
        drawPath(rightTop, brush = Brush.linearGradient(listOf(rightTopStart, rightTopEnd)))

        drawLine(
            highlight,
            Offset(w * 0.68f, h * 0.46f),
            Offset(w * 0.68f, h * 0.72f),
            strokeWidth = 4f
        )

        drawCircle(
            color = orbOuter.copy(alpha = if (dark) 0.30f else 0.20f),
            radius = w * 0.15f,
            center = Offset(w * 0.52f, h * 0.25f)
        )
        drawCircle(
            brush = Brush.linearGradient(listOf(orbInnerStart, orbInnerEnd)),
            radius = w * 0.12f,
            center = Offset(w * 0.52f, h * 0.25f)
        )
        drawCircle(
            color = orbBorder,
            radius = w * 0.12f,
            center = Offset(w * 0.52f, h * 0.25f),
            style = Stroke(width = 2f)
        )

        drawLine(
            symbolColor,
            Offset(w * 0.46f, h * 0.25f),
            Offset(w * 0.58f, h * 0.25f),
            strokeWidth = 4.5f
        )
        drawLine(
            symbolColor,
            Offset(w * 0.52f, h * 0.19f),
            Offset(w * 0.52f, h * 0.31f),
            strokeWidth = 4.5f
        )

        listOf(
            Offset(w * 0.17f, h * 0.24f),
            Offset(w * 0.83f, h * 0.20f),
            Offset(w * 0.92f, h * 0.35f),
            Offset(w * 0.10f, h * 0.60f)
        ).forEach { point ->
            drawCircle(starColor, radius = 3.5f, center = point)
            drawLine(
                starColor.copy(alpha = 0.75f),
                Offset(point.x - 6f, point.y),
                Offset(point.x + 6f, point.y),
                strokeWidth = 1.5f
            )
            drawLine(
                starColor.copy(alpha = 0.75f),
                Offset(point.x, point.y - 6f),
                Offset(point.x, point.y + 6f),
                strokeWidth = 1.5f
            )
        }
    }
}
