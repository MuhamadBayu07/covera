
package com.example.copera.ui.screens.stockadjustments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockAdjustment
import com.example.copera.data.repository.StockAdjustmentRepository

private val DetailBackgroundLight = Color(0xFFFBF7FA)
private val DetailSurfaceLight = Color(0xFFFFFEFF)
private val DetailPinkLight = Color(0xFFD49AB5)
private val DetailPinkSoftLight = Color(0xFFF5E3EC)
private val DetailRoseLight = Color(0xFF95627F)
private val DetailTextLight = Color(0xFF51434F)
private val DetailMutedLight = Color(0xFF9A8996)
private val DetailBorderLight = Color(0xFFF0E5ED)
private val DetailGreenLight = Color(0xFF548C70)
private val DetailRedLight = Color(0xFFC46F78)
private val DetailCreamLight = Color(0xFFFFF9F5)

private val DetailBackgroundDark = Color(0xFF17131C)
private val DetailSurfaceDark = Color(0xFF251E2B)
private val DetailPinkDark = Color(0xFFD9A4C2)
private val DetailPinkSoftDark = Color(0xFF3B2A3C)
private val DetailRoseDark = Color(0xFFE0B2CC)
private val DetailTextDark = Color(0xFFF3EAF2)
private val DetailMutedDark = Color(0xFFB9A9B8)
private val DetailBorderDark = Color(0xFF403344)
private val DetailGreenDark = Color(0xFF91C9A8)
private val DetailRedDark = Color(0xFFE59AA3)
private val DetailCreamDark = Color(0xFF302631)

@Composable
fun StockAdjustmentDetailScreen(
    transactionId: Int,
    onBack: () -> Unit
) {
    // Mengikuti tema aplikasi, termasuk pilihan Light/Dark dari pengaturan COPERA.
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val detailBackground =
        if (isDark) DetailBackgroundDark else DetailBackgroundLight
    val detailSurface =
        if (isDark) DetailSurfaceDark else DetailSurfaceLight
    val detailPink =
        if (isDark) DetailPinkDark else DetailPinkLight
    val detailPinkSoft =
        if (isDark) DetailPinkSoftDark else DetailPinkSoftLight
    val detailRose =
        if (isDark) DetailRoseDark else DetailRoseLight
    val detailText =
        if (isDark) DetailTextDark else DetailTextLight
    val detailMuted =
        if (isDark) DetailMutedDark else DetailMutedLight
    val detailBorder =
        if (isDark) DetailBorderDark else DetailBorderLight
    val detailGreen =
        if (isDark) DetailGreenDark else DetailGreenLight
    val detailRed =
        if (isDark) DetailRedDark else DetailRedLight
    val detailCream =
        if (isDark) DetailCreamDark else DetailCreamLight

    val repository = remember { StockAdjustmentRepository() }

    var transaction by remember {
        mutableStateOf<StockAdjustment?>(null)
    }
    var isLoading by remember {
        mutableStateOf(true)
    }
    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }
    var refreshKey by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(transactionId, refreshKey) {
        isLoading = true
        errorMessage = null
        transaction = null

        repository.getStockAdjustmentDetail(transactionId)
            .onSuccess {
                transaction = it
            }
            .onFailure {
                errorMessage = it.message
                    ?: "Gagal mengambil detail penyesuaian stok."
            }

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(detailBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(detailSurface)
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .background(detailPinkSoft, CircleShape)
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = detailRose
                )
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    "Detail Penyesuaian",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = detailText
                )
                Text(
                    "Informasi transaksi stok",
                    fontSize = 11.sp,
                    color = detailMuted
                )
            }
        }

        when {
            isLoading -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = detailPink)
                }
            }

            errorMessage != null -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        errorMessage.orEmpty(),
                        color = detailRed,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { refreshKey++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = detailPink
                        )
                    ) {
                        Text(
                            "Coba Lagi",
                            color = Color.White
                        )
                    }
                }
            }

            transaction != null -> {
                val data = transaction!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = detailSurface
                        ),
                        border = BorderStroke(1.dp, detailBorder)
                    ) {
                        Column(
                            Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "STOCK ADJUSTMENT",
                                    color = detailRose,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(
                                            detailPinkSoft,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(
                                            horizontal = 10.dp,
                                            vertical = 7.dp
                                        )
                                )

                                Text(
                                    "#${data.id}",
                                    color = detailMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Text(
                                data.transaction_number,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = detailText
                            )

                            HorizontalDivider(color = detailBorder)

                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        Icons.Outlined.CalendarMonth,
                                        null,
                                        tint = detailRose
                                    )
                                },
                                label = "Tanggal transaksi",
                                value = data.transaction_date
                                    .replace("T", " ")
                                    .take(16),
                                detailPinkSoft = detailPinkSoft,
                                detailMuted = detailMuted,
                                detailText = detailText
                            )

                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        Icons.Outlined.Person,
                                        null,
                                        tint = detailRose
                                    )
                                },
                                label = "Dibuat oleh",
                                value = data.user?.name ?: "-",
                                detailPinkSoft = detailPinkSoft,
                                detailMuted = detailMuted,
                                detailText = detailText
                            )

                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        Icons.Outlined.Inventory2,
                                        null,
                                        tint = detailRose
                                    )
                                },
                                label = "Jumlah item",
                                value = "${data.details.size} item",
                                detailPinkSoft = detailPinkSoft,
                                detailMuted = detailMuted,
                                detailText = detailText
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            "Rincian Penyesuaian",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = detailText
                        )
                        Text(
                            "Perbandingan jumlah stok sistem dan fisik",
                            fontSize = 11.sp,
                            color = detailMuted
                        )
                    }

                    data.details.forEachIndexed { index, item ->
                        val difference = item.difference_quantity

                        val differenceColor = when {
                            difference > 0 -> detailGreen
                            difference < 0 -> detailRed
                            else -> detailMuted
                        }

                        val differenceLabel = when {
                            difference > 0 -> "Stok bertambah"
                            difference < 0 -> "Stok berkurang"
                            else -> "Tidak ada perubahan"
                        }

                        val unit = item.unit?.symbol
                            ?: item.unit?.name.orEmpty()

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = detailSurface
                            ),
                            border = BorderStroke(1.dp, detailBorder)
                        ) {
                            Column(
                                Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "ITEM ${index + 1}",
                                        color = detailRose,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        differenceLabel,
                                        color = differenceColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    item.product?.name
                                        ?: "Produk #${item.product_id}",
                                    color = detailText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "SKU: ${item.product?.sku ?: "-"}",
                                    color = detailMuted,
                                    fontSize = 11.sp
                                )

                                HorizontalDivider(color = detailBorder)

                                DetailValueRow(
                                    "Gudang",
                                    item.warehouse?.name ?: "-",
                                    detailMuted,
                                    detailText
                                )

                                DetailValueRow(
                                    "Batch",
                                    item.batch?.batch_number
                                        ?: item.batch?.batch_code
                                        ?: "-",
                                    detailMuted,
                                    detailText
                                )

                                DetailValueRow(
                                    "Jumlah sistem",
                                    "${item.system_quantity} $unit",
                                    detailMuted,
                                    detailText
                                )

                                DetailValueRow(
                                    "Jumlah fisik",
                                    "${item.physical_quantity} $unit",
                                    detailMuted,
                                    detailText
                                )

                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            when {
                                                difference > 0 ->
                                                    if (isDark) Color(0xFF263D32)
                                                    else Color(0xFFEAF3ED)

                                                difference < 0 ->
                                                    if (isDark) Color(0xFF422B33)
                                                    else Color(0xFFFAECEE)

                                                else -> detailBackground
                                            },
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(13.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Selisih stok",
                                        fontSize = 12.sp,
                                        color = detailText,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(
                                        "${if (difference > 0) "+" else ""}$difference $unit",
                                        fontSize = 14.sp,
                                        color = differenceColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = detailCream
                        ),
                        border = BorderStroke(1.dp, detailBorder)
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                "Alasan Penyesuaian",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = detailText
                            )

                            Text(
                                data.reason,
                                fontSize = 13.sp,
                                color = detailMuted
                            )

                            if (!data.description.isNullOrBlank()) {
                                HorizontalDivider(color = detailBorder)

                                Text(
                                    "Keterangan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = detailText
                                )

                                Text(
                                    data.description,
                                    fontSize = 13.sp,
                                    color = detailMuted
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    detailPinkSoft: Color,
    detailMuted: Color,
    detailText: Color
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .background(
                    detailPinkSoft,
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Spacer(Modifier.width(11.dp))

        Column(Modifier.weight(1f)) {
            Text(
                label,
                fontSize = 10.sp,
                color = detailMuted
            )
            Text(
                value,
                fontSize = 12.sp,
                color = detailText,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DetailValueRow(
    label: String,
    value: String,
    detailMuted: Color,
    detailText: Color
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 11.sp,
            color = detailMuted
        )

        Text(
            value,
            fontSize = 11.sp,
            color = detailText,
            fontWeight = FontWeight.SemiBold
        )
    }
}
