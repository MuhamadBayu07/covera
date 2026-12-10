package com.example.copera.ui.screens.stockouts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

// =====================================================
// DARK MODE HELPERS
// =====================================================

@Composable
private fun stockOutIconBrush(): Brush {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    return if (isDark) {
        Brush.linearGradient(
            listOf(
                colors.surfaceVariant,
                colors.surface
            )
        )
    } else {
        OutIconBrush
    }
}

@Composable
private fun stockOutProductIconBrush(index: Int): Brush {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    return if (isDark) {
        if (index % 2 == 0) {
            Brush.linearGradient(
                listOf(
                    colors.surfaceVariant,
                    colors.surface
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    colors.surface,
                    colors.surfaceVariant.copy(alpha = 0.75f)
                )
            )
        }
    } else {
        if (index % 2 == 0) {
            Brush.linearGradient(
                listOf(
                    colors.secondary.copy(alpha = 0.24f),
                    colors.tertiary.copy(alpha = 0.20f)
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    colors.tertiary.copy(alpha = 0.22f),
                    colors.secondary.copy(alpha = 0.16f)
                )
            )
        }
    }
}

// =====================================================
// BACKGROUND
// =====================================================

@Composable
internal fun GalaxyBackground(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    Canvas(modifier) {
        val backgroundColors = if (isDark) {
            listOf(
                colors.background,
                colors.surface,
                colors.background
            )
        } else {
            listOf(
                Color(0xFFFFF9F7),
                Color(0xFFF7EFF7),
                Color(0xFFFFF4EF),
                Color(0xFFF3EDF8)
            )
        }

        drawRect(
            brush = Brush.linearGradient(
                colors = backgroundColors,
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )

        val glowColors = if (isDark) {
            listOf(
                colors.primary.copy(alpha = 0.12f),
                colors.secondary.copy(alpha = 0.10f),
                colors.tertiary.copy(alpha = 0.08f)
            )
        } else {
            listOf(
                Color(0xFFE9D4EA),
                Color(0xFFF2D5D9),
                Color(0xFFE4D9F0)
            )
        }

        val glows = listOf(
            Triple(
                Offset(size.width * 0.08f, size.height * 0.16f),
                size.width * 0.72f,
                glowColors[0]
            ),
            Triple(
                Offset(size.width * 0.95f, size.height * 0.52f),
                size.width * 0.68f,
                glowColors[1]
            ),
            Triple(
                Offset(size.width * 0.3f, size.height * 0.95f),
                size.width * 0.65f,
                glowColors[2]
            )
        )

        glows.forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(color, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
    }
}

@Composable
internal fun GalaxySparkles(
    modifier: Modifier = Modifier
) {
    val sparkleColor = MaterialTheme.colorScheme.onBackground

    Canvas(modifier) {
        val stars = listOf(
            Offset(0.10f, 0.20f),
            Offset(0.24f, 0.75f),
            Offset(0.43f, 0.16f),
            Offset(0.63f, 0.82f),
            Offset(0.79f, 0.24f),
            Offset(0.91f, 0.62f),
            Offset(0.55f, 0.47f),
            Offset(0.16f, 0.49f)
        )

        stars.forEachIndexed { index, point ->
            val center = Offset(
                point.x * size.width,
                point.y * size.height
            )

            val radius = if (index % 3 == 0) 2.4f else 1.5f

            drawCircle(
                sparkleColor.copy(alpha = 0.35f),
                radius,
                center
            )

            if (index % 3 == 0) {
                drawLine(
                    sparkleColor.copy(alpha = 0.3f),
                    Offset(center.x - 4f, center.y),
                    Offset(center.x + 4f, center.y),
                    1f
                )

                drawLine(
                    sparkleColor.copy(alpha = 0.3f),
                    Offset(center.x, center.y - 4f),
                    Offset(center.x, center.y + 4f),
                    1f
                )
            }
        }
    }
}

// =====================================================
// ACTION GLYPHS
// =====================================================

@Composable
internal fun AddTransactionIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.105f
        val center = Offset(
            size.width / 2f,
            size.height / 2f
        )

        drawCircle(
            Color.White.copy(alpha = 0.2f),
            size.minDimension * 0.47f,
            center
        )

        drawLine(
            Color.White,
            Offset(center.x - size.width * 0.22f, center.y),
            Offset(center.x + size.width * 0.22f, center.y),
            stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        drawLine(
            Color.White,
            Offset(center.x, center.y - size.height * 0.22f),
            Offset(center.x, center.y + size.height * 0.22f),
            stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
internal fun RefreshGlyph(
    modifier: Modifier = Modifier
) {
    val iconColor = OutRoseDark

    Canvas(modifier) {
        val stroke = size.minDimension * 0.12f

        drawArc(
            color = iconColor,
            startAngle = 40f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(
                size.width * 0.16f,
                size.height * 0.16f
            ),
            size = Size(
                size.width * 0.68f,
                size.height * 0.68f
            ),
            style = Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        val arrow = Path().apply {
            moveTo(size.width * 0.72f, size.height * 0.12f)
            lineTo(size.width * 0.88f, size.height * 0.18f)
            lineTo(size.width * 0.76f, size.height * 0.32f)
        }

        drawPath(
            arrow,
            iconColor,
            style = Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
    }
}

// =====================================================
// EMPTY STATE
// =====================================================

@Composable
internal fun EmptyStockOutState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = OutSurface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(OutSoftBrush)
                .padding(
                    horizontal = 22.dp,
                    vertical = 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(91.dp)
                    .background(
                        stockOutIconBrush(),
                        RoundedCornerShape(27.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                StockOutConveyorIllustration(
                    Modifier.size(65.dp)
                )
            }

            Spacer(Modifier.height(17.dp))

            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = OutText
            )

            Spacer(Modifier.height(7.dp))

            Text(
                description,
                fontSize = 11.sp,
                color = OutMuted,
                lineHeight = 17.sp
            )

            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(11.dp))

                TextButton(onClick = onAction) {
                    Text(
                        actionLabel,
                        color = OutRoseDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =====================================================
// FORM COMPONENTS
// =====================================================

@Composable
internal fun FormLabel(text: String) {
    Text(
        text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = OutText
    )
}

@Composable
internal fun stockOutFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = OutPink,
        unfocusedBorderColor = OutBorder,
        focusedLabelColor = OutRoseDark,
        cursorColor = OutRoseDark,
        focusedContainerColor = OutSurface,
        unfocusedContainerColor = OutSurface
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> StockSelectionField(
    value: String,
    enabled: Boolean,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { shouldExpand ->
            if (enabled) {
                expanded = shouldExpand
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    type = MenuAnchorType.PrimaryNotEditable,
                    enabled = enabled
                ),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OutPink,
                unfocusedBorderColor = OutBorder,
                focusedLabelColor = OutRoseDark,
                cursorColor = OutRoseDark,
                focusedContainerColor = OutSurface,
                unfocusedContainerColor = OutSurface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledTextColor = OutMuted
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .heightIn(max = 240.dp)
                .background(OutSurface)
        ) {
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            "Tidak ada pilihan tersedia.",
                            fontSize = 12.sp,
                            color = OutMuted
                        )
                    },
                    onClick = {
                        expanded = false
                    }
                )
            } else {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                optionLabel(option),
                                fontSize = 12.sp,
                                color = OutText
                            )
                        },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// =====================================================
// TRANSACTION HISTORY CARD
// =====================================================

@Composable
internal fun StockOutTransactionCard(
    transaction: com.example.copera.data.model.StockOutData,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    val typeLabel = when (transaction.type) {
        "sale" -> "Penjualan"
        "internal_use" -> "Penggunaan Internal"
        "supplier_return" -> "Retur Pemasok"
        "adjustment" -> "Penyesuaian"
        else -> transaction.type ?: "Barang Keluar"
    }

    val badgeBrush = Brush.linearGradient(
        listOf(
            colors.secondary.copy(alpha = 0.22f),
            colors.tertiary.copy(alpha = 0.20f)
        )
    )

    val interactionSource = remember {
        MutableInteractionSource()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(
            containerColor = OutSurface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(54.dp)
                        .background(
                            stockOutIconBrush(),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    StockOutConveyorIllustration(
                        Modifier.size(40.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        transaction.transaction_number
                            ?: "Transaksi #${transaction.id}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OutText
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        transaction.transaction_date
                            ?.replace("T", " ")
                            ?.take(16) ?: "-",
                        fontSize = 10.sp,
                        color = OutMuted
                    )
                }

                Box(
                    Modifier
                        .background(
                            badgeBrush,
                            RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        typeLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = OutRoseDark
                    )
                }
            }

            Spacer(Modifier.height(15.dp))
            HorizontalDivider(color = OutBorder)
            Spacer(Modifier.height(13.dp))

            Text(
                "DAFTAR BARANG",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = OutMuted
            )

            Spacer(Modifier.height(12.dp))

            transaction.details.forEachIndexed { index, detail ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .background(
                                stockOutProductIconBrush(index),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ProductItemGlyph(
                            Modifier.size(21.dp)
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            detail.product?.name
                                ?: "Produk #${detail.product_id}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OutText
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            "Gudang: ${detail.warehouse?.name ?: "-"}",
                            fontSize = 10.sp,
                            color = OutMuted
                        )
                    }

                    Text(
                        "${detail.quantity} ${detail.unit?.symbol ?: detail.unit?.name ?: ""}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OutRoseDark
                    )
                }
            }

            HorizontalDivider(color = OutBorder)
            Spacer(Modifier.height(13.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "TANGGAL TRANSAKSI",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = OutMuted
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        transaction.transaction_date
                            ?.replace("T", " ")
                            ?.take(16) ?: "-",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = OutText
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "JUMLAH ITEM",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = OutMuted
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "${transaction.details.size} item",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OutText
                    )
                }
            }

            if (!transaction.reason.isNullOrBlank()) {
                Spacer(Modifier.height(13.dp))

                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            colors.surfaceVariant.copy(
                                alpha = if (isDark) 0.85f else 0.65f
                            ),
                            RoundedCornerShape(13.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        "ALASAN TRANSAKSI",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = OutMuted
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        transaction.reason,
                        fontSize = 11.sp,
                        color = OutText
                    )
                }
            }

            Spacer(Modifier.height(13.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        OutCardBrush,
                        RoundedCornerShape(13.dp)
                    )
                    .padding(
                        horizontal = 13.dp,
                        vertical = 11.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Lihat rincian transaksi",
                    Modifier.weight(1f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = OutRoseDark
                )

                Text(
                    "Buka  ›",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = OutRoseDark
                )
            }
        }
    }
}

// =====================================================
// INVENTORY RACK ILLUSTRATION
// =====================================================

@Composable
internal fun InventoryRackIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.025f
        val outline = Color(0xFF9D789B)

        drawOval(
            Color(0xFFB99BB9).copy(alpha = 0.18f),
            Offset(w * 0.10f, h * 0.83f),
            Size(w * 0.82f, h * 0.11f)
        )

        listOf(0.16f, 0.78f).forEach { x ->
            drawRoundRect(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFD9B8D8),
                        Color(0xFFAD8EBA)
                    )
                ),
                Offset(w * x, h * 0.12f),
                Size(w * 0.07f, h * 0.70f),
                CornerRadius(8f)
            )
        }

        listOf(0.31f, 0.56f, 0.81f).forEach { y ->
            drawRoundRect(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFE8C9D9),
                        Color(0xFFBFA4C9)
                    )
                ),
                Offset(w * 0.11f, h * y),
                Size(w * 0.78f, h * 0.065f),
                CornerRadius(8f)
            )

            drawRoundRect(
                outline.copy(alpha = 0.55f),
                Offset(w * 0.11f, h * y),
                Size(w * 0.78f, h * 0.065f),
                CornerRadius(8f),
                style = Stroke(line)
            )
        }

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFFFE9DC),
                    Color(0xFFE9BFAF)
                )
            ),
            Offset(w * 0.31f, h * 0.16f),
            Size(w * 0.34f, h * 0.14f),
            CornerRadius(7f)
        )

        drawRoundRect(
            Color(0xFFB88A91),
            Offset(w * 0.31f, h * 0.16f),
            Size(w * 0.34f, h * 0.14f),
            CornerRadius(7f),
            style = Stroke(line)
        )

        drawRoundRect(
            Color.White.copy(alpha = 0.85f),
            Offset(w * 0.43f, h * 0.20f),
            Size(w * 0.10f, h * 0.055f),
            CornerRadius(3f)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFE7D9F0),
                    Color(0xFFC3AED8)
                )
            ),
            Offset(w * 0.22f, h * 0.37f),
            Size(w * 0.27f, h * 0.17f),
            CornerRadius(7f)
        )

        drawRoundRect(
            outline,
            Offset(w * 0.22f, h * 0.37f),
            Size(w * 0.27f, h * 0.17f),
            CornerRadius(7f),
            style = Stroke(line)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFFFE8E0),
                    Color(0xFFE9B8AD)
                )
            ),
            Offset(w * 0.53f, h * 0.39f),
            Size(w * 0.27f, h * 0.15f),
            CornerRadius(7f)
        )

        drawRoundRect(
            outline,
            Offset(w * 0.53f, h * 0.39f),
            Size(w * 0.27f, h * 0.15f),
            CornerRadius(7f),
            style = Stroke(line)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFF4D7E3),
                    Color(0xFFD8ADC6)
                )
            ),
            Offset(w * 0.34f, h * 0.61f),
            Size(w * 0.38f, h * 0.17f),
            CornerRadius(8f)
        )

        drawRoundRect(
            outline,
            Offset(w * 0.34f, h * 0.61f),
            Size(w * 0.38f, h * 0.17f),
            CornerRadius(8f),
            style = Stroke(line)
        )

        drawLine(
            Color.White.copy(alpha = 0.8f),
            Offset(w * 0.47f, h * 0.62f),
            Offset(w * 0.47f, h * 0.77f),
            line * 1.5f
        )

        drawCircle(
            Color.White.copy(alpha = 0.85f),
            w * 0.025f,
            Offset(w * 0.84f, h * 0.08f)
        )
    }
}

// =====================================================
// STOCK OUT CONVEYOR ILLUSTRATION
// =====================================================

@Composable
internal fun StockOutConveyorIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.025f
        val outline = Color(0xFF98718F)

        drawCircle(
            Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = 0.8f),
                    Color.Transparent
                ),
                center = Offset(w * 0.52f, h * 0.38f),
                radius = w * 0.55f
            ),
            w * 0.55f,
            Offset(w * 0.52f, h * 0.38f)
        )

        drawRoundRect(
            Color(0xFFB995B6),
            Offset(w * 0.23f, h * 0.72f),
            Size(w * 0.08f, h * 0.20f),
            CornerRadius(5f)
        )

        drawRoundRect(
            Color(0xFFB995B6),
            Offset(w * 0.70f, h * 0.72f),
            Size(w * 0.08f, h * 0.20f),
            CornerRadius(5f)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFD9BBD8),
                    Color(0xFFB89ABD),
                    Color(0xFF9E83AD)
                )
            ),
            Offset(w * 0.08f, h * 0.65f),
            Size(w * 0.84f, h * 0.18f),
            CornerRadius(h * 0.08f)
        )

        drawRoundRect(
            outline.copy(alpha = 0.65f),
            Offset(w * 0.08f, h * 0.65f),
            Size(w * 0.84f, h * 0.18f),
            CornerRadius(h * 0.08f),
            style = Stroke(stroke)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFF8E5EF),
                    Color(0xFFE7D7EF)
                )
            ),
            Offset(w * 0.12f, h * 0.61f),
            Size(w * 0.76f, h * 0.10f),
            CornerRadius(h * 0.05f)
        )

        for (i in 0..4) {
            val x = w * (0.20f + i * 0.15f)

            drawCircle(
                Color(0xFFB18FAF),
                h * 0.025f,
                Offset(x, h * 0.77f)
            )
        }

        drawOval(
            Color(0xFFB99BB9).copy(alpha = 0.2f),
            Offset(w * 0.29f, h * 0.56f),
            Size(w * 0.45f, h * 0.10f)
        )

        val front = Path().apply {
            moveTo(w * 0.29f, h * 0.34f)
            lineTo(w * 0.53f, h * 0.47f)
            lineTo(w * 0.53f, h * 0.66f)
            lineTo(w * 0.29f, h * 0.53f)
            close()
        }

        drawPath(
            front,
            Brush.linearGradient(
                listOf(
                    Color(0xFFE8BFD1),
                    Color(0xFFD49DB9)
                )
            )
        )

        drawPath(
            front,
            outline,
            style = Stroke(stroke)
        )

        val side = Path().apply {
            moveTo(w * 0.53f, h * 0.47f)
            lineTo(w * 0.76f, h * 0.34f)
            lineTo(w * 0.76f, h * 0.53f)
            lineTo(w * 0.53f, h * 0.66f)
            close()
        }

        drawPath(
            side,
            Brush.linearGradient(
                listOf(
                    Color(0xFFE6C9E9),
                    Color(0xFFC6A7D4)
                )
            )
        )

        drawPath(
            side,
            outline,
            style = Stroke(stroke)
        )

        val top = Path().apply {
            moveTo(w * 0.29f, h * 0.34f)
            lineTo(w * 0.52f, h * 0.21f)
            lineTo(w * 0.76f, h * 0.34f)
            lineTo(w * 0.53f, h * 0.47f)
            close()
        }

        drawPath(
            top,
            Brush.linearGradient(
                listOf(
                    Color(0xFFFFEBDD),
                    Color(0xFFF0D2D9)
                )
            )
        )

        drawPath(
            top,
            outline,
            style = Stroke(stroke)
        )

        drawLine(
            Color(0xFFC18EA9),
            Offset(w * 0.52f, h * 0.22f),
            Offset(w * 0.53f, h * 0.47f),
            stroke * 1.6f
        )

        drawRoundRect(
            Color(0xFFFFF9F4),
            Offset(w * 0.59f, h * 0.39f),
            Size(w * 0.105f, h * 0.075f),
            CornerRadius(3f)
        )

        drawLine(
            Color(0xFFB58AA8),
            Offset(w * 0.61f, h * 0.415f),
            Offset(w * 0.68f, h * 0.415f),
            stroke * 0.7f
        )

        drawLine(
            Color(0xFFB58AA8),
            Offset(w * 0.61f, h * 0.44f),
            Offset(w * 0.665f, h * 0.44f),
            stroke * 0.7f
        )

        drawCircle(
            Color.White,
            w * 0.025f,
            Offset(w * 0.17f, h * 0.22f)
        )

        drawLine(
            Color(0xFFD6A5BD),
            Offset(w * 0.17f, h * 0.16f),
            Offset(w * 0.17f, h * 0.28f),
            stroke
        )

        drawLine(
            Color(0xFFD6A5BD),
            Offset(w * 0.11f, h * 0.22f),
            Offset(w * 0.23f, h * 0.22f),
            stroke
        )
    }
}

// =====================================================
// PRODUCT ITEM GLYPH
// =====================================================

@Composable
internal fun ProductItemGlyph(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.075f
        val outline = Color(0xFF9B7896)

        val top = Path().apply {
            moveTo(w * 0.17f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.13f)
            lineTo(w * 0.83f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.51f)
            close()
        }

        drawPath(
            top,
            Brush.linearGradient(
                listOf(
                    Color(0xFFFFE9E0),
                    Color(0xFFE5CBE9)
                )
            )
        )

        drawPath(
            top,
            outline,
            style = Stroke(line)
        )

        val left = Path().apply {
            moveTo(w * 0.17f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.51f)
            lineTo(w * 0.50f, h * 0.88f)
            lineTo(w * 0.17f, h * 0.69f)
            close()
        }

        drawPath(left, Color(0xFFE9C2D5))
        drawPath(left, outline, style = Stroke(line))

        val right = Path().apply {
            moveTo(w * 0.50f, h * 0.51f)
            lineTo(w * 0.83f, h * 0.32f)
            lineTo(w * 0.83f, h * 0.69f)
            lineTo(w * 0.50f, h * 0.88f)
            close()
        }

        drawPath(right, Color(0xFFD6C3E6))
        drawPath(right, outline, style = Stroke(line))

        drawLine(
            Color.White.copy(alpha = 0.9f),
            Offset(w * 0.50f, h * 0.52f),
            Offset(w * 0.50f, h * 0.85f),
            line
        )
    }
}