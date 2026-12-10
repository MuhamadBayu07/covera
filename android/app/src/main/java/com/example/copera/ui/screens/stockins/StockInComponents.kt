
package com.example.copera.ui.screens.stockins

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockInData

// =====================================================
// GALAXY BACKGROUND
// =====================================================

@Composable
internal fun InGalaxyBackground() {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.background,
                    colors.surface,
                    colors.background
                )
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.secondary.copy(
                        alpha = if (isDark) 0.09f else 0.16f
                    ),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.95f, size.height * 0.12f),
                radius = size.width * 0.42f
            ),
            radius = size.width * 0.42f,
            center = Offset(size.width * 0.95f, size.height * 0.12f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.tertiary.copy(
                        alpha = if (isDark) 0.07f else 0.13f
                    ),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.05f, size.height * 0.72f),
                radius = size.width * 0.48f
            ),
            radius = size.width * 0.48f,
            center = Offset(size.width * 0.05f, size.height * 0.72f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.secondary.copy(
                        alpha = if (isDark) 0.06f else 0.10f
                    ),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.9f, size.height * 0.88f),
                radius = size.width * 0.35f
            ),
            radius = size.width * 0.35f,
            center = Offset(size.width * 0.9f, size.height * 0.88f)
        )
    }
}

// =====================================================
// EMPTY STATE
// =====================================================

@Composable
internal fun EmptyStateCard(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    iconColor: Color
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    val surfaceColor = colors.surface
    val iconBackground = if (isDark) {
        Brush.linearGradient(
            listOf(
                colors.surfaceVariant,
                colors.surface,
                colors.surfaceVariant.copy(alpha = 0.7f)
            )
        )
    } else {
        InSoftBrush
    }

    val titleColor = colors.onSurface
    val descriptionColor = colors.onSurfaceVariant
    val actionColor = if (isDark) colors.primary else InRoseDark

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = surfaceColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDark) 1.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 27.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(
                        brush = iconBackground,
                        shape = RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                StockInIllustration(
                    modifier = Modifier.size(42.dp),
                    boxColor = iconColor
                )
            }

            Spacer(Modifier.height(15.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 11.sp,
                color = descriptionColor,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center
            )

            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(10.dp))

                TextButton(onClick = onAction) {
                    Text(
                        text = actionLabel,
                        color = actionColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// =====================================================
// STOCK IN TRANSACTION CARD
// =====================================================

@Composable
internal fun StockInTransactionCard(
    transaction: StockInData,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    val cardBackground = colors.surface

    val iconBackground = if (isDark) {
        Brush.linearGradient(
            listOf(
                colors.surfaceVariant,
                colors.surface,
                colors.surfaceVariant.copy(alpha = 0.7f)
            )
        )
    } else {
        InSoftBrush
    }

    val badgeBackground = if (isDark) {
        colors.primary.copy(alpha = 0.16f)
    } else {
        InPinkSoft
    }

    val badgeText = if (isDark) {
        colors.primary
    } else {
        InRoseDark
    }

    val itemAccentBackground = if (isDark) {
        colors.secondary.copy(alpha = 0.14f)
    } else {
        InPinkSoft
    }

    val itemAlternateBackground = if (isDark) {
        colors.tertiary.copy(alpha = 0.13f)
    } else {
        InPeach.copy(alpha = 0.7f)
    }

    val footerBackground = if (isDark) {
        Brush.linearGradient(
            listOf(
                colors.surfaceVariant.copy(alpha = 0.8f),
                colors.surface,
                colors.surfaceVariant.copy(alpha = 0.7f)
            )
        )
    } else {
        InSoftBrush
    }

    val accentText = if (isDark) {
        colors.primary
    } else {
        InRoseDark
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDark) 1.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            brush = iconBackground,
                            shape = RoundedCornerShape(15.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    StockInIllustration(
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = transaction.transactionNumber
                            ?: "Transaksi #${transaction.id}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = transaction.transactionDate
                            ?.replace("T", " ")
                            ?.take(16) ?: "-",
                        fontSize = 10.sp,
                        color = colors.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            badgeBackground,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        text = "Barang Masuk",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            HorizontalDivider(color = colors.outline)

            Spacer(Modifier.height(13.dp))

            Text(
                text = "DAFTAR BARANG",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(11.dp))

            transaction.details.forEachIndexed { index, detail ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(35.dp)
                            .background(
                                if (index % 2 == 0) {
                                    itemAccentBackground
                                } else {
                                    itemAlternateBackground
                                },
                                RoundedCornerShape(11.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = detail.product?.name
                                ?: "Produk #${detail.productId ?: "-"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = "SKU: ${detail.product?.sku ?: "-"}",
                            fontSize = 10.sp,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "${detail.quantity} ${
                            detail.unit?.symbol ?: detail.unit?.name ?: ""
                        }",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentText
                    )
                }
            }

            HorizontalDivider(color = colors.outline)

            Spacer(Modifier.height(13.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "PEMASOK",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = colors.onSurfaceVariant
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = transaction.supplierName
                            ?.takeIf { it.isNotBlank() }
                            ?: "Tidak dicantumkan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "JUMLAH ITEM",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = colors.onSurfaceVariant
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = "${transaction.details.size} item",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                }
            }

            Spacer(Modifier.height(13.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = footerBackground,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lihat rincian transaksi",
                    modifier = Modifier.weight(1f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) {
                        colors.onSurface
                    } else {
                        InRoseDark
                    }
                )

                Text(
                    text = "Buka",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentText
                )
            }
        }
    }
}

// =====================================================
// FORM LABEL
// =====================================================

@Composable
internal fun FormLabel(text: String) {
    val colors = MaterialTheme.colorScheme

    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface
    )
}

// =====================================================
// PASTEL TEXT FIELD COLORS
// =====================================================

@Composable
internal fun pastelFieldColors() = run {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = if (isDark) colors.primary else InPink,
        unfocusedBorderColor = if (isDark) colors.outline else InBorder,
        disabledBorderColor = if (isDark) {
            colors.outline.copy(alpha = 0.55f)
        } else {
            InBorder.copy(alpha = 0.55f)
        },

        focusedLabelColor = if (isDark) colors.primary else InRoseDark,
        unfocusedLabelColor = colors.onSurfaceVariant,
        disabledLabelColor = colors.onSurfaceVariant,

        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        disabledTextColor = colors.onSurfaceVariant,

        cursorColor = if (isDark) colors.primary else InRoseDark,

        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        disabledContainerColor = if (isDark) {
            colors.surfaceVariant.copy(alpha = 0.45f)
        } else {
            InPinkSoft.copy(alpha = 0.35f)
        }
    )
}

// =====================================================
// SELECTION FIELD
// =====================================================

@Composable
internal fun <T> SelectionField(
    value: String,
    enabled: Boolean,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = "Buka pilihan",
                    tint = if (enabled) {
                        if (isDark) colors.primary else InRoseDark
                    } else {
                        colors.onSurfaceVariant
                    }
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            colors = pastelFieldColors()
        )

        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        expanded = true
                    }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .heightIn(max = 250.dp)
                .background(
                    color = colors.surface,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = optionLabel(option),
                            fontSize = 13.sp,
                            color = colors.onSurface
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

// =====================================================
// 3D STOCK IN ILLUSTRATION
// =====================================================

@Composable
internal fun StockInIllustration(
    modifier: Modifier = Modifier,
    boxColor: Color = Color.Unspecified
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    val primaryBoxColor = when {
        isDark -> colors.primary
        boxColor == Color.Unspecified -> colors.primary
        else -> boxColor
    }

    val secondaryBoxColor = colors.secondary
    val tertiaryBoxColor = colors.tertiary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val left = w * 0.13f
        val right = w * 0.87f
        val center = w * 0.5f

        val top = h * 0.31f
        val bottom = h * 0.83f

        val stroke = size.minDimension * 0.035f

        drawOval(
            color = colors.onSurface.copy(
                alpha = if (isDark) 0.22f else 0.12f
            ),
            topLeft = Offset(w * 0.17f, h * 0.78f),
            size = Size(w * 0.68f, h * 0.12f)
        )

        val front = Path().apply {
            moveTo(left, top + h * 0.13f)
            lineTo(center, top + h * 0.30f)
            lineTo(center, bottom)
            lineTo(left, bottom - h * 0.14f)
            close()
        }

        drawPath(
            path = front,
            brush = Brush.linearGradient(
                colors = listOf(
                    primaryBoxColor.copy(alpha = 0.72f),
                    primaryBoxColor,
                    secondaryBoxColor
                ),
                start = Offset(left, top),
                end = Offset(center, bottom)
            )
        )

        val side = Path().apply {
            moveTo(center, top + h * 0.30f)
            lineTo(right, top + h * 0.13f)
            lineTo(right, bottom - h * 0.14f)
            lineTo(center, bottom)
            close()
        }

        drawPath(
            path = side,
            brush = Brush.linearGradient(
                colors = listOf(
                    secondaryBoxColor,
                    tertiaryBoxColor,
                    tertiaryBoxColor.copy(alpha = 0.8f)
                ),
                start = Offset(center, top),
                end = Offset(right, bottom)
            )
        )

        val topFace = Path().apply {
            moveTo(left, top + h * 0.13f)
            lineTo(center, top)
            lineTo(right, top + h * 0.13f)
            lineTo(center, top + h * 0.30f)
            close()
        }

        drawPath(
            path = topFace,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.surfaceVariant,
                    secondaryBoxColor.copy(alpha = 0.75f),
                    tertiaryBoxColor.copy(alpha = 0.8f)
                ),
                start = Offset(left, top),
                end = Offset(right, top + h * 0.3f)
            )
        )

        val outline = Path().apply {
            moveTo(left, top + h * 0.13f)
            lineTo(center, top)
            lineTo(right, top + h * 0.13f)
            lineTo(right, bottom - h * 0.14f)
            lineTo(center, bottom)
            lineTo(left, bottom - h * 0.14f)
            close()
        }

        drawPath(
            path = outline,
            color = primaryBoxColor.copy(alpha = 0.85f),
            style = Stroke(width = stroke)
        )

        drawLine(
            color = colors.onSurface.copy(alpha = 0.55f),
            start = Offset(left, top + h * 0.13f),
            end = Offset(center, top + h * 0.30f),
            strokeWidth = stroke
        )

        drawLine(
            color = colors.onSurface.copy(alpha = 0.4f),
            start = Offset(center, top + h * 0.30f),
            end = Offset(right, top + h * 0.13f),
            strokeWidth = stroke
        )

        drawLine(
            color = colors.onSurface.copy(alpha = 0.45f),
            start = Offset(center, top + h * 0.30f),
            end = Offset(center, bottom),
            strokeWidth = stroke
        )

        drawRoundRect(
            color = colors.surface.copy(alpha = 0.82f),
            topLeft = Offset(w * 0.29f, h * 0.51f),
            size = Size(w * 0.16f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.025f)
        )

        drawLine(
            color = primaryBoxColor.copy(alpha = 0.85f),
            start = Offset(w * 0.32f, h * 0.55f),
            end = Offset(w * 0.42f, h * 0.55f),
            strokeWidth = stroke * 0.75f
        )

        drawCircle(
            color = colors.onSurface.copy(alpha = 0.55f),
            radius = w * 0.035f,
            center = Offset(w * 0.77f, h * 0.13f)
        )

        drawLine(
            color = colors.onSurface.copy(alpha = 0.55f),
            start = Offset(w * 0.77f, h * 0.02f),
            end = Offset(w * 0.77f, h * 0.24f),
            strokeWidth = stroke * 0.8f
        )

        drawLine(
            color = colors.onSurface.copy(alpha = 0.55f),
            start = Offset(w * 0.66f, h * 0.13f),
            end = Offset(w * 0.88f, h * 0.13f),
            strokeWidth = stroke * 0.8f
        )
    }
}
