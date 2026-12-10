
package com.example.copera.ui.screens.stockadjustments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.copera.TransactionCategorySelector
import com.example.copera.data.model.StockAdjustment

@Composable
internal fun StockAdjustmentListPage(
    adjustments: List<StockAdjustment>,
    totalAdjustments: Int,
    searchQuery: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (Int) -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AdjustmentGalaxyBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 15.dp)
        ) {
            TransactionCategorySelector(
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected,
                isDarkTheme = AdjIsDark
            )

            Spacer(Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(
                    1.dp,
                    if (AdjIsDark) AdjBorder else Color.White.copy(alpha = 0.85f)
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AdjHeroBrush)
                        .padding(start = 18.dp, top = 17.dp, bottom = 15.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.56f)
                    ) {
                        Text(
                            "INVENTORY CONTROL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdjRoseDark,
                            letterSpacing = 1.2.sp
                        )

                        Spacer(Modifier.height(7.dp))

                        Text(
                            "Stock\nAdjustment",
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdjText
                        )

                        Spacer(Modifier.height(7.dp))

                        Text(
                            "Sesuaikan stok sistem dengan hasil pemeriksaan fisik.",
                            fontSize = 10.sp,
                            lineHeight = 15.sp,
                            color = AdjRoseDark
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    AdjSurface.copy(alpha = 0.78f),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .background(AdjPink, CircleShape)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                "Stock opname & koreksi",
                                fontSize = 9.sp,
                                color = AdjRoseDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    AdjustmentGalaxyIllustration(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxWidth(0.49f)
                            .height(160.dp)
                            .padding(end = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Button(
                onClick = onAddClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(53.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdjPink),
                contentPadding = PaddingValues(0.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 1.dp
                )
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(AdjButtonBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(27.dp)
                                .background(
                                    Color.White.copy(alpha = 0.25f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Spacer(Modifier.width(9.dp))

                        Text(
                            "Tambah Penyesuaian Stok",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AdjSurface),
                border = BorderStroke(1.dp, AdjBorder),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AdjCardBrush)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(49.dp)
                            .background(AdjSoftBrush, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = AdjRoseDark,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    Spacer(Modifier.width(13.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            "Total Penyesuaian",
                            fontSize = 11.sp,
                            color = AdjMuted
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            if (isLoading) "..." else totalAdjustments.toString(),
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdjText
                        )

                        Text(
                            "Transaksi tercatat",
                            fontSize = 9.sp,
                            color = AdjMuted
                        )
                    }

                    Text(
                        "ADJUSTMENT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjRoseDark,
                        modifier = Modifier
                            .background(AdjPinkSoft, RoundedCornerShape(9.dp))
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(Modifier.height(23.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Riwayat Penyesuaian",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjText
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        "Daftar perubahan jumlah stok barang",
                        fontSize = 10.sp,
                        color = AdjMuted
                    )
                }

                TextButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    contentPadding = PaddingValues(horizontal = 7.dp)
                ) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = null,
                        tint = AdjRoseDark,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(Modifier.width(4.dp))

                    Text(
                        "Muat ulang",
                        color = AdjRoseDark,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AdjPink,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                errorMessage != null -> {
                    AdjustmentMessageCard(
                        message = errorMessage,
                        onAction = onRefresh
                    )
                }

                adjustments.isEmpty() -> {
                    AdjustmentEmptyState(
                        isSearching = searchQuery.isNotBlank()
                    )
                }

                else -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        adjustments.forEach { transaction ->
                            StockAdjustmentCard(
                                transaction = transaction,
                                onClick = { onTransactionClick(transaction.id) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
internal fun AdjustmentMessageCard(
    message: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdjSurface),
        border = BorderStroke(1.dp, AdjBorder)
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Tidak dapat memuat data",
                color = AdjRed,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(message, color = AdjMuted, fontSize = 11.sp)

            TextButton(onClick = onAction) {
                Text("Coba Lagi", color = AdjRoseDark)
            }
        }
    }
}

@Composable
internal fun AdjustmentEmptyState(isSearching: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AdjSurface),
        border = BorderStroke(1.dp, AdjBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdjCardBrush)
                .padding(horizontal = 20.dp, vertical = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AdjustmentGalaxyIllustration(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(125.dp)
            )

            Spacer(Modifier.height(7.dp))

            Text(
                if (isSearching) "Data Tidak Ditemukan"
                else "Belum Ada Penyesuaian",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AdjText
            )

            Spacer(Modifier.height(5.dp))

            Text(
                if (isSearching) {
                    "Coba gunakan kata kunci pencarian lain."
                } else {
                    "Riwayat penyesuaian stok akan muncul di sini."
                },
                fontSize = 10.sp,
                color = AdjMuted
            )
        }
    }
}

@Composable
internal fun StockAdjustmentCard(
    transaction: StockAdjustment,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = AdjSurface),
        border = BorderStroke(1.dp, AdjBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdjCardBrush)
                .padding(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(39.dp)
                        .background(AdjSoftBrush, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "±",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjRoseDark
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        adjustmentText(
                            transaction.transaction_number,
                            "Transaksi #${transaction.id}"
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjText
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        adjustmentText(transaction.transaction_date)
                            .replace("T", " ")
                            .take(16),
                        fontSize = 9.sp,
                        color = AdjMuted
                    )
                }

                Text(
                    "PENYESUAIAN",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdjRoseDark,
                    modifier = Modifier
                        .background(AdjPinkSoft, RoundedCornerShape(7.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(13.dp))
            HorizontalDivider(color = AdjBorder)
            Spacer(Modifier.height(12.dp))

            Text(
                "RINCIAN PERUBAHAN STOK",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                color = AdjMuted
            )

            Spacer(Modifier.height(10.dp))

            transaction.details.forEachIndexed { index, detail ->
                val difference = detail.difference_quantity

                val differenceColor = when {
                    difference > 0 -> AdjGreen
                    difference < 0 -> AdjRed
                    else -> AdjMuted
                }

                val differenceBackground = when {
                    difference > 0 -> if (AdjIsDark) {
                        Color(0xFF294236)
                    } else Color(0xFFEAF3ED)

                    difference < 0 -> if (AdjIsDark) {
                        Color(0xFF493139)
                    } else Color(0xFFFAECEE)

                    else -> AdjPinkPale
                }

                val unit = adjustmentText(
                    detail.unit?.symbol?.takeIf { it.isNotBlank() }
                        ?: detail.unit?.name,
                    ""
                )

                Column(
                    modifier = Modifier.padding(
                        bottom = if (index == transaction.details.lastIndex) {
                            0.dp
                        } else 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        adjustmentText(
                            detail.product?.name,
                            detail.product_id?.let { "Produk #$it" } ?: "Produk"
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AdjText
                    )

                    Text(
                        "SKU: ${adjustmentText(detail.product?.sku)}",
                        fontSize = 9.sp,
                        color = AdjMuted
                    )

                    Text(
                        "Gudang: ${adjustmentText(detail.warehouse?.name)}",
                        fontSize = 9.sp,
                        color = AdjMuted
                    )

                    Text(
                        "Batch: ${
                            adjustmentText(
                                detail.batch?.batch_number?.takeIf { it.isNotBlank() }
                                    ?: detail.batch?.batch_code
                            )
                        }",
                        fontSize = 9.sp,
                        color = AdjMuted
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Sistem: ${formatAdjustmentQuantity(detail.system_quantity)} $unit",
                            fontSize = 10.sp,
                            color = AdjMuted
                        )

                        Text(
                            "Fisik: ${formatAdjustmentQuantity(detail.physical_quantity)} $unit",
                            fontSize = 10.sp,
                            color = AdjText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                differenceBackground,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Selisih stok",
                            fontSize = 10.sp,
                            color = AdjText,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "${if (difference > 0) "+" else ""}${
                                formatAdjustmentQuantity(difference)
                            } $unit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = differenceColor
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = AdjBorder)
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "ALASAN PENYESUAIAN",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjMuted
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        adjustmentText(transaction.reason),
                        fontSize = 10.sp,
                        color = AdjText,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "JUMLAH ITEM",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjMuted
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "${transaction.details.size} item",
                        fontSize = 10.sp,
                        color = AdjText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            transaction.description
                ?.takeIf { it.isNotBlank() && !it.equals("null", true) }
                ?.let {
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "Keterangan: $it",
                        fontSize = 9.sp,
                        color = AdjMuted
                    )
                }

            transaction.user?.name
                ?.takeIf { it.isNotBlank() && !it.equals("null", true) }
                ?.let {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Dibuat oleh: $it",
                        fontSize = 9.sp,
                        color = AdjMuted
                    )
                }

            Spacer(Modifier.height(11.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Ketuk untuk melihat detail",
                    fontSize = 9.sp,
                    color = AdjRoseDark,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    "›",
                    fontSize = 18.sp,
                    color = AdjRoseDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
