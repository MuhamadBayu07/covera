
package com.example.copera.ui.screens.warehouses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.copera.data.model.WarehouseData
import androidx.compose.foundation.background
@Composable
internal fun WarehouseDetailPage(
    warehouse: WarehouseData,
    isLoading: Boolean,
    errorMessage: String,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val stockBalances = warehouse.stockBalances.orEmpty()

    val groupedStocks = remember(stockBalances) {
        stockBalances
            .groupBy { it.batchId }
            .map { (batchId, batchBalances) ->
                val products = batchBalances
                    .groupBy { it.product?.id ?: -1 }
                    .map { (_, productBalances) ->
                        val quantities = productBalances
                            .groupBy { it.stockStatus.trim().lowercase() }
                            .mapValues { (_, balances) ->
                                balances.sumOf {
                                    it.quantity.toDoubleOrNull() ?: 0.0
                                }
                            }

                        WarehouseProductStock(
                            productName = productBalances.firstOrNull()
                                ?.product?.name ?: "Produk tidak ditemukan",
                            sku = productBalances.firstOrNull()?.product?.sku,
                            statusQuantities = quantities
                        )
                    }
                    .sortedBy { it.productName }

                WarehouseBatchGroup(batchId, products)
            }
            .sortedWith(
                compareByDescending { it.batchId ?: Int.MIN_VALUE }
            )
    }

    val availableBatches = groupedStocks.count { batch ->
        batch.products.any {
            (it.statusQuantities["available"] ?: 0.0) > 0.0
        }
    }

    GalaxyBackdrop {
        Column(Modifier.fillMaxSize()) {
            WarehousePageHeader(
                title = "Detail Gudang",
                subtitle = "Informasi lokasi penyimpanan",
                onBack = onBack
            )

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (isLoading) {
                    LinearProgressIndicator(
                        Modifier.fillMaxWidth(),
                        color = GalaxyPink,
                        trackColor = GalaxyPinkSoft
                    )
                }

                if (errorMessage.isNotBlank()) {
                    WarehouseMessageCard(
                        errorMessage,
                        true,
                        "Tutup",
                        onAction = {}
                    )
                }

                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = GalaxySurface,
                    border = BorderStroke(1.dp, GalaxyBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(Modifier.padding(19.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                WarehouseStatusBadge(warehouse.isActive)

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    warehouse.name,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GalaxyText
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    "Kode Gudang: ${warehouse.code}",
                                    fontSize = 12.sp,
                                    color = GalaxyMuted
                                )
                            }

                            Warehouse3DIllustration(
                                Modifier.size(112.dp, 100.dp)
                            )
                        }
                    }
                }

                WarehouseInfoCard {
                    Text(
                        "Informasi Gudang",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GalaxyText
                    )

                    Spacer(Modifier.height(8.dp))

                    WarehouseDetailItem("Kode Gudang", warehouse.code)
                    WarehouseDetailItem("Nama Gudang", warehouse.name)

                    WarehouseDetailItem(
                        "Alamat",
                        warehouse.address?.takeIf { it.isNotBlank() } ?: "-"
                    )

                    WarehouseDetailItem(
                        "Status",
                        if (warehouse.isActive) "Aktif" else "Nonaktif",
                        if (warehouse.isActive) GalaxyGreen else GalaxyRed
                    )
                }

                WarehouseInfoCard {
                    Text(
                        "Deskripsi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GalaxyText
                    )

                    Spacer(Modifier.height(9.dp))

                    Text(
                        warehouse.description?.takeIf { it.isNotBlank() }
                            ?: "Tidak ada deskripsi gudang.",
                        fontSize = 12.sp,
                        color = GalaxyMuted,
                        lineHeight = 20.sp
                    )
                }

                WarehouseInfoCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Stok di Gudang Ini",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GalaxyText
                        )

                        Surface(
                            color = GalaxyPinkPale,
                            shape = RoundedCornerShape(30.dp)
                        ) {
                            Text(
                                "${groupedStocks.size} batch",
                                Modifier.padding(
                                    horizontal = 11.dp,
                                    vertical = 6.dp
                                ),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GalaxyRoseDark
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "$availableBatches batch memiliki stok tersedia",
                        fontSize = 11.sp,
                        color = GalaxyMuted
                    )

                    Spacer(Modifier.height(13.dp))

                    when {
                        isLoading && groupedStocks.isEmpty() -> {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = GalaxyPink,
                                    modifier = Modifier.size(25.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        groupedStocks.isEmpty() -> {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Warehouse3DIllustration(
                                    Modifier.size(80.dp)
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Belum ada stok di gudang ini",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GalaxyText
                                )

                                Text(
                                    "Stok akan muncul setelah terdapat transaksi barang masuk.",
                                    fontSize = 10.sp,
                                    color = GalaxyMuted
                                )
                            }
                        }

                        else -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                groupedStocks.forEach { batch ->
                                    WarehouseGroupedStockCard(batch)
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                Modifier.fillMaxWidth(),
                color = GalaxySurface,
                shadowElevation = 4.dp
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(53.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GalaxyPink,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Edit Gudang",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
internal fun WarehousePageHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(GalaxyHeaderGradient)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                color = GalaxySurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, GalaxyBorder)
            ) {
                Box(
                    Modifier.size(41.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        "Kembali",
                        tint = GalaxyRoseDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = GalaxyText
                )

                Text(
                    subtitle,
                    fontSize = 10.sp,
                    color = GalaxyMuted
                )
            }

            Warehouse3DIllustration(
                Modifier.size(62.dp, 55.dp),
                compact = true
            )
        }
    }
}

@Composable
internal fun WarehouseInfoCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(23.dp),
        color = GalaxySurface,
        border = BorderStroke(1.dp, GalaxyBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            Modifier.padding(17.dp),
            content = content
        )
    }
}

@Composable
internal fun WarehouseGroupedStockCard(
    batch: WarehouseBatchGroup
) {
    Surface(
        Modifier.fillMaxWidth(),
        color = GalaxyCream,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GalaxyBorder)
    ) {
        Column(Modifier.padding(13.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(37.dp)
                            .background(
                                GalaxyHeaderGradient,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Warehouse3DIllustration(
                            Modifier.size(32.dp),
                            compact = true
                        )
                    }

                    Spacer(Modifier.width(9.dp))

                    Text(
                        batch.batchId?.let { "Batch #$it" } ?: "Batch -",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GalaxyText
                    )
                }

                Text(
                    "${batch.products.size} produk",
                    fontSize = 10.sp,
                    color = GalaxyRoseDark,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(11.dp))
            HorizontalDivider(color = GalaxyBorder)
            Spacer(Modifier.height(10.dp))

            batch.products.forEachIndexed { index, product ->
                Column {
                    Text(
                        product.productName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GalaxyText
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        "SKU: ${product.sku?.takeIf { it.isNotBlank() } ?: "-"}",
                        fontSize = 10.sp,
                        color = GalaxyMuted
                    )

                    Spacer(Modifier.height(9.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        WarehouseStatusQuantity(
                            "Menunggu QC",
                            product.statusQuantities["awaiting_qc"] ?: 0.0,
                            GalaxyWarning,
                            GalaxyWarningSoft,
                            Modifier.weight(1f)
                        )

                        WarehouseStatusQuantity(
                            "Tersedia",
                            product.statusQuantities["available"] ?: 0.0,
                            GalaxyGreen,
                            GalaxyGreenSoft,
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(7.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        WarehouseStatusQuantity(
                            "Gagal QC",
                            product.statusQuantities["failed"] ?: 0.0,
                            GalaxyRed,
                            GalaxyPinkPale,
                            Modifier.weight(1f)
                        )

                        WarehouseStatusQuantity(
                            "Inspeksi Ulang",
                            product.statusQuantities["reinspection"] ?: 0.0,
                            GalaxyBlue,
                            GalaxyBlueSoft,
                            Modifier.weight(1f)
                        )
                    }
                }

                if (index < batch.products.lastIndex) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = GalaxyBorder)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
internal fun WarehouseStatusQuantity(
    label: String,
    quantity: Double,
    color: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    val formattedQuantity = remember(quantity) {
        formatWarehouseQuantity(quantity)
    }

    Surface(
        modifier = modifier,
        color = background,
        shape = RoundedCornerShape(13.dp)
    ) {
        Column(
            Modifier.padding(
                horizontal = 9.dp,
                vertical = 10.dp
            )
        ) {
            Text(
                label,
                fontSize = 9.sp,
                color = color,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )

            Spacer(Modifier.height(5.dp))

            Text(
                formattedQuantity,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                "Pcs",
                fontSize = 9.sp,
                color = color.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
internal fun WarehouseDetailItem(
    label: String,
    value: String,
    valueColor: Color = GalaxyText
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                label,
                fontSize = 11.sp,
                color = GalaxyMuted,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(12.dp))

            Text(
                value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = valueColor,
                modifier = Modifier.weight(1.3f)
            )
        }

        HorizontalDivider(color = GalaxyBorder)
    }
}
