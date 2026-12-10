
package com.example.copera.ui.screens.stockouts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockOutAvailableStockItem
import com.example.copera.data.model.StockOutDetailRequest
import com.example.copera.data.model.StockOutRequest
import com.example.copera.data.repository.StockOutRepository
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatStockOutQuantity(value: Double): String {
    if (!value.isFinite()) return "0"

    return BigDecimal.valueOf(value)
        .stripTrailingZeros()
        .toPlainString()
}

@Composable
internal fun StockOutCreatePage(
    repository: StockOutRepository,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSave: (StockOutRequest) -> Unit
) {
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    val pageSurface = if (isDark) colors.background else OutBackground
    val cardSurface = if (isDark) colors.surface else OutSurface
    val textColor = if (isDark) colors.onSurface else OutText
    val mutedColor = if (isDark) colors.onSurfaceVariant else OutMuted
    val borderColor = if (isDark) colors.outline else OutBorder
    val accentColor = if (isDark) colors.primary else OutRoseDark
    val softAccent = if (isDark) colors.surfaceVariant else OutPinkSoft
    val paleAccent = if (isDark) {
        colors.surfaceVariant.copy(alpha = 0.65f)
    } else {
        OutPinkPale
    }
    val errorColor = if (isDark) colors.error else OutRed

    val cardBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                colors.surface,
                colors.surfaceVariant.copy(alpha = 0.85f)
            )
        )
    } else {
        OutCardBrush
    }

    val softBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                colors.surface,
                colors.surfaceVariant.copy(alpha = 0.55f)
            )
        )
    } else {
        OutSoftBrush
    }

    val iconBrush = if (isDark) {
        Brush.linearGradient(
            listOf(colors.surfaceVariant, colors.surface)
        )
    } else {
        OutIconBrush
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor,
        unfocusedBorderColor = borderColor,
        focusedLabelColor = accentColor,
        cursorColor = accentColor,
        focusedTextColor = textColor,
        unfocusedTextColor = textColor,
        focusedContainerColor = cardSurface,
        unfocusedContainerColor = cardSurface,
        focusedPlaceholderColor = mutedColor,
        unfocusedPlaceholderColor = mutedColor,
        focusedLeadingIconColor = accentColor,
        unfocusedLeadingIconColor = mutedColor
    )

    var availableStocks by remember {
        mutableStateOf<List<StockOutAvailableStockItem>>(emptyList())
    }

    var isLoadingStocks by remember {
        mutableStateOf(true)
    }

    var stockError by remember {
        mutableStateOf<String?>(null)
    }

    var itemLines by remember {
        mutableStateOf(listOf(StockOutLineDraft()))
    }

    var selectedType by remember {
        mutableStateOf("sale")
    }

    var transactionDate by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        )
    }

    var reason by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    suspend fun loadAvailableStocks() {
        isLoadingStocks = true
        stockError = null

        try {
            repository.getAvailableStock()
                .onSuccess { stocks ->
                    availableStocks = stocks.filter { stock ->
                        stock.quantity > 0
                    }
                }
                .onFailure { error ->
                    stockError = error.message
                        ?: "Gagal mengambil stok tersedia."
                }
        } catch (error: Exception) {
            stockError = error.message
                ?: "Terjadi kesalahan saat mengambil stok tersedia."
        } finally {
            isLoadingStocks = false
        }
    }

    LaunchedEffect(repository) {
        loadAvailableStocks()
    }

    val transactionTypes = listOf(
        "sale" to "Penjualan",
        "internal_use" to "Penggunaan Internal",
        "supplier_return" to "Retur Pemasok",
        "adjustment" to "Penyesuaian"
    )

    val dateFormat = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardSurface.copy(alpha = 0.96f))
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                color = softAccent
            ) {
                Box(
                    Modifier.size(43.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "‹",
                        fontSize = 31.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.width(13.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    "Tambah Barang Keluar",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    "Buat transaksi pengeluaran barang",
                    fontSize = 10.sp,
                    color = mutedColor
                )
            }

            Box(
                Modifier
                    .size(43.dp)
                    .background(iconBrush, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                StockOutConveyorIllustration(Modifier.size(34.dp))
            }
        }

        HorizontalDivider(color = borderColor)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 17.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(cardBrush)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Catat Pengeluaran Stok",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "Pilih barang dari stok tersedia dan masukkan jumlah yang akan dikeluarkan.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = mutedColor
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    StockOutConveyorIllustration(Modifier.size(83.dp))
                }
            }

            if (isLoadingStocks) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = accentColor,
                    trackColor = softAccent
                )

                Text(
                    "Memuat stok tersedia...",
                    fontSize = 12.sp,
                    color = mutedColor
                )
            }

            if (stockError != null) {
                Text(
                    stockError ?: "",
                    color = errorColor,
                    fontSize = 12.sp
                )

                TextButton(
                    onClick = {
                        scope.launch {
                            loadAvailableStocks()
                        }
                    },
                    enabled = !isLoadingStocks
                ) {
                    Text("Coba Lagi", color = accentColor)
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Daftar Barang Keluar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                Text(
                    "${itemLines.size} item",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            itemLines.forEachIndexed { index, line ->

                val currentStockKey = line.stock?.let(::stockIdentity)

                val selectedStockKeys = itemLines
                    .mapNotNull { item ->
                        item.stock?.let(::stockIdentity)
                    }
                    .filter { key ->
                        key != currentStockKey
                    }
                    .toSet()

                val availableOptions = availableStocks.filter { stock ->
                    stockIdentity(stock) !in selectedStockKeys
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(19.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = cardSurface
                    ),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(softBrush)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(27.dp)
                                        .background(
                                            softAccent,
                                            RoundedCornerShape(9.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }

                                Spacer(Modifier.width(9.dp))

                                Text(
                                    "Item ${index + 1}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }

                            if (itemLines.size > 1) {
                                Text(
                                    "Hapus",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = errorColor,
                                    modifier = Modifier.clickable {
                                        itemLines = itemLines.toMutableList().also {
                                            it.removeAt(index)
                                        }
                                        validationError = null
                                    }
                                )
                            }
                        }

                        StockSelectionField(
                            value = line.stock?.let {
                                "${it.product?.name ?: "Produk #${it.product_id}"} - " +
                                        "${it.warehouse?.name ?: "Gudang #${it.warehouse_id}"}"
                            } ?: "Pilih stok barang",
                            enabled = !isLoadingStocks &&
                                    availableStocks.isNotEmpty(),
                            options = availableOptions,
                            optionLabel = { stock ->
                                val productName = stock.product?.name
                                    ?: "Produk #${stock.product_id}"

                                val warehouseName = stock.warehouse?.name
                                    ?: "Gudang #${stock.warehouse_id}"

                                val batchName = stock.batch?.batch_number
                                    ?: stock.batch?.batch_code
                                    ?: "Batch #${stock.batch_id}"

                                "$productName | $warehouseName | $batchName"
                            },
                            onSelected = { selected ->
                                itemLines = itemLines.toMutableList().also {
                                    it[index] = line.copy(
                                        stock = selected,
                                        quantity = ""
                                    )
                                }

                                validationError = null
                            }
                        )

                        line.stock?.let { stock ->

                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        paleAccent,
                                        RoundedCornerShape(13.dp)
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    "SKU: ${stock.product?.sku ?: "-"}",
                                    fontSize = 10.sp,
                                    color = mutedColor
                                )

                                Text(
                                    "Stok tersedia: ${formatStockOutQuantity(stock.quantity)} " +
                                            "${stock.product?.unit?.symbol ?: stock.product?.unit?.name ?: ""}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }

                            OutlinedTextField(
                                value = line.quantity,
                                onValueChange = { newValue ->
                                    itemLines = itemLines.toMutableList().also {
                                        it[index] = line.copy(
                                            quantity = newValue
                                        )
                                    }

                                    validationError = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Jumlah barang keluar")
                                },
                                placeholder = {
                                    Text("Masukkan jumlah")
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    itemLines = itemLines + StockOutLineDraft()
                    validationError = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(47.dp),
                enabled = !isLoadingStocks &&
                        availableStocks.any { stock ->
                            itemLines.none { item ->
                                item.stock?.let(::stockIdentity) ==
                                        stockIdentity(stock)
                            }
                        },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = accentColor
                ),
                border = BorderStroke(1.dp, accentColor)
            ) {
                Text(
                    "+ Tambah Item",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Text(
                "Jenis Transaksi",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            StockSelectionField(
                value = transactionTypes.firstOrNull {
                    it.first == selectedType
                }?.second ?: "Pilih jenis transaksi",
                enabled = true,
                options = transactionTypes,
                optionLabel = { it.second },
                onSelected = {
                    selectedType = it.first
                    validationError = null
                }
            )

            Text(
                "Tanggal Transaksi",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            OutlinedTextField(
                value = transactionDate,
                onValueChange = {
                    transactionDate = it
                    validationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("YYYY-MM-DD")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Text(
                "Alasan Transaksi",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            OutlinedTextField(
                value = reason,
                onValueChange = {
                    reason = it
                    validationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        if (selectedType == "adjustment") {
                            "Alasan penyesuaian (wajib)"
                        } else {
                            "Alasan transaksi (opsional)"
                        }
                    )
                },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Text(
                "Keterangan",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Keterangan tambahan (opsional)")
                },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            if (validationError != null || errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = colors.errorContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        validationError ?: errorMessage ?: "",
                        modifier = Modifier.padding(12.dp),
                        color = colors.onErrorContainer,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(5.dp))
        }

        Surface(
            color = cardSurface.copy(alpha = 0.98f),
            shadowElevation = 8.dp
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(0.85f)
                        .height(51.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = mutedColor
                    ),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Text(
                        "Batal",
                        color = mutedColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        val validDate = try {
                            val parsedDate = dateFormat.parse(transactionDate)

                            parsedDate != null &&
                                    dateFormat.format(parsedDate) == transactionDate
                        } catch (_: Exception) {
                            false
                        }

                        val invalidLineIndex = itemLines.indexOfFirst { line ->
                            val stock = line.stock

                            val quantity = line.quantity
                                .replace(",", ".")
                                .toDoubleOrNull()

                            stock == null ||
                                    stock.product?.unit?.id == null ||
                                    quantity == null ||
                                    !quantity.isFinite() ||
                                    quantity <= 0 ||
                                    quantity > stock.quantity
                        }

                        val duplicateStock = itemLines
                            .mapNotNull { item ->
                                item.stock?.let(::stockIdentity)
                            }
                            .let { keys ->
                                keys.size != keys.distinct().size
                            }

                        validationError = when {
                            itemLines.isEmpty() ->
                                "Tambahkan minimal satu barang."

                            invalidLineIndex >= 0 -> {
                                val line = itemLines[invalidLineIndex]
                                val stock = line.stock

                                val quantity = line.quantity
                                    .replace(",", ".")
                                    .toDoubleOrNull()

                                when {
                                    stock == null ->
                                        "Silakan pilih stok untuk Item ${invalidLineIndex + 1}."

                                    stock.product?.unit?.id == null ->
                                        "Satuan dasar Item ${invalidLineIndex + 1} tidak tersedia."

                                    quantity == null ||
                                            !quantity.isFinite() ||
                                            quantity <= 0 ->
                                        "Jumlah Item ${invalidLineIndex + 1} harus lebih dari 0."

                                    quantity > stock.quantity ->
                                        "Jumlah Item ${invalidLineIndex + 1} melebihi stok tersedia."

                                    else ->
                                        "Periksa kembali Item ${invalidLineIndex + 1}."
                                }
                            }

                            duplicateStock ->
                                "Stok yang sama tidak boleh dipilih lebih dari satu kali."

                            !validDate ->
                                "Tanggal tidak valid. Gunakan format YYYY-MM-DD."

                            selectedType == "adjustment" && reason.isBlank() ->
                                "Alasan penyesuaian wajib diisi."

                            else -> null
                        }

                        if (validationError == null) {
                            val details = itemLines.mapNotNull { line ->

                                val stock = line.stock
                                    ?: return@mapNotNull null

                                val product = stock.product
                                    ?: return@mapNotNull null

                                val warehouseId = stock.warehouse_id
                                    ?: stock.warehouse?.id
                                    ?: return@mapNotNull null

                                val batchId = stock.batch_id
                                    ?: stock.batch?.id
                                    ?: return@mapNotNull null

                                val unitId = product.unit?.id
                                    ?: return@mapNotNull null

                                val productId = stock.product_id ?: product.id

                                val quantity = line.quantity
                                    .replace(",", ".")
                                    .toDoubleOrNull()
                                    ?: return@mapNotNull null

                                StockOutDetailRequest(
                                    product_id = productId,
                                    warehouse_id = warehouseId,
                                    batch_id = batchId,
                                    unit_id = unitId,
                                    quantity = quantity
                                )
                            }

                            if (details.size == itemLines.size) {
                                onSave(
                                    StockOutRequest(
                                        transaction_date = transactionDate,
                                        type = selectedType,
                                        reason = reason.trim()
                                            .takeIf { it.isNotBlank() },
                                        description = description.trim()
                                            .takeIf { it.isNotBlank() },
                                        details = details
                                    )
                                )
                            } else {
                                validationError =
                                    "Data salah satu barang tidak lengkap. Periksa pilihan stok."
                            }
                        }
                    },
                    enabled = !isSaving &&
                            !isLoadingStocks &&
                            availableStocks.isNotEmpty(),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(51.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Simpan Transaksi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
