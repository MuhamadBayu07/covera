
package com.example.copera.ui.screens.qc

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.QCInspectionData
import com.example.copera.data.model.QCPendingData
import com.example.copera.data.model.QCUnitGroup
import androidx.compose.foundation.clickable

// ============================================================
// TEMA QC - LIGHT MODE DAN DARK MODE
// ============================================================

@Composable
internal fun isQCOutDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

internal val QCOutBackground: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFF191620)
    } else {
        Color(0xFFFBF7FA)
    }

internal val QCOutSurface: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFF27222F)
    } else {
        Color(0xFFFFFEFF)
    }

internal val QCOutPink: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFD9A8C4)
    } else {
        Color(0xFFD49AB5)
    }

internal val QCOutPinkSoft: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFF403044)
    } else {
        Color(0xFFF5E3EC)
    }

internal val QCOutRoseDark: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFE0B2CF)
    } else {
        Color(0xFF95627F)
    }

internal val QCOutPeachDark: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFE0AD98)
    } else {
        Color(0xFFAD7E70)
    }

internal val QCOutCream: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFF302938)
    } else {
        Color(0xFFFFF9F5)
    }

internal val QCOutText: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFF2EAF2)
    } else {
        Color(0xFF51434F)
    }

internal val QCOutMuted: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFB5A6B8)
    } else {
        Color(0xFF9A8996)
    }

internal val QCOutBorder: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFF494052)
    } else {
        Color(0xFFF0E5ED)
    }

internal val QCOutGreen: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFF9BCDB5)
    } else {
        Color(0xFF78A895)
    }

internal val QCOutRed: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFE39AA5)
    } else {
        Color(0xFFC46F78)
    }

internal val QCOutOrange: Color
    @Composable get() = if (isQCOutDarkTheme()) {
        Color(0xFFE2B092)
    } else {
        Color(0xFFAD7E70)
    }

internal val QCOutCardBrush: Brush
    @Composable get() = if (isQCOutDarkTheme()) {
        Brush.linearGradient(
            listOf(
                Color(0xFF493344),
                Color(0xFF393047),
                Color(0xFF49352F)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFFFF0F5),
                Color(0xFFF0E5F7),
                Color(0xFFFFEDE3)
            )
        )
    }

internal val QCOutIconBrush: Brush
    @Composable get() = if (isQCOutDarkTheme()) {
        Brush.linearGradient(
            listOf(
                Color(0xFF514052),
                Color(0xFF40384F),
                Color(0xFF514039)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFF5D9E5),
                Color(0xFFE1D3EF),
                Color(0xFFFFE3D5)
            )
        )
    }

// ============================================================
// KARTU STATISTIK
// ============================================================

@Composable
internal fun QCStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: String,
    accent: Color,
    gradient: Brush,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) QCOutPinkSoft else QCOutSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) accent else QCOutBorder
        ),
        elevation = CardDefaults.cardElevation(
            if (selected) 4.dp else 2.dp
        )
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QC3DIconTile(
                    icon,
                    Modifier.size(37.dp),
                    gradient
                )

                Box(
                    Modifier
                        .size(7.dp)
                        .background(accent, RoundedCornerShape(50))
                )
            }

            Text(
                value,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QCOutText
            )

            Text(
                title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )

            Text(
                subtitle,
                fontSize = 8.sp,
                color = QCOutMuted,
                maxLines = 1
            )
        }
    }
}

// ============================================================
// KARTU KELOMPOK SATUAN
// ============================================================

@Composable
internal fun QCUnitGroupCard(
    group: QCUnitGroup,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = QCOutSurface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(13.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QC3DIconTile("unit", Modifier.size(47.dp))

                Text(
                    "›",
                    fontSize = 25.sp,
                    color = QCOutMuted
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                group.unitName ?: "Satuan",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = QCOutText,
                maxLines = 1
            )

            Spacer(Modifier.height(3.dp))

            Text(
                group.unitSymbol ?: "-",
                fontSize = 10.sp,
                color = QCOutMuted
            )

            Spacer(Modifier.height(10.dp))

            QCStatusBadge(
                text = "${group.totalBatches} batch",
                type = "batch",
                color = QCOutRoseDark,
                backgroundColor = QCOutPinkSoft
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Total: ${formatQuantity(group.totalQuantity)} ${group.unitSymbol ?: ""}",
                fontSize = 9.sp,
                color = QCOutMuted
            )
        }
    }
}

// ============================================================
// BARIS ANTREAN QC
// ============================================================

@Composable
internal fun QCPendingCompactRow(
    batch: QCPendingData,
    onClick: () -> Unit
) {
    val unitName = batch.product?.unit?.name
        ?: batch.product?.unit?.symbol
        ?: "unit"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = QCOutSurface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(66.dp)
                    .background(
                        QCOutIconBrush,
                        RoundedCornerShape(17.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                QC3DProductIllustration(Modifier.size(51.dp))
            }

            Spacer(Modifier.width(11.dp))

            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    batch.product?.name ?: "Produk tidak diketahui",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = QCOutText,
                    maxLines = 2
                )

                Text(
                    "SKU: ${batch.product?.sku ?: "-"}",
                    fontSize = 9.sp,
                    color = QCOutMuted
                )

                Text(
                    "${formatQuantity(batch.quantity)} $unitName",
                    fontSize = 10.sp,
                    color = QCOutRoseDark,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Gudang: ${batch.warehouse?.name ?: "-"}",
                    fontSize = 9.sp,
                    color = QCOutMuted,
                    maxLines = 1
                )
            }

            Spacer(Modifier.width(5.dp))

            QCStatusBadge(
                text = "Periksa",
                type = "search",
                color = QCOutRoseDark,
                backgroundColor = QCOutPinkSoft
            )
        }
    }
}

// ============================================================
// KONTROL PAGINATION
// ============================================================

@Composable
internal fun PaginationControls(
    currentPage: Int,
    lastPage: Int,
    from: Int?,
    to: Int?,
    total: Int?,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (total != null) {
                "Menampilkan ${from ?: 0}–${to ?: 0} dari $total data"
            } else {
                "Halaman $currentPage dari $lastPage"
            },
            fontSize = 10.sp,
            color = QCOutMuted
        )

        Spacer(Modifier.height(9.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = currentPage > 1,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                    vertical = 5.dp
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = QCOutRoseDark
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    QCOutBorder
                )
            ) {
                Text("Sebelumnya", fontSize = 10.sp)
            }

            Spacer(Modifier.width(13.dp))

            Text(
                "$currentPage / $lastPage",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = QCOutText
            )

            Spacer(Modifier.width(13.dp))

            OutlinedButton(
                onClick = onNext,
                enabled = currentPage < lastPage,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                    vertical = 5.dp
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = QCOutRoseDark
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    QCOutBorder
                )
            ) {
                Text("Berikutnya", fontSize = 10.sp)
            }
        }
    }
}

// ============================================================
// KARTU FILTER SATUAN RIWAYAT
// ============================================================

@Composable
internal fun QCHistoryUnitCard(
    name: String,
    symbol: String,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) QCOutPinkSoft else QCOutSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) QCOutPink else QCOutBorder
        ),
        elevation = CardDefaults.cardElevation(
            if (selected) 2.dp else 1.dp
        )
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                QC3DIconTile("unit", Modifier.size(28.dp))
                Spacer(Modifier.width(6.dp))

                Text(
                    name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = QCOutText,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                symbol,
                fontSize = 9.sp,
                color = QCOutMuted
            )

            Spacer(Modifier.height(7.dp))

            Text(
                "$count pemeriksaan",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = QCOutRoseDark
            )
        }
    }
}

// ============================================================
// KARTU RIWAYAT QC
// ============================================================

@Composable
internal fun QCHistoryCompactCard(
    inspection: QCInspectionData,
    modifier: Modifier = Modifier,
    onDetail: () -> Unit
) {
    var menuExpanded by remember(inspection.id) {
        mutableStateOf(false)
    }

    val darkTheme = isQCOutDarkTheme()
    val product = inspection.batch?.product

    val resultText = when {
        inspection.failedQuantity > 0 &&
                inspection.passedQuantity > 0 -> "Sebagian gagal"
        inspection.failedQuantity > 0 -> "Gagal"
        inspection.reinspectionQuantity > 0 -> "QC ulang"
        inspection.passedQuantity > 0 -> "Lolos"
        else -> "Belum ada hasil"
    }

    val resultColor = when {
        inspection.failedQuantity > 0 -> QCOutRed
        inspection.reinspectionQuantity > 0 -> QCOutOrange
        inspection.passedQuantity > 0 -> QCOutGreen
        else -> QCOutMuted
    }

    val resultType = when {
        inspection.failedQuantity > 0 &&
                inspection.passedQuantity > 0 -> "warning"
        inspection.failedQuantity > 0 -> "fail"
        inspection.reinspectionQuantity > 0 -> "reinspection"
        inspection.passedQuantity > 0 -> "pass"
        else -> "history"
    }

    val resultBackground = when {
        inspection.failedQuantity > 0 -> {
            if (darkTheme) Color(0xFF482D38) else Color(0xFFFFEDEE)
        }
        inspection.reinspectionQuantity > 0 -> {
            if (darkTheme) Color(0xFF49372E) else Color(0xFFFFF0E6)
        }
        inspection.passedQuantity > 0 -> {
            if (darkTheme) Color(0xFF293B36) else Color(0xFFEAF5EF)
        }
        else -> QCOutPinkSoft
    }

    Card(
        modifier = modifier.clickable(onClick = onDetail),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = QCOutSurface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(91.dp)
                        .background(
                            QCOutIconBrush,
                            RoundedCornerShape(15.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    QC3DProductIllustration(Modifier.size(75.dp))
                }

                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .background(
                            if (darkTheme) {
                                Color(0xFF332B3C).copy(alpha = 0.96f)
                            } else {
                                Color.White.copy(alpha = 0.96f)
                            },
                            RoundedCornerShape(9.dp)
                        )
                ) {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(29.dp)
                    ) {
                        QCListDetailGlyph(Modifier.size(17.dp))
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text("Lihat detail", fontSize = 12.sp)
                            },
                            onClick = {
                                menuExpanded = false
                                onDetail()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(9.dp))

            Text(
                product?.name ?: "Produk tidak diketahui",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = QCOutText,
                maxLines = 2
            )

            Spacer(Modifier.height(3.dp))

            Text(
                product?.description?.takeIf { it.isNotBlank() }
                    ?: product?.unit?.symbol
                    ?: "-",
                fontSize = 9.sp,
                color = QCOutMuted,
                maxLines = 1
            )

            Spacer(Modifier.height(5.dp))

            Text(
                "Batch ${inspection.batch?.batchNumber ?: "-"}",
                fontSize = 9.sp,
                color = QCOutMuted,
                maxLines = 1
            )

            Spacer(Modifier.height(8.dp))

            QCStatusBadge(
                text = resultText,
                type = resultType,
                color = resultColor,
                backgroundColor = resultBackground
            )
        }
    }
}

// ============================================================
// TOMBOL MUAT ULANG
// ============================================================

@Composable
internal fun QCRefreshButton(
    enabled: Boolean,
    onClick: () -> Unit,
    label: String? = null
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (isQCOutDarkTheme()) {
            Color(0xFF332B3C)
        } else {
            Color.White.copy(alpha = 0.85f)
        },
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            QCOutBorder
        )
    ) {
        Row(
            Modifier.padding(
                horizontal = 10.dp,
                vertical = 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QCRefreshGlyph(Modifier.size(14.dp))

            if (label != null) {
                Spacer(Modifier.width(6.dp))

                Text(
                    label,
                    color = QCOutRoseDark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ============================================================
// TILE IKON 3D
// ============================================================

@Composable
internal fun QC3DIconTile(
    type: String,
    modifier: Modifier = Modifier,
    brush: Brush? = null
) {
    val actualBrush = brush ?: QCOutIconBrush

    Box(
        modifier.background(
            actualBrush,
            RoundedCornerShape(15.dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        when (type) {
            "product" -> QC3DProductIllustration(
                Modifier.fillMaxSize().padding(5.dp)
            )

            "unit" -> QC3DUnitIllustration(
                Modifier.fillMaxSize().padding(5.dp)
            )

            "pass" -> QC3DCheckIllustration(
                Modifier.fillMaxSize().padding(5.dp)
            )

            "reinspection" -> QC3DRecheckIllustration(
                Modifier.fillMaxSize().padding(5.dp)
            )

            else -> QCInspectionIllustration(
                Modifier.fillMaxSize().padding(5.dp)
            )
        }
    }
}

// ============================================================
// ILUSTRASI UTAMA QC 3D
// ============================================================

@Composable
internal fun QCInspectionIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.025f
        val outline = Color(0xFF98718F)

        drawOval(
            Color(0xFFB99BB9).copy(alpha = 0.18f),
            Offset(w * 0.17f, h * 0.82f),
            Size(w * 0.68f, h * 0.10f)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(
                    Color(0xFFD9BBD8),
                    Color(0xFFB89ABD),
                    Color(0xFF9E83AD)
                )
            ),
            Offset(w * 0.23f, h * 0.13f),
            Size(w * 0.53f, h * 0.68f),
            CornerRadius(w * 0.07f)
        )

        drawRoundRect(
            outline.copy(alpha = 0.65f),
            Offset(w * 0.23f, h * 0.13f),
            Size(w * 0.53f, h * 0.68f),
            CornerRadius(w * 0.07f),
            style = Stroke(line)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(Color(0xFFFFF9F4), Color(0xFFF6E9F0))
            ),
            Offset(w * 0.29f, h * 0.20f),
            Size(w * 0.41f, h * 0.54f),
            CornerRadius(w * 0.035f)
        )

        drawRoundRect(
            Brush.linearGradient(
                listOf(Color(0xFFE9C6D7), Color(0xFFC99CB9))
            ),
            Offset(w * 0.41f, h * 0.10f),
            Size(w * 0.18f, h * 0.10f),
            CornerRadius(w * 0.035f)
        )

        drawRoundRect(
            Color(0xFFFFF5EF),
            Offset(w * 0.45f, h * 0.12f),
            Size(w * 0.10f, h * 0.035f),
            CornerRadius(5f)
        )

        listOf(0.34f, 0.47f, 0.60f).forEach { y ->
            drawRoundRect(
                Color(0xFFE4D3E1),
                Offset(w * 0.43f, h * y),
                Size(w * 0.20f, h * 0.025f),
                CornerRadius(5f)
            )
        }

        listOf(0.33f, 0.46f, 0.59f).forEach { y ->
            drawRoundRect(
                Brush.linearGradient(
                    listOf(Color(0xFFD6B7D4), Color(0xFFB18EBA))
                ),
                Offset(w * 0.34f, h * (y - 0.015f)),
                Size(w * 0.055f, h * 0.055f),
                CornerRadius(5f)
            )
        }

        val check = Path().apply {
            moveTo(w * 0.35f, h * 0.345f)
            lineTo(w * 0.365f, h * 0.36f)
            lineTo(w * 0.39f, h * 0.325f)
        }

        drawPath(
            check,
            Color.White,
            style = Stroke(
                width = line * 1.5f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )

        drawCircle(
            Color.White.copy(alpha = 0.85f),
            w * 0.025f,
            Offset(w * 0.83f, h * 0.20f)
        )

        drawLine(
            Color(0xFFD6A5BD),
            Offset(w * 0.83f, h * 0.15f),
            Offset(w * 0.83f, h * 0.25f),
            line
        )
    }
}

// ============================================================
// ILUSTRASI PRODUK 3D
// ============================================================

@Composable
internal fun QC3DProductIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.035f
        val outline = Color(0xFF98718F)

        drawOval(
            Color(0xFFB99BB9).copy(alpha = 0.20f),
            Offset(w * 0.15f, h * 0.78f),
            Size(w * 0.72f, h * 0.12f)
        )

        val top = Path().apply {
            moveTo(w * 0.17f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.15f)
            lineTo(w * 0.83f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.53f)
            close()
        }

        drawPath(
            top,
            Brush.linearGradient(
                listOf(Color(0xFFFFE9E0), Color(0xFFE5CBE9))
            )
        )
        drawPath(top, outline, style = Stroke(line))

        val left = Path().apply {
            moveTo(w * 0.17f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.53f)
            lineTo(w * 0.50f, h * 0.88f)
            lineTo(w * 0.17f, h * 0.69f)
            close()
        }

        drawPath(
            left,
            Brush.linearGradient(
                listOf(Color(0xFFE9C2D5), Color(0xFFD49DB9))
            )
        )
        drawPath(left, outline, style = Stroke(line))

        val right = Path().apply {
            moveTo(w * 0.50f, h * 0.53f)
            lineTo(w * 0.83f, h * 0.34f)
            lineTo(w * 0.83f, h * 0.69f)
            lineTo(w * 0.50f, h * 0.88f)
            close()
        }

        drawPath(
            right,
            Brush.linearGradient(
                listOf(Color(0xFFD6C3E6), Color(0xFFB9A0D0))
            )
        )
        drawPath(right, outline, style = Stroke(line))

        drawLine(
            Color.White.copy(alpha = 0.9f),
            Offset(w * 0.50f, h * 0.54f),
            Offset(w * 0.50f, h * 0.85f),
            line
        )

        drawCircle(
            Color.White.copy(alpha = 0.9f),
            w * 0.035f,
            Offset(w * 0.78f, h * 0.18f)
        )
    }
}

// ============================================================
// ILUSTRASI SATUAN 3D
// ============================================================

@Composable
internal fun QC3DUnitIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.035f
        val outline = Color(0xFF98718F)

        drawOval(
            Color(0xFFB99BB9).copy(alpha = 0.18f),
            Offset(w * 0.13f, h * 0.78f),
            Size(w * 0.74f, h * 0.12f)
        )

        listOf(0.25f, 0.43f, 0.61f).forEachIndexed { index, y ->
            val left = 0.18f + index * 0.04f
            val right = 0.82f - index * 0.04f

            drawRoundRect(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFF7DFE9),
                        Color(0xFFD8C2E6),
                        Color(0xFFC3A6D0)
                    )
                ),
                Offset(w * left, h * y),
                Size(w * (right - left), h * 0.17f),
                CornerRadius(w * 0.06f)
            )

            drawRoundRect(
                outline.copy(alpha = 0.7f),
                Offset(w * left, h * y),
                Size(w * (right - left), h * 0.17f),
                CornerRadius(w * 0.06f),
                style = Stroke(line)
            )
        }
    }
}

// ============================================================
// ILUSTRASI CHECK QC
// ============================================================

@Composable
internal fun QC3DCheckIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.055f

        drawCircle(
            Brush.linearGradient(
                listOf(Color(0xFFE5F2E9), Color(0xFFB7D8C8))
            ),
            size.minDimension * 0.37f,
            Offset(w * 0.50f, h * 0.50f)
        )

        drawCircle(
            Color(0xFF78A895),
            size.minDimension * 0.37f,
            Offset(w * 0.50f, h * 0.50f),
            style = Stroke(line)
        )

        val check = Path().apply {
            moveTo(w * 0.29f, h * 0.51f)
            lineTo(w * 0.44f, h * 0.65f)
            lineTo(w * 0.73f, h * 0.34f)
        }

        drawPath(
            check,
            Color.White,
            style = Stroke(
                width = line * 1.7f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )
    }
}

// ============================================================
// ILUSTRASI QC ULANG
// ============================================================

@Composable
internal fun QC3DRecheckIllustration(
    modifier: Modifier = Modifier
) {
    val accent = QCOutPeachDark

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.07f

        drawCircle(
            Color(0xFFFFE8DD),
            size.minDimension * 0.37f,
            Offset(w * 0.50f, h * 0.50f)
        )

        drawArc(
            color = accent,
            startAngle = 45f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.64f),
            style = Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        val arrow = Path().apply {
            moveTo(w * 0.69f, h * 0.15f)
            lineTo(w * 0.86f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.34f)
        }

        drawPath(
            arrow,
            accent,
            style = Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )
    }
}

// ============================================================
// GLYPH PENCARIAN
// ============================================================

@Composable
internal fun QCMagnifierGlyph(
    modifier: Modifier = Modifier
) {
    val accent = QCOutRoseDark

    Canvas(modifier) {
        val stroke = size.minDimension * 0.10f

        drawCircle(
            accent,
            size.minDimension * 0.29f,
            Offset(size.width * 0.42f, size.height * 0.40f),
            style = Stroke(stroke)
        )

        drawLine(
            accent,
            Offset(size.width * 0.62f, size.height * 0.62f),
            Offset(size.width * 0.85f, size.height * 0.85f),
            stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

// ============================================================
// GLYPH MUAT ULANG
// ============================================================

@Composable
internal fun QCRefreshGlyph(
    modifier: Modifier = Modifier
) {
    val accent = QCOutRoseDark

    Canvas(modifier) {
        val stroke = size.minDimension * 0.12f

        drawArc(
            color = accent,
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
            accent,
            style = Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
    }
}

// ============================================================
// GLYPH DETAIL - KHUSUS KARTU RIWAYAT DI FILE INI
// ============================================================

@Composable
private fun QCListDetailGlyph(
    modifier: Modifier = Modifier
) {
    val accent = QCOutRoseDark

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.09f

        drawRoundRect(
            accent,
            Offset(w * 0.20f, h * 0.12f),
            Size(w * 0.60f, h * 0.76f),
            CornerRadius(w * 0.08f),
            style = Stroke(stroke)
        )

        listOf(0.35f, 0.51f, 0.67f).forEach { y ->
            drawLine(
                accent,
                Offset(w * 0.34f, h * y),
                Offset(w * 0.66f, h * y),
                stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

// ============================================================
// BACKGROUND SPARKLES
// ============================================================

@Composable
internal fun QCSparkles(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val stars = listOf(
            Offset(0.10f, 0.20f),
            Offset(0.24f, 0.75f),
            Offset(0.43f, 0.16f),
            Offset(0.63f, 0.82f),
            Offset(0.79f, 0.24f),
            Offset(0.91f, 0.62f),
            Offset(0.55f, 0.47f)
        )

        stars.forEachIndexed { index, point ->
            val center = Offset(
                point.x * size.width,
                point.y * size.height
            )

            val radius = if (index % 3 == 0) 2.2f else 1.4f

            drawCircle(
                Color.White.copy(alpha = 0.60f),
                radius,
                center
            )

            if (index % 3 == 0) {
                drawLine(
                    Color.White.copy(alpha = 0.55f),
                    Offset(center.x - 4f, center.y),
                    Offset(center.x + 4f, center.y),
                    1f
                )

                drawLine(
                    Color.White.copy(alpha = 0.55f),
                    Offset(center.x, center.y - 4f),
                    Offset(center.x, center.y + 4f),
                    1f
                )
            }
        }
    }
}
