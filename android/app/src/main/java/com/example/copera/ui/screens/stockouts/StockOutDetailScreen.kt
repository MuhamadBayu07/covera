
package com.example.copera.ui.screens.stockouts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockOutData
import com.example.copera.data.repository.StockOutRepository
import java.math.BigDecimal

// =====================================================
// FORMAT QUANTITY
// =====================================================

private fun formatStockOutDetailQuantity(value: Any?): String {
    if (value == null) return "0"

    val number = when (value) {
        is BigDecimal -> value
        is Number -> value.toString().toBigDecimalOrNull()
        is String -> value.toBigDecimalOrNull()
        else -> null
    } ?: return value.toString()

    return number.stripTrailingZeros().toPlainString()
}

// =====================================================
// COPERA - GALAXY PASTEL DETAIL THEME
// LIGHT & DARK MODE
// =====================================================

private val DetailBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background

private val DetailSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

private val DetailPink: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

private val DetailPinkSoft: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

private val DetailPinkPale: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

private val DetailRose: Color
    @Composable get() = MaterialTheme.colorScheme.primary

private val DetailPeach: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

private val DetailPeachDark: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

private val DetailLavender: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

private val DetailLavenderDark: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

private val DetailCream: Color
    @Composable get() = MaterialTheme.colorScheme.surface

private val DetailText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

private val DetailMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

private val DetailBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outline

private val DetailRed: Color
    @Composable get() = MaterialTheme.colorScheme.error

@Composable
private fun detailHeroBrush(): Brush {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background == Color(0xFF211B25)

    return Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color(0xFF493441),
                Color(0xFF403347),
                Color(0xFF493B40),
                Color(0xFF393044)
            )
        } else {
            listOf(
                Color(0xFFDDAFC7),
                Color(0xFFB99ABF),
                Color(0xFFE9C5B9),
                Color(0xFFD7BEDF)
            )
        },
        start = Offset.Zero,
        end = Offset(1000f, 700f)
    )
}

@Composable
private fun detailCardBrush(): Brush {
    val colors = MaterialTheme.colorScheme

    return Brush.linearGradient(
        colors = listOf(
            colors.surfaceVariant,
            colors.surface,
            colors.tertiary.copy(alpha = 0.18f)
        ),
        start = Offset.Zero,
        end = Offset(850f, 500f)
    )
}

@Composable
private fun detailButtonBrush(): Brush {
    val colors = MaterialTheme.colorScheme

    return Brush.linearGradient(
        colors = listOf(
            colors.primary,
            colors.secondary,
            colors.tertiary
        )
    )
}

// =====================================================
// MAIN DETAIL SCREEN
// =====================================================

@Composable
fun StockOutDetailScreen(
    transactionId: Int,
    onBack: () -> Unit
) {
    val repository = remember { StockOutRepository() }
    val colors = MaterialTheme.colorScheme

    var transaction by remember {
        mutableStateOf<StockOutData?>(null)
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(transactionId, reloadKey) {
        isLoading = true
        errorMessage = null
        transaction = null

        repository.getStockOutDetail(transactionId)
            .onSuccess {
                transaction = it
            }
            .onFailure {
                errorMessage = it.message
                    ?: "Gagal mengambil detail barang keluar."
            }

        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        DetailGalaxyBackground(
            modifier = Modifier.matchParentSize()
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = colors.surface,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(43.dp)
                            .background(
                                detailCardBrush(),
                                CircleShape
                            )
                    ) {
                        BackArrowIcon()
                    }

                    Spacer(Modifier.width(13.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Detail Barang Keluar",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DetailText
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            "Informasi transaksi inventaris",
                            fontSize = 11.sp,
                            color = DetailMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                DetailPinkPale,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CoperaGlyph(
                            kind = "out",
                            modifier = Modifier.size(25.dp),
                            primary = DetailRose,
                            secondary = DetailPink
                        )
                    }
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = DetailRose,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp)
                            )

                            Spacer(Modifier.height(13.dp))

                            Text(
                                "Memuat detail transaksi...",
                                fontSize = 12.sp,
                                color = DetailMuted
                            )
                        }
                    }
                }

                errorMessage != null -> {
                    DetailErrorState(
                        message = errorMessage ?: "Terjadi kesalahan.",
                        onRetry = { reloadKey++ }
                    )
                }

                transaction != null -> {
                    val data = transaction!!

                    val typeLabel = when (data.type) {
                        "sale" -> "Penjualan"
                        "internal_use" -> "Penggunaan Internal"
                        "supplier_return" -> "Retur Pemasok"
                        "adjustment" -> "Penyesuaian"
                        else -> data.type ?: "Barang Keluar"
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = 17.dp,
                            vertical = 17.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(17.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        detailHeroBrush(),
                                        RoundedCornerShape(25.dp)
                                    )
                            ) {
                                DetailHeroDecoration(
                                    modifier = Modifier.matchParentSize()
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .background(
                                                        Color.White.copy(alpha = 0.9f),
                                                        CircleShape
                                                    )
                                            )

                                            Spacer(Modifier.width(7.dp))

                                            Text(
                                                "TRANSAKSI KELUAR",
                                                color = Color.White.copy(alpha = 0.9f),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.3.sp
                                            )
                                        }

                                        Spacer(Modifier.height(12.dp))

                                        Text(
                                            data.transaction_number
                                                ?: "Transaksi #${data.id}",
                                            color = Color.White,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(Modifier.height(12.dp))

                                        Surface(
                                            color = Color.White.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(50.dp)
                                        ) {
                                            Text(
                                                typeLabel,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 7.dp
                                                )
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(7.dp))

                                    CoperaGlyph(
                                        kind = "out",
                                        modifier = Modifier.size(91.dp),
                                        primary = Color.White,
                                        secondary = Color(0xFFFFE6D9)
                                    )
                                }
                            }
                        }

                        item {
                            SectionTitle(
                                title = "Informasi Transaksi",
                                subtitle = "Detail pencatatan barang keluar",
                                kind = "info"
                            )

                            DetailInfoCard {
                                InfoRow(
                                    "Tanggal Transaksi",
                                    data.transaction_date
                                        ?.replace("T", " ")
                                        ?.take(16) ?: "-",
                                    "calendar",
                                    DetailPink,
                                    DetailPinkSoft
                                )

                                InfoRow(
                                    "Petugas",
                                    data.user?.name ?: "-",
                                    "person",
                                    DetailLavenderDark,
                                    DetailPinkPale
                                )

                                InfoRow(
                                    "Alasan",
                                    data.reason?.takeIf { it.isNotBlank() } ?: "-",
                                    "note",
                                    DetailPeachDark,
                                    DetailPinkSoft
                                )

                                InfoRow(
                                    "Keterangan",
                                    data.description?.takeIf { it.isNotBlank() } ?: "-",
                                    "description",
                                    DetailRose,
                                    DetailPinkPale
                                )

                                InfoRow(
                                    "Jenis Barang",
                                    "${data.details.size} item",
                                    "layers",
                                    DetailLavenderDark,
                                    DetailPinkSoft,
                                    showDivider = false
                                )
                            }
                        }

                        item {
                            SectionTitle(
                                title = "Daftar Barang Keluar",
                                subtitle = "${data.details.size} jenis barang dalam transaksi",
                                kind = "products"
                            )
                        }

                        items(data.details) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(21.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = DetailSurface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 1.dp
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    DetailBorder.copy(alpha = 0.8f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(15.dp),
                                    verticalArrangement = Arrangement.spacedBy(13.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(49.dp)
                                                .background(
                                                    detailCardBrush(),
                                                    RoundedCornerShape(16.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CoperaGlyph(
                                                kind = "product",
                                                modifier = Modifier.size(33.dp),
                                                primary = DetailRose,
                                                secondary = DetailPeach
                                            )
                                        }

                                        Spacer(Modifier.width(12.dp))

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                item.product?.name
                                                    ?: "Produk #${item.product_id}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DetailText
                                            )

                                            Spacer(Modifier.height(4.dp))

                                            Text(
                                                "SKU: ${item.product?.sku ?: "-"}",
                                                fontSize = 10.sp,
                                                color = DetailMuted
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    DetailPinkPale,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .padding(
                                                    horizontal = 9.dp,
                                                    vertical = 6.dp
                                                )
                                        ) {
                                            Text(
                                                "ITEM",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.7.sp,
                                                color = DetailRose
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = DetailBorder)

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                detailCardBrush(),
                                                RoundedCornerShape(15.dp)
                                            )
                                            .padding(
                                                horizontal = 13.dp,
                                                vertical = 13.dp
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(35.dp)
                                                .background(
                                                    colors.surface.copy(alpha = 0.75f),
                                                    RoundedCornerShape(11.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CoperaGlyph(
                                                kind = "out",
                                                modifier = Modifier.size(23.dp),
                                                primary = DetailRose,
                                                secondary = DetailPeach
                                            )
                                        }

                                        Spacer(Modifier.width(10.dp))

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                "Jumlah Keluar",
                                                color = DetailMuted,
                                                fontSize = 10.sp
                                            )

                                            Spacer(Modifier.height(3.dp))

                                            Text(
                                                "${formatStockOutDetailQuantity(item.quantity)} ${item.unit?.symbol ?: item.unit?.name ?: ""}",
                                                color = DetailRose,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    InfoRow(
                                        "Satuan Dasar",
                                        formatStockOutDetailQuantity(item.base_quantity),
                                        "layers",
                                        DetailLavenderDark,
                                        DetailPinkSoft
                                    )

                                    InfoRow(
                                        "Gudang Asal",
                                        item.warehouse?.name ?: "-",
                                        "warehouse",
                                        DetailPeachDark,
                                        DetailPinkPale
                                    )

                                    InfoRow(
                                        "Nomor Batch",
                                        item.batch?.batch_number
                                            ?: item.batch?.batch_code ?: "-",
                                        "tag",
                                        DetailRose,
                                        DetailPinkSoft,
                                        showDivider = false
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

// =====================================================
// GALAXY BACKGROUND
// =====================================================

@Composable
private fun DetailGalaxyBackground(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background == Color(0xFF211B25)

    val backgroundColors = if (isDark) {
        listOf(
            Color(0xFF211B25),
            Color(0xFF2A202D),
            Color(0xFF302633),
            Color(0xFF261F2C)
        )
    } else {
        listOf(
            Color(0xFFFFF9F7),
            Color(0xFFF7EFF7),
            Color(0xFFFFF4EF),
            Color(0xFFF5EFF8)
        )
    }

    val glowColor = if (isDark) {
        Color(0xFF9A719B)
    } else {
        Color(0xFFE9D4EA)
    }

    val secondaryGlow = if (isDark) {
        Color(0xFF895E78)
    } else {
        Color(0xFFF2D5D9)
    }

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = backgroundColors,
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowColor.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.05f, size.height * 0.16f),
                radius = size.width * 0.75f
            ),
            radius = size.width * 0.75f,
            center = Offset(size.width * 0.05f, size.height * 0.16f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryGlow.copy(alpha = 0.13f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.95f, size.height * 0.52f),
                radius = size.width * 0.68f
            ),
            radius = size.width * 0.68f,
            center = Offset(size.width * 0.95f, size.height * 0.52f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowColor.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.3f, size.height * 0.94f),
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = Offset(size.width * 0.3f, size.height * 0.94f)
        )
    }
}

// =====================================================
// HERO DECORATION
// =====================================================

@Composable
private fun DetailHeroDecoration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = w * 0.30f,
            center = Offset(w * 0.90f, h * 0.10f)
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = w * 0.22f,
            center = Offset(w * 0.82f, h * 0.95f)
        )

        val stars = listOf(
            Offset(w * 0.78f, h * 0.18f),
            Offset(w * 0.94f, h * 0.43f),
            Offset(w * 0.69f, h * 0.78f),
            Offset(w * 0.56f, h * 0.12f)
        )

        stars.forEachIndexed { index, point ->
            val radius = if (index % 2 == 0) 2.5f else 1.5f

            drawCircle(
                Color.White.copy(alpha = 0.75f),
                radius,
                point
            )

            if (index % 2 == 0) {
                drawLine(
                    Color.White.copy(alpha = 0.7f),
                    Offset(point.x - 5f, point.y),
                    Offset(point.x + 5f, point.y),
                    1.2f
                )

                drawLine(
                    Color.White.copy(alpha = 0.7f),
                    Offset(point.x, point.y - 5f),
                    Offset(point.x, point.y + 5f),
                    1.2f
                )
            }
        }
    }
}

// =====================================================
// ERROR STATE
// =====================================================

@Composable
private fun DetailErrorState(
    message: String,
    onRetry: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .background(
                    detailCardBrush(),
                    RoundedCornerShape(27.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            CoperaGlyph(
                kind = "error",
                modifier = Modifier.size(58.dp),
                primary = DetailRose,
                secondary = DetailPeach
            )
        }

        Spacer(Modifier.height(19.dp))

        Text(
            "Detail Belum Tersedia",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DetailText
        )

        Spacer(Modifier.height(7.dp))

        Text(
            message,
            fontSize = 12.sp,
            color = DetailMuted,
            lineHeight = 18.sp
        )

        Spacer(Modifier.height(19.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = colors.onPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    detailButtonBrush(),
                    RoundedCornerShape(14.dp)
                ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp
            )
        ) {
            Text(
                "Coba Lagi",
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }
}

// =====================================================
// SECTION TITLE
// =====================================================

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String,
    kind: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(39.dp)
                .background(
                    detailCardBrush(),
                    RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            CoperaGlyph(
                kind = kind,
                modifier = Modifier.size(25.dp),
                primary = DetailRose,
                secondary = DetailPeach
            )
        }

        Spacer(Modifier.width(11.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                title,
                color = DetailText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                subtitle,
                color = DetailMuted,
                fontSize = 10.sp
            )
        }
    }
}

// =====================================================
// DETAIL INFO CARD
// =====================================================

@Composable
private fun DetailInfoCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = DetailSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            DetailBorder.copy(alpha = 0.8f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            content = content
        )
    }
}

// =====================================================
// INFORMATION ROW
// =====================================================

@Composable
private fun InfoRow(
    label: String,
    value: String,
    kind: String,
    iconColor: Color,
    iconBackground: Color,
    showDivider: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(39.dp)
                .background(
                    iconBackground,
                    RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            CoperaGlyph(
                kind = kind,
                modifier = Modifier.size(25.dp),
                primary = iconColor,
                secondary = iconColor.copy(alpha = 0.45f)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                label,
                fontSize = 10.sp,
                color = DetailMuted
            )

            Spacer(Modifier.height(3.dp))

            Text(
                value,
                fontSize = 12.sp,
                color = DetailText,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        iconColor.copy(alpha = 0.45f),
                        CircleShape
                    )
            )
        }
    }
}

// =====================================================
// BACK ICON
// =====================================================

@Composable
private fun BackArrowIcon() {
    val color = MaterialTheme.colorScheme.primary

    Canvas(Modifier.size(23.dp)) {
        val s = size.width / 24f

        drawLine(
            color,
            Offset(19f * s, 12f * s),
            Offset(5f * s, 12f * s),
            strokeWidth = 2.5f * s
        )

        drawLine(
            color,
            Offset(5f * s, 12f * s),
            Offset(12f * s, 5f * s),
            strokeWidth = 2.5f * s
        )

        drawLine(
            color,
            Offset(5f * s, 12f * s),
            Offset(12f * s, 19f * s),
            strokeWidth = 2.5f * s
        )

        drawCircle(
            color.copy(alpha = 0.12f),
            radius = 3f * s,
            center = Offset(5f * s, 12f * s)
        )
    }
}

// =====================================================
// COPERA ILLUSTRATION ICONS
// =====================================================

@Composable
private fun CoperaGlyph(
    kind: String,
    modifier: Modifier = Modifier,
    primary: Color,
    secondary: Color
) {
    Canvas(modifier) {
        val scale = minOf(size.width, size.height) / 48f
        val left = (size.width - 48f * scale) / 2f
        val top = (size.height - 48f * scale) / 2f

        withTransform({
            translate(left, top)
            scale(scale, scale, Offset.Zero)
        }) {
            val outline = primary.copy(alpha = 0.85f)
            val thinStroke = Stroke(width = 2f)
            val stroke = Stroke(width = 2.7f)

            when (kind) {
                "out", "box", "product" -> {
                    drawOval(
                        color = primary.copy(alpha = 0.13f),
                        topLeft = Offset(7f, 37f),
                        size = Size(34f, 7f)
                    )

                    val topFace = Path().apply {
                        moveTo(24f, 5f)
                        lineTo(43f, 15f)
                        lineTo(24f, 25f)
                        lineTo(5f, 15f)
                        close()
                    }

                    val leftFace = Path().apply {
                        moveTo(5f, 15f)
                        lineTo(24f, 25f)
                        lineTo(24f, 43f)
                        lineTo(5f, 33f)
                        close()
                    }

                    val rightFace = Path().apply {
                        moveTo(43f, 15f)
                        lineTo(24f, 25f)
                        lineTo(24f, 43f)
                        lineTo(43f, 33f)
                        close()
                    }

                    drawPath(
                        topFace,
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.95f), secondary),
                            Offset(8f, 5f),
                            Offset(40f, 26f)
                        )
                    )

                    drawPath(
                        leftFace,
                        Brush.linearGradient(
                            listOf(primary, primary.copy(alpha = 0.75f)),
                            Offset(5f, 15f),
                            Offset(24f, 43f)
                        )
                    )

                    drawPath(
                        rightFace,
                        Brush.linearGradient(
                            listOf(secondary, primary.copy(alpha = 0.65f)),
                            Offset(24f, 20f),
                            Offset(43f, 43f)
                        )
                    )

                    drawPath(topFace, outline, style = thinStroke)
                    drawPath(leftFace, outline, style = thinStroke)
                    drawPath(rightFace, outline, style = thinStroke)

                    drawPath(
                        Path().apply {
                            moveTo(20f, 7f)
                            lineTo(27f, 11f)
                            lineTo(27f, 23f)
                            lineTo(20f, 19f)
                            close()
                        },
                        Color.White.copy(alpha = 0.55f)
                    )

                    drawLine(
                        Color.White.copy(alpha = 0.85f),
                        Offset(24f, 25f),
                        Offset(24f, 43f),
                        2f
                    )

                    if (kind == "out") {
                        drawRoundRect(
                            Color.White.copy(alpha = 0.95f),
                            Offset(29f, 25f),
                            Size(9f, 6f),
                            androidx.compose.ui.geometry.CornerRadius(1.5f)
                        )

                        drawLine(
                            primary.copy(alpha = 0.65f),
                            Offset(31f, 28f),
                            Offset(36f, 28f),
                            1f
                        )

                        drawCircle(Color.White, 2f, Offset(39f, 7f))
                    }

                    if (kind == "product") {
                        drawRoundRect(
                            Color.White.copy(alpha = 0.95f),
                            Offset(27f, 27f),
                            Size(10f, 7f),
                            androidx.compose.ui.geometry.CornerRadius(2f)
                        )

                        drawLine(
                            primary,
                            Offset(29f, 30f),
                            Offset(35f, 30f),
                            1f
                        )
                    }
                }

                "calendar" -> {
                    drawRoundRect(
                        primary.copy(alpha = 0.15f),
                        Offset(5f, 8f),
                        Size(38f, 36f),
                        androidx.compose.ui.geometry.CornerRadius(8f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(secondary, primary)),
                        Offset(7f, 7f),
                        Size(34f, 35f),
                        androidx.compose.ui.geometry.CornerRadius(7f)
                    )

                    drawRoundRect(
                        Color.White.copy(alpha = 0.95f),
                        Offset(10f, 18f),
                        Size(28f, 20f),
                        androidx.compose.ui.geometry.CornerRadius(3f)
                    )

                    drawLine(Color.White, Offset(15f, 4f), Offset(15f, 13f), 3f)
                    drawLine(Color.White, Offset(33f, 4f), Offset(33f, 13f), 3f)

                    listOf(16f, 24f, 32f).forEach { x ->
                        drawCircle(primary, 1.7f, Offset(x, 25f))
                        drawCircle(secondary, 1.7f, Offset(x, 33f))
                    }
                }

                "person" -> {
                    drawCircle(
                        primary.copy(alpha = 0.13f),
                        20f,
                        Offset(24f, 25f)
                    )

                    drawCircle(
                        Brush.linearGradient(listOf(Color.White, secondary)),
                        10f,
                        Offset(24f, 15f)
                    )

                    drawCircle(
                        outline,
                        10f,
                        Offset(24f, 15f),
                        style = thinStroke
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(secondary, primary)),
                        Offset(8f, 27f),
                        Size(32f, 17f),
                        androidx.compose.ui.geometry.CornerRadius(9f)
                    )

                    drawArc(
                        color = Color.White.copy(alpha = 0.8f),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(12f, 30f),
                        size = Size(24f, 11f),
                        style = Stroke(1.5f)
                    )
                }

                "warehouse" -> {
                    val roof = Path().apply {
                        moveTo(4f, 20f)
                        lineTo(24f, 5f)
                        lineTo(44f, 20f)
                        close()
                    }

                    drawPath(roof, Brush.linearGradient(listOf(secondary, primary)))
                    drawPath(roof, outline, style = stroke)

                    drawRoundRect(
                        Brush.linearGradient(listOf(Color.White, secondary)),
                        Offset(8f, 20f),
                        Size(32f, 24f),
                        androidx.compose.ui.geometry.CornerRadius(3f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(primary, secondary)),
                        Offset(17f, 27f),
                        Size(14f, 17f),
                        androidx.compose.ui.geometry.CornerRadius(3f)
                    )

                    drawLine(Color.White, Offset(24f, 29f), Offset(24f, 42f), 1.5f)
                    drawCircle(Color.White, 1.4f, Offset(27f, 35f))
                    drawLine(primary, Offset(11f, 25f), Offset(15f, 25f), 2f)
                    drawLine(primary, Offset(33f, 25f), Offset(37f, 25f), 2f)
                }

                "note", "description" -> {
                    drawRoundRect(
                        primary.copy(alpha = 0.13f),
                        Offset(7f, 5f),
                        Size(34f, 40f),
                        androidx.compose.ui.geometry.CornerRadius(7f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(
                            listOf(Color.White, secondary.copy(alpha = 0.75f))
                        ),
                        Offset(9f, 4f),
                        Size(30f, 39f),
                        androidx.compose.ui.geometry.CornerRadius(6f)
                    )

                    drawRoundRect(
                        outline,
                        Offset(9f, 4f),
                        Size(30f, 39f),
                        androidx.compose.ui.geometry.CornerRadius(6f),
                        style = thinStroke
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(primary, secondary)),
                        Offset(9f, 4f),
                        Size(30f, 8f),
                        androidx.compose.ui.geometry.CornerRadius(4f)
                    )

                    listOf(19f, 25f, 31f).forEach { y ->
                        drawRoundRect(
                            primary.copy(alpha = 0.65f),
                            Offset(15f, y),
                            Size(if (y == 31f) 12f else 18f, 2f),
                            androidx.compose.ui.geometry.CornerRadius(2f)
                        )
                    }
                }

                "layers" -> {
                    val first = Path().apply {
                        moveTo(24f, 5f)
                        lineTo(43f, 15f)
                        lineTo(24f, 25f)
                        lineTo(5f, 15f)
                        close()
                    }

                    drawPath(
                        first,
                        Brush.linearGradient(listOf(Color.White, secondary))
                    )
                    drawPath(first, outline, style = thinStroke)

                    drawLine(primary, Offset(5f, 23f), Offset(24f, 33f), 3f)
                    drawLine(primary, Offset(24f, 33f), Offset(43f, 23f), 3f)
                    drawLine(secondary, Offset(5f, 31f), Offset(24f, 41f), 3f)
                    drawLine(secondary, Offset(24f, 41f), Offset(43f, 31f), 3f)
                }

                "tag" -> {
                    val tag = Path().apply {
                        moveTo(5f, 11f)
                        lineTo(26f, 11f)
                        lineTo(43f, 28f)
                        lineTo(27f, 43f)
                        lineTo(5f, 43f)
                        close()
                    }

                    drawPath(tag, Brush.linearGradient(listOf(Color.White, secondary)))
                    drawPath(tag, outline, style = stroke)
                    drawCircle(primary, 3.2f, Offset(14f, 20f))
                    drawCircle(Color.White, 1.4f, Offset(14f, 20f))
                    drawLine(
                        Color.White.copy(alpha = 0.8f),
                        Offset(23f, 25f),
                        Offset(33f, 35f),
                        1.5f
                    )
                }

                "info" -> {
                    drawCircle(
                        primary.copy(alpha = 0.12f),
                        21f,
                        Offset(24f, 24f)
                    )

                    drawCircle(
                        Brush.linearGradient(listOf(Color.White, secondary)),
                        17f,
                        Offset(24f, 24f)
                    )

                    drawCircle(
                        outline,
                        17f,
                        Offset(24f, 24f),
                        style = stroke
                    )

                    drawCircle(primary, 2.2f, Offset(24f, 15f))

                    drawRoundRect(
                        primary,
                        Offset(22f, 20f),
                        Size(4f, 14f),
                        androidx.compose.ui.geometry.CornerRadius(2f)
                    )
                }

                "products" -> {
                    drawRoundRect(
                        primary.copy(alpha = 0.12f),
                        Offset(4f, 5f),
                        Size(40f, 39f),
                        androidx.compose.ui.geometry.CornerRadius(8f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(Color.White, secondary)),
                        Offset(6f, 7f),
                        Size(16f, 15f),
                        androidx.compose.ui.geometry.CornerRadius(4f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(secondary, primary)),
                        Offset(26f, 7f),
                        Size(16f, 15f),
                        androidx.compose.ui.geometry.CornerRadius(4f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(primary, secondary)),
                        Offset(6f, 26f),
                        Size(16f, 15f),
                        androidx.compose.ui.geometry.CornerRadius(4f)
                    )

                    drawRoundRect(
                        Brush.linearGradient(listOf(Color.White, secondary)),
                        Offset(26f, 26f),
                        Size(16f, 15f),
                        androidx.compose.ui.geometry.CornerRadius(4f)
                    )

                    drawCircle(Color.White.copy(alpha = 0.9f), 1.5f, Offset(14f, 14f))
                    drawCircle(Color.White.copy(alpha = 0.9f), 1.5f, Offset(34f, 14f))
                }

                "error" -> {
                    drawCircle(
                        primary.copy(alpha = 0.12f),
                        20f,
                        Offset(24f, 24f)
                    )

                    drawCircle(
                        Brush.linearGradient(listOf(Color.White, secondary)),
                        17f,
                        Offset(24f, 24f)
                    )

                    drawCircle(
                        outline,
                        17f,
                        Offset(24f, 24f),
                        style = stroke
                    )

                    drawLine(primary, Offset(24f, 14f), Offset(24f, 27f), 3.5f)
                    drawCircle(primary, 2f, Offset(24f, 33f))
                }
            }
        }
    }
}
