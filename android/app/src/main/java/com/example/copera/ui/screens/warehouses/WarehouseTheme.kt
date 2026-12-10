
package com.example.copera.ui.screens.warehouses

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.MaterialTheme

@Composable
internal fun isGalaxyDark(): Boolean =
    MaterialTheme.colorScheme.background.luminance() < 0.5f

val GalaxySurface: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF25212D) else Color.White
val GalaxyPink: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFB99BE8) else Color(0xFFD69AAF)
val GalaxyPinkSoft: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF40344D) else Color(0xFFF5DDE8)
val GalaxyPinkPale: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF382D43) else Color(0xFFFBEEF3)
val GalaxyRoseDark: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFD0B7F1) else Color(0xFF986078)
val GalaxyPeach: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF493B3A) else Color(0xFFF8DDCB)
val GalaxyPeachDark: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFE3B99F) else Color(0xFFB98265)
val GalaxyCream: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF302A35) else Color(0xFFFFF9F4)
val GalaxyText: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFF0E8F5) else Color(0xFF51434A)
val GalaxyMuted: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFB7A9C0) else Color(0xFF9A8990)
val GalaxyBorder: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF494052) else Color(0xFFF0E5E9)
val GalaxyGreen: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF91C9AA) else Color(0xFF668F7B)
val GalaxyGreenSoft: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF293D35) else Color(0xFFEAF2EC)
val GalaxyBlue: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF9DB9E0) else Color(0xFF829BB8)
val GalaxyBlueSoft: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF303849) else Color(0xFFEDF1F8)
val GalaxyWarning: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFE0AD8B) else Color(0xFFB98265)
val GalaxyWarningSoft: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFF49372E) else Color(0xFFFAF0E8)
val GalaxyRed: Color
    @Composable get() = if (isGalaxyDark()) Color(0xFFE99AA5) else Color(0xFFC46F78)

val GalaxyGradient: Brush
    @Composable get() = Brush.linearGradient(
        if (isGalaxyDark()) listOf(
            Color(0xFF191620), Color(0xFF211B2A),
            Color(0xFF251D2B), Color(0xFF1C1A29)
        ) else listOf(
            Color(0xFFFFF9F7), Color(0xFFF7EFF7),
            Color(0xFFFFF4EF), Color(0xFFF3EDF8)
        )
    )

val GalaxyHeaderGradient: Brush
    @Composable get() = Brush.linearGradient(
        if (isGalaxyDark()) listOf(
            Color(0xFF382B46), Color(0xFF403044),
            Color(0xFF45333D), Color(0xFF302B43)
        ) else listOf(
            Color(0xFFF3DCE8), Color(0xFFF9E5E9),
            Color(0xFFFFEBDD), Color(0xFFF1E7F6)
        )
    )

@Composable
internal fun GalaxyBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = isGalaxyDark()

    Box(
        modifier.fillMaxSize().background(GalaxyGradient)
    ) {
        Canvas(Modifier.matchParentSize()) {
            val glows = listOf(
                Triple(Offset(size.width * 0.02f, size.height * 0.12f),
                    if (dark) Color(0xFF73558E) else Color(0xFFE9D4EA), 0.48f),
                Triple(Offset(size.width * 0.98f, size.height * 0.42f),
                    if (dark) Color(0xFF79505E) else Color(0xFFF2D5D9), 0.42f),
                Triple(Offset(size.width * 0.12f, size.height * 0.92f),
                    if (dark) Color(0xFF514B80) else Color(0xFFE4D9F0), 0.48f),
                Triple(Offset(size.width * 0.95f, size.height * 0.96f),
                    if (dark) Color(0xFF805B4D) else Color(0xFFFFE7D8), 0.35f)
            )

            glows.forEachIndexed { index, glow ->
                drawCircle(
                    glow.second.copy(
                        alpha = if (dark) listOf(0.17f, 0.15f, 0.17f, 0.12f)[index]
                        else listOf(0.34f, 0.30f, 0.28f, 0.22f)[index]
                    ),
                    size.width * glow.third,
                    glow.first
                )
            }

            val stars = listOf(
                Offset(0.08f, 0.08f), Offset(0.82f, 0.09f),
                Offset(0.94f, 0.22f), Offset(0.17f, 0.32f),
                Offset(0.89f, 0.53f), Offset(0.06f, 0.66f),
                Offset(0.76f, 0.76f), Offset(0.25f, 0.88f),
                Offset(0.94f, 0.91f), Offset(0.52f, 0.18f),
                Offset(0.42f, 0.72f)
            )

            stars.forEachIndexed { index, point ->
                val x = size.width * point.x
                val y = size.height * point.y
                val radius = if (index % 3 == 0) 2.5f else 1.5f

                drawCircle(
                    Color.White.copy(alpha = if (dark) 0.35f else 0.85f),
                    radius * 2.8f,
                    Offset(x, y)
                )
                drawCircle(
                    Color(0xFFD9A9C2).copy(alpha = 0.65f),
                    radius,
                    Offset(x, y)
                )
            }

            listOf(
                Offset(0.91f, 0.13f),
                Offset(0.13f, 0.48f),
                Offset(0.83f, 0.86f)
            ).forEach { point ->
                val x = size.width * point.x
                val y = size.height * point.y
                val color = Color.White.copy(alpha = if (dark) 0.45f else 0.9f)

                drawLine(color, Offset(x - 5f, y), Offset(x + 5f, y), 1.5f)
                drawLine(color, Offset(x, y - 5f), Offset(x, y + 5f), 1.5f)
            }
        }

        content()
    }
}

@Composable
internal fun Warehouse3DIllustration(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height

        drawOval(
            Color(0xFFB58BA0).copy(alpha = 0.16f),
            Offset(w * 0.10f, h * 0.78f),
            Size(w * 0.80f, h * 0.13f)
        )

        val side = Path().apply {
            moveTo(w * 0.70f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.40f)
            lineTo(w * 0.88f, h * 0.77f)
            lineTo(w * 0.70f, h * 0.69f)
            close()
        }

        drawPath(side, Brush.linearGradient(
            listOf(Color(0xFFD69AAF), Color(0xFFB97F9A))
        ))

        drawRoundRect(
            Brush.linearGradient(listOf(
                Color(0xFFFFF0E8), Color(0xFFF6DDE5), Color(0xFFECCBD9)
            )),
            Offset(w * 0.14f, h * 0.36f),
            Size(w * 0.57f, h * 0.42f),
            androidx.compose.ui.geometry.CornerRadius(w * 0.035f)
        )

        val roof = Path().apply {
            moveTo(w * 0.10f, h * 0.37f)
            lineTo(w * 0.41f, h * 0.16f)
            lineTo(w * 0.91f, h * 0.39f)
            lineTo(w * 0.70f, h * 0.49f)
            close()
        }

        drawPath(roof, Brush.linearGradient(listOf(
            Color(0xFFEBC1D2), Color(0xFFD79DB6), Color(0xFFC58BA6)
        )))

        drawLine(Color.White.copy(alpha = 0.8f),
            Offset(w * 0.15f, h * 0.36f), Offset(w * 0.41f, h * 0.19f),
            w * 0.018f)

        drawRoundRect(Color(0xFFB987A1), Offset(w * 0.32f, h * 0.48f),
            Size(w * 0.25f, h * 0.30f),
            androidx.compose.ui.geometry.CornerRadius(w * 0.025f))

        drawRoundRect(Color(0xFFF7E7ED), Offset(w * 0.35f, h * 0.51f),
            Size(w * 0.19f, h * 0.27f),
            androidx.compose.ui.geometry.CornerRadius(w * 0.018f))

        drawLine(Color(0xFFD7AFC0), Offset(w * 0.445f, h * 0.52f),
            Offset(w * 0.445f, h * 0.77f), w * 0.009f)

        listOf(0.59f, 0.67f).forEach {
            drawLine(Color(0xFFD7AFC0), Offset(w * 0.36f, h * it),
                Offset(w * 0.53f, h * it), w * 0.007f)
        }

        drawRoundRect(Color(0xFFE9C4D5), Offset(w * 0.73f, h * 0.48f),
            Size(w * 0.10f, h * 0.12f),
            androidx.compose.ui.geometry.CornerRadius(w * 0.012f))

        drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.78f, h * 0.49f),
            Offset(w * 0.78f, h * 0.59f), w * 0.008f)

        drawRoundRect(Brush.linearGradient(listOf(
            Color(0xFFFFE7D0), Color(0xFFEBC5A8)
        )), Offset(w * 0.12f, h * 0.64f), Size(w * 0.13f, h * 0.13f),
            androidx.compose.ui.geometry.CornerRadius(w * 0.02f))

        drawLine(Color(0xFFC99C83), Offset(w * 0.185f, h * 0.65f),
            Offset(w * 0.185f, h * 0.77f), w * 0.008f)

        drawRoundRect(Brush.linearGradient(listOf(
            Color(0xFFE6DDF4), Color(0xFFC9B9DF)
        )), Offset(w * 0.75f, h * 0.66f), Size(w * 0.13f, h * 0.11f),
            androidx.compose.ui.geometry.CornerRadius(w * 0.02f))

        val starX = w * 0.87f
        val starY = h * 0.17f

        drawCircle(Color.White.copy(alpha = 0.85f), w * 0.045f,
            Offset(starX, starY))
        drawLine(Color(0xFFD5A3BC), Offset(starX - w * 0.055f, starY),
            Offset(starX + w * 0.055f, starY), w * 0.012f)
        drawLine(Color(0xFFD5A3BC), Offset(starX, starY - w * 0.055f),
            Offset(starX, starY + w * 0.055f), w * 0.012f)

        if (!compact) {
            drawCircle(Color(0xFFE5B9CC).copy(alpha = 0.75f),
                w * 0.025f, Offset(w * 0.12f, h * 0.23f))
        }
    }
}
