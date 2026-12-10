
package com.example.copera.ui.screens.stockins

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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockInData
import com.example.copera.data.repository.StockInRepository
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun StockInDetailScreen(
    transactionId: Int,
    onBack: () -> Unit
) {
    val repository = remember { StockInRepository() }
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    // Banner colors adapt to the active theme.
    val bannerBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF493441),
                Color(0xFF382B3B),
                Color(0xFF302633)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                colors.primary,
                colors.secondary,
                colors.tertiary
            )
        )
    }

    val bannerTextColor = if (isDark) {
        colors.onSurface
    } else {
        colors.onPrimary
    }

    val bannerIllustrationPrimary = if (isDark) {
        Color(0xFFD9A9C3)
    } else {
        colors.onPrimary
    }

    val bannerIllustrationSecondary = if (isDark) {
        Color(0xFF80647B)
    } else {
        colors.surfaceVariant
    }

    var transaction by remember { mutableStateOf<StockInData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(transactionId, reloadKey) {
        isLoading = true
        errorMessage = null
        transaction = null

        repository.getStockInDetail(transactionId)
            .onSuccess { transaction = it }
            .onFailure {
                errorMessage = it.message
                    ?: "Gagal mengambil detail barang masuk."
            }

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {

        // =====================================================
        // HEADER
        // =====================================================

        Surface(
            color = colors.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            colors.surfaceVariant,
                            CircleShape
                        )
                ) {
                    InBackArrow()
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "Detail Barang Masuk",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Text(
                        "Informasi penerimaan inventaris",
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        // =====================================================
        // CONTENT
        // =====================================================

        when {
            isLoading -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.primary
                    )
                }
            }

            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    InGlyph(
                        "box",
                        Modifier.size(64.dp),
                        colors.primary,
                        colors.tertiary
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        errorMessage ?: "Terjadi kesalahan.",
                        color = colors.onSurface,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { reloadKey++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }

            transaction != null -> {
                val data = transaction!!

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // =====================================================
                    // TRANSACTION BANNER
                    // =====================================================

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = bannerBrush,
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    Modifier.weight(1f)
                                ) {
                                    Text(
                                        "TRANSAKSI MASUK",
                                        color = bannerTextColor.copy(alpha = 0.75f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        data.transactionNumber
                                            ?: "Transaksi #${data.id}",
                                        color = bannerTextColor,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    Surface(
                                        color = bannerTextColor.copy(
                                            alpha = if (isDark) 0.12f else 0.22f
                                        ),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            "Barang Masuk",
                                            color = bannerTextColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 7.dp
                                            )
                                        )
                                    }
                                }

                                InGlyph(
                                    "in",
                                    Modifier.size(86.dp),
                                    bannerIllustrationPrimary,
                                    bannerIllustrationSecondary
                                )
                            }
                        }
                    }

                    // =====================================================
                    // TRANSACTION INFORMATION
                    // =====================================================

                    item {
                        InSectionTitle(
                            "Informasi Transaksi",
                            "Ringkasan penerimaan barang"
                        )

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.surface
                            ),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                InInfoRow(
                                    "Tanggal Transaksi",
                                    formatStockInDate(data.transactionDate),
                                    "calendar",
                                    colors.primary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Nama Pemasok",
                                    data.supplierName
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Tidak dicantumkan",
                                    "person",
                                    colors.tertiary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Keterangan",
                                    data.description
                                        ?.takeIf { it.isNotBlank() } ?: "-",
                                    "note",
                                    colors.secondary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Jenis Barang",
                                    "${data.details.size} item",
                                    "layers",
                                    colors.primary,
                                    colors.surfaceVariant
                                )
                            }
                        }
                    }

                    // =====================================================
                    // PRODUCT LIST TITLE
                    // =====================================================

                    item {
                        InSectionTitle(
                            "Daftar Barang Diterima",
                            "${data.details.size} jenis barang dalam transaksi"
                        )
                    }

                    // =====================================================
                    // PRODUCT DETAILS
                    // =====================================================

                    items(data.details) { item ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.surface
                            ),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(
                                                colors.surfaceVariant,
                                                RoundedCornerShape(13.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        InGlyph(
                                            "box",
                                            Modifier.size(29.dp),
                                            colors.primary,
                                            colors.tertiary
                                        )
                                    }

                                    Spacer(Modifier.width(12.dp))

                                    Column(
                                        Modifier.weight(1f)
                                    ) {
                                        Text(
                                            item.product?.name
                                                ?: "Produk #${item.productId}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onSurface
                                        )

                                        Text(
                                            "SKU: ${item.product?.sku ?: "-"}",
                                            fontSize = 11.sp,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    color = colors.outline
                                )

                                // JUMLAH DITERIMA

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            colors.surfaceVariant,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Jumlah Diterima",
                                        color = colors.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )

                                    Text(
                                        "${formatStockInQuantity(item.quantity)} ${item.unit?.symbol ?: item.unit?.name ?: ""}",
                                        color = colors.primary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                InInfoRow(
                                    "Satuan Dasar",
                                    formatStockInQuantity(item.baseQuantity),
                                    "layers",
                                    colors.primary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Gudang Tujuan",
                                    item.warehouse?.name ?: "-",
                                    "warehouse",
                                    colors.tertiary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Nomor Batch",
                                    item.batch?.batchNumber ?: "-",
                                    "tag",
                                    colors.secondary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Tanggal Diterima",
                                    formatStockInDate(item.batch?.receivedDate),
                                    "calendar",
                                    colors.primary,
                                    colors.surfaceVariant
                                )

                                InInfoRow(
                                    "Tanggal Kedaluwarsa",
                                    formatStockInDate(item.batch?.expiredDate),
                                    "calendar",
                                    colors.error,
                                    colors.surfaceVariant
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

// =====================================================
// QUANTITY FORMATTER
// Menghilangkan angka desimal nol yang tidak diperlukan.
// Contoh: 10.0 -> 10, 10.500 -> 10.5
// =====================================================

private fun formatStockInQuantity(value: Number): String {
    val decimal = value.toString().toBigDecimalOrNull()
        ?: return value.toString()

    return decimal
        .stripTrailingZeros()
        .toPlainString()
}

// =====================================================
// DATE FORMATTER - COMPATIBLE API 24
// =====================================================

private fun formatStockInDate(value: String?): String {
    if (value.isNullOrBlank()) return "-"

    val input = value.trim()

    val jakartaTimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    val outputFormat = SimpleDateFormat(
        "dd-MM-yyyy, HH:mm",
        Locale("id", "ID")
    ).apply {
        timeZone = jakartaTimeZone
        isLenient = false
    }

    val dateOnlyFormat = SimpleDateFormat(
        "dd-MM-yyyy",
        Locale("id", "ID")
    ).apply {
        isLenient = false
    }

    // Menyamakan pecahan detik menjadi 3 digit.
    // Contoh .000000Z menjadi .000Z.
    val normalizedInput = input.replace(
        Regex("""\.(\d+)""")
    ) { match ->
        "." + match.groupValues[1].padEnd(3, '0').take(3)
    }

    // Format timestamp yang mungkin dikirim oleh API.
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss"
    )

    for (pattern in patterns) {
        try {
            val parser = SimpleDateFormat(
                pattern,
                Locale.US
            ).apply {
                isLenient = false

                timeZone = if (
                    pattern.endsWith("'Z'") ||
                    pattern.endsWith("XXX")
                ) {
                    TimeZone.getTimeZone("UTC")
                } else {
                    jakartaTimeZone
                }
            }

            val parsedDate = parser.parse(normalizedInput)

            if (parsedDate != null) {
                return outputFormat.format(parsedDate)
            }
        } catch (_: Exception) {
            // Lanjut mencoba format berikutnya.
        }
    }

    // Jika API hanya mengirim tanggal tanpa jam.
    return try {
        val date = dateOnlyFormat.parse(input)
        if (date != null) {
            dateOnlyFormat.format(date)
        } else {
            input
        }
    } catch (_: Exception) {
        input
    }
}

// =====================================================
// SECTION TITLE
// =====================================================

@Composable
private fun InSectionTitle(
    title: String,
    subtitle: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            title,
            color = colors.onSurface,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            subtitle,
            color = colors.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

// =====================================================
// INFORMATION ROW
// =====================================================

@Composable
private fun InInfoRow(
    label: String,
    value: String,
    kind: String,
    iconColor: Color,
    iconBackground: Color
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    iconBackground,
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            InGlyph(
                kind,
                Modifier.size(22.dp),
                iconColor,
                iconColor.copy(alpha = 0.35f)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            Modifier.weight(1f)
        ) {
            Text(
                label,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(2.dp))

            Text(
                value,
                fontSize = 13.sp,
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// =====================================================
// BACK ARROW
// =====================================================

@Composable
private fun InBackArrow() {
    val arrowColor = MaterialTheme.colorScheme.primary

    Canvas(Modifier.size(22.dp)) {
        val s = size.width / 24f

        drawLine(
            arrowColor,
            Offset(19f * s, 12f * s),
            Offset(5f * s, 12f * s),
            strokeWidth = 2.3f * s
        )

        drawLine(
            arrowColor,
            Offset(5f * s, 12f * s),
            Offset(12f * s, 5f * s),
            strokeWidth = 2.3f * s
        )

        drawLine(
            arrowColor,
            Offset(5f * s, 12f * s),
            Offset(12f * s, 19f * s),
            strokeWidth = 2.3f * s
        )
    }
}

// =====================================================
// CUSTOM ICON ILLUSTRATION
// =====================================================

@Composable
private fun InGlyph(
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
            val stroke = Stroke(width = 3f)

            when (kind) {
                "in", "box" -> {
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
                        lineTo(24f, 44f)
                        lineTo(5f, 34f)
                        close()
                    }

                    val rightFace = Path().apply {
                        moveTo(43f, 15f)
                        lineTo(24f, 25f)
                        lineTo(24f, 44f)
                        lineTo(43f, 34f)
                        close()
                    }

                    drawPath(topFace, secondary)
                    drawPath(leftFace, primary.copy(alpha = 0.9f))
                    drawPath(rightFace, primary.copy(alpha = 0.65f))

                    drawPath(
                        topFace,
                        Color.White,
                        style = stroke
                    )

                    drawPath(
                        leftFace,
                        Color.White,
                        style = stroke
                    )

                    drawPath(
                        rightFace,
                        Color.White,
                        style = stroke
                    )

                    drawLine(
                        Color.White,
                        Offset(24f, 25f),
                        Offset(24f, 44f),
                        2.5f
                    )

                    if (kind == "in") {
                        drawLine(
                            Color.White,
                            Offset(24f, 4f),
                            Offset(24f, 18f),
                            3f
                        )

                        drawLine(
                            Color.White,
                            Offset(24f, 18f),
                            Offset(17f, 12f),
                            3f
                        )

                        drawLine(
                            Color.White,
                            Offset(24f, 18f),
                            Offset(31f, 12f),
                            3f
                        )
                    }
                }

                "calendar" -> {
                    drawRoundRect(
                        primary,
                        Offset(5f, 9f),
                        Size(38f, 34f),
                        androidx.compose.ui.geometry.CornerRadius(5f)
                    )

                    drawRoundRect(
                        secondary,
                        Offset(8f, 16f),
                        Size(32f, 24f),
                        androidx.compose.ui.geometry.CornerRadius(2f)
                    )

                    drawLine(
                        Color.White,
                        Offset(14f, 5f),
                        Offset(14f, 13f),
                        3f
                    )

                    drawLine(
                        Color.White,
                        Offset(34f, 5f),
                        Offset(34f, 13f),
                        3f
                    )

                    drawLine(
                        primary,
                        Offset(8f, 23f),
                        Offset(40f, 23f),
                        2f
                    )

                    listOf(15f, 24f, 33f).forEach { x ->
                        drawCircle(primary, 1.8f, Offset(x, 30f))
                        drawCircle(primary, 1.8f, Offset(x, 36f))
                    }
                }

                "person" -> {
                    drawCircle(
                        secondary,
                        9f,
                        Offset(24f, 15f)
                    )

                    drawRoundRect(
                        primary,
                        Offset(8f, 27f),
                        Size(32f, 17f),
                        androidx.compose.ui.geometry.CornerRadius(9f)
                    )

                    drawCircle(
                        Color.White,
                        5f,
                        Offset(24f, 15f)
                    )

                    drawCircle(
                        primary,
                        3.8f,
                        Offset(24f, 15f)
                    )
                }

                "warehouse" -> {
                    val roof = Path().apply {
                        moveTo(4f, 21f)
                        lineTo(24f, 6f)
                        lineTo(44f, 21f)
                        close()
                    }

                    drawPath(roof, secondary)
                    drawPath(roof, primary, style = stroke)

                    drawRoundRect(
                        primary,
                        Offset(8f, 21f),
                        Size(32f, 23f),
                        androidx.compose.ui.geometry.CornerRadius(2f)
                    )

                    drawRoundRect(
                        Color.White,
                        Offset(18f, 29f),
                        Size(12f, 15f),
                        androidx.compose.ui.geometry.CornerRadius(2f)
                    )

                    drawLine(
                        Color.White,
                        Offset(12f, 27f),
                        Offset(16f, 27f),
                        2f
                    )

                    drawLine(
                        Color.White,
                        Offset(32f, 27f),
                        Offset(36f, 27f),
                        2f
                    )
                }

                "note" -> {
                    drawRoundRect(
                        secondary,
                        Offset(9f, 4f),
                        Size(30f, 40f),
                        androidx.compose.ui.geometry.CornerRadius(5f)
                    )

                    drawRoundRect(
                        primary,
                        Offset(9f, 4f),
                        Size(30f, 40f),
                        androidx.compose.ui.geometry.CornerRadius(5f),
                        style = stroke
                    )

                    listOf(17f, 24f, 31f).forEach { y ->
                        drawLine(
                            primary,
                            Offset(16f, y),
                            Offset(32f, y),
                            2.5f
                        )
                    }
                }

                "layers" -> {
                    val p1 = Path().apply {
                        moveTo(24f, 5f)
                        lineTo(43f, 15f)
                        lineTo(24f, 25f)
                        lineTo(5f, 15f)
                        close()
                    }

                    drawPath(p1, secondary)
                    drawPath(p1, primary, style = stroke)

                    drawLine(
                        primary,
                        Offset(5f, 24f),
                        Offset(24f, 34f),
                        3f
                    )

                    drawLine(
                        primary,
                        Offset(24f, 34f),
                        Offset(43f, 24f),
                        3f
                    )

                    drawLine(
                        primary,
                        Offset(5f, 32f),
                        Offset(24f, 42f),
                        3f
                    )

                    drawLine(
                        primary,
                        Offset(24f, 42f),
                        Offset(43f, 32f),
                        3f
                    )
                }

                "tag" -> {
                    val tag = Path().apply {
                        moveTo(5f, 12f)
                        lineTo(27f, 12f)
                        lineTo(43f, 28f)
                        lineTo(27f, 43f)
                        lineTo(5f, 43f)
                        close()
                    }

                    drawPath(tag, secondary)
                    drawPath(tag, primary, style = stroke)

                    drawCircle(
                        Color.White,
                        3f,
                        Offset(14f, 21f)
                    )
                }
            }
        }
    }
}
