
package com.example.copera.ui.screens.products

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

internal val ProductNavy = Color(0xFF51465F)
internal val ProductTeal = Color(0xFFBD86A9)
internal val ProductMuted = Color(0xFF998D9D)
internal val ProductBorder = Color(0xFFF0E3EA)
internal val ProductPink = Color(0xFFE8B8CB)
internal val ProductLavender = Color(0xFFE7DDF1)
internal val ProductMint = Color(0xFFDCEFE6)
internal val ProductPurple = Color(0xFFB69ACD)
internal val ProductGreen = Color(0xFF79A98D)
internal val ProductDanger = Color(0xFFD58C9B)
internal val ProductSurface = Color(0xFFFFFBFC)

@Composable
private fun productIsDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

@Composable
internal fun ProductGalaxyGradient(): Brush {
    val colors = MaterialTheme.colorScheme
    val isDark = productIsDarkTheme()

    return if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                colors.background,
                colors.surface,
                colors.background
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF9F7),
                Color(0xFFF7EFF7),
                Color(0xFFFFF4EF),
                Color(0xFFF3EDF8)
            )
        )
    }
}

internal enum class GalaxyIconType {
    PRODUCT,
    CATEGORY,
    RAW_MATERIAL,
    FINISHED_PRODUCT,
    SEMI_FINISHED,
    ACTIVE,
    INACTIVE,
    ALL,
    TOTAL,
    SEARCH,
    ADD,
    IMAGE,
    EDIT,
    DELETE,
    BACK,
    CLOSE,
    SKU,
    UNIT,
    SYMBOL,
    DESCRIPTION,
    SAVE,
    CHECK,
    EMPTY,
    WAREHOUSE,
    SETTINGS
}

@Composable
internal fun GalaxyIcon(
    type: GalaxyIconType,
    modifier: Modifier = Modifier,
    accent: Color = ProductPink
) {
    val isDark = productIsDarkTheme()
    val colors = MaterialTheme.colorScheme

    val iconAccent = if (isDark) {
        accent.copy(alpha = 0.95f)
    } else {
        accent
    }

    Canvas(modifier = modifier) {
        val scaleX = size.width / 100f
        val scaleY = size.height / 100f

        scale(scaleX, scaleY, pivot = Offset.Zero) {
            drawIconShape(
                type = type,
                accent = iconAccent,
                isDark = isDark,
                surfaceColor = colors.surface,
                mutedColor = colors.onSurfaceVariant
            )
        }
    }
}

private fun DrawScope.drawIconShape(
    type: GalaxyIconType,
    accent: Color,
    isDark: Boolean,
    surfaceColor: Color,
    mutedColor: Color
) {
    val white = if (isDark) {
        Color(0xFFF7F0F7)
    } else {
        Color.White
    }

    val softBackground = if (isDark) {
        Color(0xFF493D50)
    } else {
        Color(0xFFF0EAF6)
    }

    val dark = accent.copy(
        red = (accent.red * 0.72f).coerceIn(0f, 1f),
        green = (accent.green * 0.72f).coerceIn(0f, 1f),
        blue = (accent.blue * 0.72f).coerceIn(0f, 1f)
    )

    when (type) {

        GalaxyIconType.SEARCH -> {
            drawCircle(
                color = accent.copy(alpha = 0.15f),
                radius = 37f,
                center = Offset(43f, 42f)
            )
            drawCircle(
                color = accent,
                radius = 24f,
                center = Offset(41f, 40f),
                style = Stroke(width = 7f)
            )
            drawLine(
                color = dark,
                start = Offset(59f, 59f),
                end = Offset(81f, 81f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )
            drawSparkle(Offset(75f, 20f), Color(0xFFE9BD9B), 5f)
        }

        GalaxyIconType.ACTIVE,
        GalaxyIconType.CHECK -> {
            drawCircle(
                color = if (isDark) Color(0xFF355344) else Color(0xFFDCEFE6),
                radius = 43f,
                center = Offset(50f, 50f)
            )
            drawCircle(
                color = Color(0xFF91C5A2),
                radius = 33f,
                center = Offset(50f, 50f)
            )
            drawLine(
                white,
                Offset(29f, 51f),
                Offset(44f, 65f),
                8f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(44f, 65f),
                Offset(72f, 35f),
                8f,
                cap = StrokeCap.Round
            )
            drawSparkle(Offset(82f, 20f), Color(0xFFE9BD9B), 4f)
        }

        GalaxyIconType.INACTIVE,
        GalaxyIconType.CLOSE -> {
            drawCircle(
                color = if (isDark) Color(0xFF573C49) else Color(0xFFF8E4E9),
                radius = 43f,
                center = Offset(50f, 50f)
            )
            drawCircle(
                color = Color(0xFFE6A7B5),
                radius = 33f,
                center = Offset(50f, 50f)
            )
            drawLine(
                white,
                Offset(36f, 36f),
                Offset(64f, 64f),
                8f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(64f, 36f),
                Offset(36f, 64f),
                8f,
                cap = StrokeCap.Round
            )
        }

        GalaxyIconType.ADD -> {
            drawCircle(
                color = if (isDark) Color(0xFF553D4D) else Color(0xFFF8E6EF),
                radius = 43f,
                center = Offset(50f, 50f)
            )
            drawCircle(
                color = Color(0xFFDDA8C2),
                radius = 34f,
                center = Offset(50f, 50f)
            )
            drawLine(
                white,
                Offset(50f, 29f),
                Offset(50f, 71f),
                8f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(29f, 50f),
                Offset(71f, 50f),
                8f,
                cap = StrokeCap.Round
            )
        }

        GalaxyIconType.BACK -> {
            drawCircle(
                color = if (isDark) Color(0xFF473C54) else Color(0xFFECE4F4),
                radius = 43f,
                center = Offset(50f, 50f)
            )
            drawCircle(
                color = Color(0xFFD5C5E4),
                radius = 34f,
                center = Offset(50f, 50f)
            )
            drawLine(
                white,
                Offset(70f, 50f),
                Offset(29f, 50f),
                8f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(29f, 50f),
                Offset(46f, 33f),
                8f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(29f, 50f),
                Offset(46f, 67f),
                8f,
                cap = StrokeCap.Round
            )
        }

        GalaxyIconType.DELETE -> {
            drawCircle(
                color = if (isDark) Color(0xFF573B48) else Color(0xFFFFEDF0),
                radius = 43f,
                center = Offset(50f, 50f)
            )
            drawRoundRect(
                color = Color(0xFFE5A0B2),
                topLeft = Offset(27f, 31f),
                size = Size(46f, 54f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            drawRoundRect(
                color = Color(0xFFF0C5D0),
                topLeft = Offset(21f, 22f),
                size = Size(58f, 9f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = Color(0xFFD58D9F),
                topLeft = Offset(39f, 14f),
                size = Size(22f, 6f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawLine(white, Offset(42f, 42f), Offset(42f, 72f), 3f)
            drawLine(white, Offset(58f, 42f), Offset(58f, 72f), 3f)
        }

        GalaxyIconType.EDIT -> {
            drawCircle(
                color = softBackground,
                radius = 43f,
                center = Offset(50f, 50f)
            )
            drawRoundRect(
                color = Color(0xFFC4B0D8),
                topLeft = Offset(20f, 20f),
                size = Size(52f, 62f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawLine(
                white,
                Offset(32f, 39f),
                Offset(59f, 39f),
                4f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(32f, 51f),
                Offset(55f, 51f),
                4f,
                cap = StrokeCap.Round
            )
            drawLine(
                Color(0xFFE4B779),
                Offset(57f, 72f),
                Offset(82f, 42f),
                10f,
                cap = StrokeCap.Round
            )
            drawSparkle(Offset(18f, 17f), Color(0xFFE9BD9B), 4f)
        }

        GalaxyIconType.IMAGE,
        GalaxyIconType.EMPTY -> {
            drawRoundRect(
                color = if (isDark) Color(0xFF554A60) else Color(0xFFECE4F4),
                topLeft = Offset(10f, 16f),
                size = Size(80f, 68f),
                cornerRadius = CornerRadius(13f, 13f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFD6C5E7),
                        Color(0xFFBDA9D2)
                    ),
                    start = Offset(15f, 15f),
                    end = Offset(85f, 85f)
                ),
                topLeft = Offset(14f, 20f),
                size = Size(72f, 60f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawCircle(
                color = Color(0xFFF2D3A5),
                radius = 9f,
                center = Offset(67f, 36f)
            )

            val mountain = Path().apply {
                moveTo(19f, 72f)
                lineTo(41f, 46f)
                lineTo(55f, 61f)
                lineTo(68f, 49f)
                lineTo(82f, 72f)
                close()
            }
            drawPath(mountain, Color(0xFF91BDA7))
            drawSparkle(Offset(20f, 10f), white, 3f)
        }

        GalaxyIconType.RAW_MATERIAL -> {
            drawCircle(
                color = if (isDark) Color(0xFF344C5E) else Color(0xFFE7F0F7),
                radius = 44f,
                center = Offset(50f, 52f)
            )

            drawRoundRect(
                color = Color(0xFF9DBFD9),
                topLeft = Offset(39f, 13f),
                size = Size(22f, 19f),
                cornerRadius = CornerRadius(5f, 5f)
            )

            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFB5D2E6),
                        Color(0xFF83AECF)
                    ),
                    start = Offset(30f, 30f),
                    end = Offset(70f, 85f)
                ),
                topLeft = Offset(29f, 27f),
                size = Size(42f, 59f),
                cornerRadius = CornerRadius(11f, 11f)
            )

            drawRoundRect(
                color = Color(0xFFE9BC91),
                topLeft = Offset(34f, 48f),
                size = Size(32f, 23f),
                cornerRadius = CornerRadius(5f, 5f)
            )

            drawLine(
                white,
                Offset(38f, 55f),
                Offset(62f, 55f),
                3f,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = white.copy(alpha = 0.55f),
                radius = 4f,
                center = Offset(39f, 38f)
            )
            drawSparkle(Offset(82f, 23f), Color(0xFFE9BD9B), 4f)
        }

        GalaxyIconType.FINISHED_PRODUCT -> {
            drawCircle(
                color = if (isDark) Color(0xFF344D40) else Color(0xFFE6F2EA),
                radius = 45f,
                center = Offset(48f, 50f)
            )

            drawPackage(Color(0xFF9BC9AA))

            drawCircle(
                color = Color(0xFF79A98D),
                radius = 18f,
                center = Offset(75f, 73f)
            )
            drawLine(
                white,
                Offset(66f, 73f),
                Offset(73f, 80f),
                4f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(73f, 80f),
                Offset(85f, 65f),
                4f,
                cap = StrokeCap.Round
            )
            drawSparkle(Offset(18f, 16f), Color(0xFFE9BD9B), 4f)
        }

        GalaxyIconType.SEMI_FINISHED -> {
            drawCircle(
                color = if (isDark) Color(0xFF574335) else Color(0xFFFFF0E7),
                radius = 45f,
                center = Offset(48f, 50f)
            )

            drawPackage(Color(0xFFE9BD9B))

            drawCircle(
                color = Color(0xFFD69B72),
                radius = 17f,
                center = Offset(75f, 74f)
            )
            drawLine(
                white,
                Offset(75f, 63f),
                Offset(75f, 75f),
                4f,
                cap = StrokeCap.Round
            )
            drawCircle(
                white,
                2.5f,
                Offset(75f, 84f)
            )
            drawSparkle(Offset(18f, 16f), Color(0xFFB69ACD), 4f)
        }

        GalaxyIconType.PRODUCT -> {
            drawCircle(
                color = softBackground,
                radius = 45f,
                center = Offset(50f, 50f)
            )
            drawPackage(Color(0xFFB69ACD))
            drawSparkle(Offset(17f, 17f), Color(0xFFE9BD9B), 4f)
            drawSparkle(Offset(83f, 80f), Color(0xFF91BDA7), 3f)
        }

        GalaxyIconType.CATEGORY -> {
            drawCircle(
                color = if (isDark) Color(0xFF563E4D) else Color(0xFFF8EAF1),
                radius = 45f,
                center = Offset(50f, 52f)
            )

            drawRoundRect(
                color = Color(0xFFD8B6CB),
                topLeft = Offset(15f, 22f),
                size = Size(37f, 17f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFF4DDE8),
                        Color(0xFFE9C6D7)
                    ),
                    start = Offset(15f, 30f),
                    end = Offset(85f, 85f)
                ),
                topLeft = Offset(12f, 32f),
                size = Size(76f, 52f),
                cornerRadius = CornerRadius(10f, 10f)
            )

            drawRoundRect(
                color = if (isDark) Color(0xFF594957) else Color(0xFFFFF7FA),
                topLeft = Offset(20f, 43f),
                size = Size(60f, 31f),
                cornerRadius = CornerRadius(7f, 7f)
            )

            val categoryColors = listOf(
                Color(0xFFB69ACD),
                Color(0xFF91BDA7),
                Color(0xFFE9BD9B)
            )

            val positions = listOf(
                Offset(35f, 56f),
                Offset(50f, 56f),
                Offset(65f, 56f)
            )

            positions.forEachIndexed { index, position ->
                drawCircle(
                    categoryColors[index],
                    5.5f,
                    position
                )
            }

            drawLine(
                Color(0xFFB69ACD),
                Offset(29f, 68f),
                Offset(41f, 68f),
                3f,
                cap = StrokeCap.Round
            )
            drawLine(
                Color(0xFF91BDA7),
                Offset(44f, 68f),
                Offset(56f, 68f),
                3f,
                cap = StrokeCap.Round
            )
            drawLine(
                Color(0xFFE9BD9B),
                Offset(59f, 68f),
                Offset(71f, 68f),
                3f,
                cap = StrokeCap.Round
            )
        }

        GalaxyIconType.TOTAL -> {
            drawCircle(
                color = softBackground,
                radius = 45f,
                center = Offset(50f, 50f)
            )

            drawMiniPackage(
                Offset(10f, 48f),
                Color(0xFFE9BD9B)
            )
            drawMiniPackage(
                Offset(58f, 48f),
                Color(0xFF9BC9AA)
            )
            drawPackage(Color(0xFFB69ACD))
            drawSparkle(Offset(18f, 18f), Color(0xFFE9BD9B), 4f)
        }

        GalaxyIconType.ALL -> {
            drawCircle(
                color = softBackground,
                radius = 45f,
                center = Offset(50f, 50f)
            )

            val tileColors = listOf(
                Color(0xFFB69ACD),
                Color(0xFF9BC9AA),
                Color(0xFFE9BD9B),
                Color(0xFFE8B8CB)
            )

            val positions = listOf(
                Offset(17f, 17f),
                Offset(55f, 17f),
                Offset(17f, 55f),
                Offset(55f, 55f)
            )

            positions.forEachIndexed { index, position ->
                drawRoundRect(
                    color = tileColors[index],
                    topLeft = position,
                    size = Size(29f, 29f),
                    cornerRadius = CornerRadius(8f, 8f)
                )

                drawCircle(
                    white.copy(alpha = 0.75f),
                    3f,
                    Offset(position.x + 9f, position.y + 9f)
                )
            }
        }

        GalaxyIconType.SKU -> {
            drawCircle(
                color = if (isDark) Color(0xFF36485D) else Color(0xFFE8EFF8),
                radius = 44f,
                center = Offset(50f, 50f)
            )

            drawRoundRect(
                color = Color(0xFF9DBBDB),
                topLeft = Offset(15f, 29f),
                size = Size(70f, 42f),
                cornerRadius = CornerRadius(9f, 9f)
            )

            drawCircle(
                white,
                5f,
                Offset(27f, 50f)
            )

            for (i in 0..5) {
                val x = 43f + i * 5f
                drawLine(
                    white,
                    Offset(x, 39f),
                    Offset(x, if (i % 2 == 0) 61f else 55f),
                    2.5f
                )
            }
        }

        GalaxyIconType.UNIT,
        GalaxyIconType.SYMBOL -> {
            drawCircle(
                color = if (isDark) Color(0xFF344D40) else Color(0xFFE6F2EA),
                radius = 44f,
                center = Offset(50f, 50f)
            )

            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFA9D5C2),
                        Color(0xFF80B99F)
                    )
                ),
                topLeft = Offset(17f, 22f),
                size = Size(66f, 56f),
                cornerRadius = CornerRadius(12f, 12f)
            )

            drawLine(
                white,
                Offset(32f, 40f),
                Offset(68f, 40f),
                5f,
                cap = StrokeCap.Round
            )
            drawLine(
                white,
                Offset(32f, 57f),
                Offset(60f, 57f),
                5f,
                cap = StrokeCap.Round
            )
        }

        GalaxyIconType.DESCRIPTION -> {
            drawCircle(
                color = if (isDark) Color(0xFF574236) else Color(0xFFFFEFE8),
                radius = 44f,
                center = Offset(50f, 50f)
            )

            drawRoundRect(
                color = Color(0xFFE6BBA8),
                topLeft = Offset(22f, 14f),
                size = Size(56f, 72f),
                cornerRadius = CornerRadius(9f, 9f)
            )

            drawRoundRect(
                color = Color(0xFFF5D8CB),
                topLeft = Offset(29f, 21f),
                size = Size(42f, 8f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            for (i in 0..3) {
                drawLine(
                    white,
                    Offset(33f, 39f + i * 11f),
                    Offset(if (i == 3) 55f else 68f, 39f + i * 11f),
                    4f,
                    cap = StrokeCap.Round
                )
            }
        }

        GalaxyIconType.SAVE -> {
            drawCircle(
                color = if (isDark) Color(0xFF344D40) else Color(0xFFE6F2EA),
                radius = 44f,
                center = Offset(50f, 50f)
            )

            drawRoundRect(
                color = Color(0xFF8FBEA0),
                topLeft = Offset(18f, 18f),
                size = Size(64f, 66f),
                cornerRadius = CornerRadius(9f, 9f)
            )

            drawRoundRect(
                color = Color(0xFFE3F1E8),
                topLeft = Offset(31f, 18f),
                size = Size(38f, 21f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            drawRoundRect(
                color = white,
                topLeft = Offset(31f, 54f),
                size = Size(38f, 22f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        GalaxyIconType.WAREHOUSE -> {
            drawCircle(
                color = softBackground,
                radius = 45f,
                center = Offset(50f, 50f)
            )

            val roof = Path().apply {
                moveTo(12f, 43f)
                lineTo(50f, 14f)
                lineTo(88f, 43f)
                close()
            }

            drawPath(
                roof,
                Color(0xFFB69ACD)
            )

            drawRoundRect(
                color = Color(0xFFD8C9E5),
                topLeft = Offset(21f, 42f),
                size = Size(58f, 43f),
                cornerRadius = CornerRadius(5f, 5f)
            )

            drawRoundRect(
                color = if (isDark) Color(0xFF51465F) else white,
                topLeft = Offset(37f, 57f),
                size = Size(26f, 28f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            drawRoundRect(
                color = Color(0xFFE9BD9B),
                topLeft = Offset(26f, 52f),
                size = Size(9f, 10f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }

        GalaxyIconType.SETTINGS -> {
            drawCircle(
                color = softBackground,
                radius = 44f,
                center = Offset(50f, 50f)
            )

            drawCircle(
                color = Color(0xFFB8A4D0),
                radius = 34f,
                center = Offset(50f, 50f)
            )

            for (angle in 0..7) {
                val radians = angle * (Math.PI / 4.0)
                val x = 50f + kotlin.math.cos(radians).toFloat() * 39f
                val y = 50f + kotlin.math.sin(radians).toFloat() * 39f

                drawCircle(
                    accent,
                    6f,
                    Offset(x, y)
                )
            }

            drawCircle(
                white,
                13f,
                Offset(50f, 50f)
            )

            drawCircle(
                Color(0xFFB8A4D0),
                6f,
                Offset(50f, 50f)
            )
        }
    }
}

private fun DrawScope.drawPackage(color: Color) {
    val dark = color.copy(
        red = (color.red * 0.78f).coerceIn(0f, 1f),
        green = (color.green * 0.78f).coerceIn(0f, 1f),
        blue = (color.blue * 0.78f).coerceIn(0f, 1f)
    )

    drawOval(
        color = dark.copy(alpha = 0.13f),
        topLeft = Offset(20f, 78f),
        size = Size(62f, 12f)
    )

    val left = Path().apply {
        moveTo(16f, 32f)
        lineTo(50f, 50f)
        lineTo(50f, 86f)
        lineTo(16f, 68f)
        close()
    }

    val right = Path().apply {
        moveTo(50f, 50f)
        lineTo(84f, 32f)
        lineTo(84f, 68f)
        lineTo(50f, 86f)
        close()
    }

    val top = Path().apply {
        moveTo(50f, 14f)
        lineTo(84f, 32f)
        lineTo(50f, 50f)
        lineTo(16f, 32f)
        close()
    }

    drawPath(left, dark)
    drawPath(
        right,
        Brush.linearGradient(
            listOf(color, dark),
            start = Offset(50f, 45f),
            end = Offset(84f, 85f)
        )
    )
    drawPath(
        top,
        Brush.linearGradient(
            listOf(
                color.copy(alpha = 0.75f),
                color
            ),
            start = Offset(20f, 15f),
            end = Offset(80f, 50f)
        )
    )

    drawLine(
        Color.White.copy(alpha = 0.88f),
        Offset(50f, 17f),
        Offset(50f, 48f),
        strokeWidth = 3f
    )

    drawLine(
        Color.White.copy(alpha = 0.55f),
        Offset(50f, 50f),
        Offset(50f, 82f),
        strokeWidth = 2f
    )
}

private fun DrawScope.drawMiniPackage(
    position: Offset,
    color: Color
) {
    val top = Path().apply {
        moveTo(position.x + 16f, position.y)
        lineTo(position.x + 31f, position.y + 8f)
        lineTo(position.x + 16f, position.y + 16f)
        lineTo(position.x + 1f, position.y + 8f)
        close()
    }

    val left = Path().apply {
        moveTo(position.x + 1f, position.y + 8f)
        lineTo(position.x + 16f, position.y + 16f)
        lineTo(position.x + 16f, position.y + 32f)
        lineTo(position.x + 1f, position.y + 24f)
        close()
    }

    val right = Path().apply {
        moveTo(position.x + 16f, position.y + 16f)
        lineTo(position.x + 31f, position.y + 8f)
        lineTo(position.x + 31f, position.y + 24f)
        lineTo(position.x + 16f, position.y + 32f)
        close()
    }

    drawPath(left, color.copy(alpha = 0.75f))
    drawPath(right, color)
    drawPath(top, color.copy(alpha = 0.9f))
}

private fun DrawScope.drawSparkle(
    center: Offset,
    color: Color,
    radius: Float
) {
    drawLine(
        color,
        Offset(center.x, center.y - radius),
        Offset(center.x, center.y + radius),
        2.5f,
        cap = StrokeCap.Round
    )

    drawLine(
        color,
        Offset(center.x - radius, center.y),
        Offset(center.x + radius, center.y),
        2.5f,
        cap = StrokeCap.Round
    )

    drawCircle(
        color,
        radius = 2f,
        center = center
    )
}

@Composable
internal fun ProductGalaxyBackdrop(
    modifier: Modifier = Modifier
) {
    val isDark = productIsDarkTheme()

    val colors = if (isDark) {
        listOf(
            Color(0xFF9B78A8).copy(alpha = 0.10f),
            Color(0xFFB77D91).copy(alpha = 0.09f),
            Color(0xFF7E75A8).copy(alpha = 0.10f)
        )
    } else {
        listOf(
            Color(0xFFE9D4EA).copy(alpha = 0.28f),
            Color(0xFFF2D5D9).copy(alpha = 0.28f),
            Color(0xFFE4D9F0).copy(alpha = 0.30f)
        )
    }

    val starColor = if (isDark) {
        Color(0xFFDCCCE8).copy(alpha = 0.35f)
    } else {
        Color.White.copy(alpha = 0.65f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawCircle(
            color = colors[0],
            radius = size.width * 0.32f,
            center = Offset(
                size.width * 0.92f,
                size.height * 0.10f
            )
        )

        drawCircle(
            color = colors[1],
            radius = size.width * 0.27f,
            center = Offset(
                size.width * 0.05f,
                size.height * 0.42f
            )
        )

        drawCircle(
            color = colors[2],
            radius = size.width * 0.35f,
            center = Offset(
                size.width * 0.92f,
                size.height * 0.78f
            )
        )

        val stars = listOf(
            Offset(size.width * 0.12f, size.height * 0.12f),
            Offset(size.width * 0.82f, size.height * 0.20f),
            Offset(size.width * 0.72f, size.height * 0.43f),
            Offset(size.width * 0.18f, size.height * 0.67f),
            Offset(size.width * 0.90f, size.height * 0.88f),
            Offset(size.width * 0.40f, size.height * 0.30f)
        )

        stars.forEachIndexed { index, point ->
            drawCircle(
                color = starColor,
                radius = if (index % 2 == 0) {
                    2.5.dp.toPx()
                } else {
                    1.5.dp.toPx()
                },
                center = point
            )
        }
    }
}
