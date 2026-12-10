
package com.example.copera.ui.screens.stockadjustments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockAdjustmentDetailRequest
import com.example.copera.data.model.StockAdjustmentRequest
import com.example.copera.data.model.StockOutAvailableStockItem
import com.example.copera.data.repository.StockOutRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun StockAdjustmentFormPage(
    stockRepository: StockOutRepository,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSave: (StockAdjustmentRequest) -> Unit
) {
    var availableStocks by remember {
        mutableStateOf<List<StockOutAvailableStockItem>>(emptyList())
    }

    var isLoadingStocks by remember { mutableStateOf(true) }
    var stockError by remember { mutableStateOf<String?>(null) }

    var itemLines by remember {
        mutableStateOf(listOf(AdjustmentLineDraft()))
    }

    var transactionDate by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        )
    }

    var reason by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    val dateFormat = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
    }

    LaunchedEffect(Unit) {
        isLoadingStocks = true
        stockError = null

        stockRepository.getAvailableStock()
            .onSuccess { stocks ->
                availableStocks = stocks.filter { it.quantity >= 0 }
            }
            .onFailure {
                stockError = it.message ?: "Gagal mengambil stok tersedia."
            }

        isLoadingStocks = false
    }

    Box(Modifier.fillMaxSize()) {
        AdjustmentGalaxyBackground()

        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AdjSurface.copy(alpha = 0.94f))
                    .padding(horizontal = 17.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    enabled = !isSaving,
                    modifier = Modifier
                        .size(42.dp)
                        .background(AdjPinkSoft, CircleShape)
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = AdjRoseDark
                    )
                }

                Spacer(Modifier.width(11.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "Tambah Penyesuaian",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdjText
                    )

                    Text(
                        "Input hasil pemeriksaan stok fisik",
                        fontSize = 10.sp,
                        color = AdjMuted
                    )
                }

                Text(
                    "NEW",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdjRoseDark,
                    modifier = Modifier
                        .background(AdjPinkSoft, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (AdjIsDark) AdjBorder else Color.White.copy(alpha = 0.9f)
                    )
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(AdjHeroBrush)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "STOCK VERIFICATION",
                                fontSize = 8.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdjRoseDark
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                "Catat Stok\nAktual Gudang",
                                fontSize = 17.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AdjText
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                "Bandingkan stok sistem dengan hasil hitung fisik.",
                                fontSize = 9.sp,
                                lineHeight = 13.sp,
                                color = AdjRoseDark
                            )
                        }

                        AdjustmentGalaxyIllustration(
                            Modifier
                                .width(128.dp)
                                .height(112.dp)
                        )
                    }
                }

                AdjustmentFormSection(title = "Daftar Stok yang Disesuaikan") {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Pilih produk dan masukkan jumlah fisik",
                            fontSize = 10.sp,
                            color = AdjMuted
                        )

                        Text(
                            "${itemLines.size} item",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdjRoseDark,
                            modifier = Modifier
                                .background(AdjPinkSoft, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }

                    if (isLoadingStocks) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = AdjPink,
                            trackColor = AdjPinkSoft
                        )

                        Text(
                            "Memuat stok tersedia...",
                            fontSize = 10.sp,
                            color = AdjMuted
                        )
                    }

                    if (stockError != null) {
                        Text(
                            stockError.orEmpty(),
                            color = AdjRed,
                            fontSize = 11.sp
                        )

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isLoadingStocks = true
                                    stockError = null

                                    stockRepository.getAvailableStock()
                                        .onSuccess { stocks ->
                                            availableStocks = stocks.filter {
                                                it.quantity >= 0
                                            }
                                        }
                                        .onFailure {
                                            stockError = it.message
                                                ?: "Gagal mengambil stok tersedia."
                                        }

                                    isLoadingStocks = false
                                }
                            },
                            border = BorderStroke(1.dp, AdjPink)
                        ) {
                            Text("Coba Lagi", color = AdjRoseDark)
                        }
                    }

                    itemLines.forEachIndexed { index, line ->
                        val selectedKeys = itemLines
                            .mapNotNull {
                                it.stock?.let(::adjustmentStockIdentity)
                            }
                            .filter {
                                it != line.stock?.let(::adjustmentStockIdentity)
                            }
                            .toSet()

                        val availableOptions = availableStocks.filter {
                            adjustmentStockIdentity(it) !in selectedKeys
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(15.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = AdjCream
                            ),
                            border = BorderStroke(1.dp, AdjBorder)
                        ) {
                            Column(
                                Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier
                                                .size(25.dp)
                                                .background(AdjPinkSoft, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${index + 1}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AdjRoseDark
                                            )
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        Text(
                                            "ITEM ${index + 1}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AdjRoseDark
                                        )
                                    }

                                    if (itemLines.size > 1) {
                                        Text(
                                            "Hapus",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AdjRed,
                                            modifier = Modifier.clickable(
                                                enabled = !isSaving
                                            ) {
                                                itemLines = itemLines.toMutableList().also {
                                                    it.removeAt(index)
                                                }
                                                validationError = null
                                            }
                                        )
                                    }
                                }

                                AdjustmentStockSelectionField(
                                    value = line.stock?.let {
                                        val productName = adjustmentText(
                                            it.product?.name,
                                            it.product_id?.let { id -> "Produk #$id" }
                                                ?: "Produk"
                                        )
                                        val warehouseName = adjustmentText(
                                            it.warehouse?.name,
                                            it.warehouse_id?.let { id -> "Gudang #$id" }
                                                ?: "Gudang"
                                        )
                                        val batchName = adjustmentText(
                                            it.batch?.batch_number?.takeIf { v -> v.isNotBlank() }
                                                ?: it.batch?.batch_code,
                                            it.batch_id?.let { id -> "Batch #$id" }
                                                ?: "Batch"
                                        )

                                        "$productName - $warehouseName - $batchName"
                                    } ?: "Pilih stok barang",
                                    enabled = !isLoadingStocks &&
                                            availableOptions.isNotEmpty() &&
                                            !isSaving,
                                    options = availableOptions,
                                    optionLabel = {
                                        val productName = adjustmentText(
                                            it.product?.name,
                                            it.product_id?.let { id -> "Produk #$id" }
                                                ?: "Produk"
                                        )
                                        val warehouseName = adjustmentText(
                                            it.warehouse?.name,
                                            it.warehouse_id?.let { id -> "Gudang #$id" }
                                                ?: "Gudang"
                                        )
                                        val batchName = adjustmentText(
                                            it.batch?.batch_number?.takeIf { v -> v.isNotBlank() }
                                                ?: it.batch?.batch_code,
                                            it.batch_id?.let { id -> "Batch #$id" }
                                                ?: "Batch"
                                        )

                                        "$productName | $warehouseName | $batchName"
                                    },
                                    onSelected = { selected ->
                                        itemLines = itemLines.toMutableList().also {
                                            it[index] = line.copy(
                                                stock = selected,
                                                physicalQuantity = ""
                                            )
                                        }
                                        validationError = null
                                    }
                                )

                                line.stock?.let { stock ->
                                    val unit = stock.product?.unit

                                    val physicalValue = line.physicalQuantity
                                        .replace(",", ".")
                                        .toDoubleOrNull()

                                    val difference = physicalValue?.minus(stock.quantity)

                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .background(
                                                AdjSoftBrush,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(11.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            "SKU: ${adjustmentText(stock.product?.sku)}",
                                            fontSize = 9.sp,
                                            color = AdjMuted
                                        )

                                        Text(
                                            "Stok menurut sistem: ${
                                                formatAdjustmentQuantity(stock.quantity)
                                            } ${
                                                adjustmentText(
                                                    unit?.symbol?.takeIf { it.isNotBlank() }
                                                        ?: unit?.name,
                                                    ""
                                                )
                                            }",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AdjText
                                        )

                                        if (difference != null) {
                                            val differenceColor = when {
                                                difference > 0 -> AdjGreen
                                                difference < 0 -> AdjRed
                                                else -> AdjMuted
                                            }

                                            Row(
                                                Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    "Selisih sementara",
                                                    fontSize = 10.sp,
                                                    color = AdjMuted
                                                )

                                                Text(
                                                    "${if (difference > 0) "+" else ""}${
                                                        formatAdjustmentQuantity(difference)
                                                    } ${
                                                        adjustmentText(
                                                            unit?.symbol?.takeIf { it.isNotBlank() }
                                                                ?: unit?.name,
                                                            ""
                                                        )
                                                    }",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = differenceColor
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = line.physicalQuantity,
                                        onValueChange = { newValue ->
                                            if (
                                                newValue.isEmpty() ||
                                                newValue.matches(Regex("^\\d*([.,]\\d*)?$"))
                                            ) {
                                                itemLines = itemLines.toMutableList().also {
                                                    it[index] = line.copy(
                                                        physicalQuantity = newValue
                                                    )
                                                }
                                                validationError = null
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = {
                                            Text("Jumlah fisik sebenarnya")
                                        },
                                        placeholder = {
                                            Text("Masukkan jumlah hasil pemeriksaan")
                                        },
                                        singleLine = true,
                                        enabled = !isSaving,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = adjustmentTextFieldColors()
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            itemLines = itemLines + AdjustmentLineDraft()
                            validationError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        enabled = !isLoadingStocks &&
                                !isSaving &&
                                availableStocks.any { stock ->
                                    itemLines.none {
                                        it.stock?.let(::adjustmentStockIdentity) ==
                                                adjustmentStockIdentity(stock)
                                    }
                                },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AdjPink),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AdjRoseDark
                        )
                    ) {
                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            "Tambah Item",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AdjustmentFormSection(title = "Informasi Penyesuaian") {
                    AdjustmentFieldLabel("Tanggal Penyesuaian")

                    OutlinedTextField(
                        value = transactionDate,
                        onValueChange = {
                            transactionDate = it
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = adjustmentTextFieldColors()
                    )

                    AdjustmentFieldLabel("Alasan Penyesuaian (Wajib)")

                    OutlinedTextField(
                        value = reason,
                        onValueChange = {
                            reason = it
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Contoh: Hasil stock opname")
                        },
                        minLines = 2,
                        maxLines = 3,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = adjustmentTextFieldColors()
                    )

                    AdjustmentFieldLabel("Keterangan (Opsional)")

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Tambahkan keterangan jika diperlukan")
                        },
                        minLines = 2,
                        maxLines = 3,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = adjustmentTextFieldColors()
                    )
                }

                if (validationError != null || errorMessage != null) {
                    Text(
                        validationError ?: errorMessage.orEmpty(),
                        color = AdjRed,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(3.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AdjSurface.copy(alpha = 0.96f))
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .weight(0.8f)
                        .height(48.dp),
                    enabled = !isSaving,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, AdjBorder)
                ) {
                    Text(
                        "Batal",
                        color = AdjMuted,
                        fontWeight = FontWeight.SemiBold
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

                        val invalidIndex = itemLines.indexOfFirst { line ->
                            val quantity = line.physicalQuantity
                                .replace(",", ".")
                                .toDoubleOrNull()

                            line.stock == null ||
                                    line.stock.product?.unit?.id == null ||
                                    quantity == null ||
                                    quantity < 0
                        }

                        val duplicateStock = itemLines
                            .mapNotNull {
                                it.stock?.let(::adjustmentStockIdentity)
                            }
                            .let {
                                it.size != it.distinct().size
                            }

                        validationError = when {
                            itemLines.isEmpty() ->
                                "Tambahkan minimal satu stok."

                            invalidIndex >= 0 -> {
                                val line = itemLines[invalidIndex]

                                when {
                                    line.stock == null ->
                                        "Pilih stok untuk Item ${invalidIndex + 1}."

                                    line.stock.product?.unit?.id == null ->
                                        "Satuan dasar Item ${invalidIndex + 1} tidak tersedia."

                                    line.physicalQuantity.isBlank() ->
                                        "Jumlah fisik Item ${invalidIndex + 1} wajib diisi."

                                    line.physicalQuantity
                                        .replace(",", ".")
                                        .toDoubleOrNull() == null ->
                                        "Jumlah fisik Item ${invalidIndex + 1} tidak valid."

                                    line.physicalQuantity
                                        .replace(",", ".")
                                        .toDoubleOrNull()!! < 0 ->
                                        "Jumlah fisik tidak boleh negatif."

                                    else ->
                                        "Periksa kembali Item ${invalidIndex + 1}."
                                }
                            }

                            duplicateStock ->
                                "Stok yang sama tidak boleh dipilih lebih dari satu kali."

                            !validDate ->
                                "Tanggal tidak valid. Gunakan format YYYY-MM-DD."

                            reason.isBlank() ->
                                "Alasan penyesuaian wajib diisi."

                            else -> null
                        }

                        if (validationError == null) {
                            val details = itemLines.mapNotNull { line ->
                                val stock = line.stock
                                    ?: return@mapNotNull null

                                val product = stock.product
                                    ?: return@mapNotNull null

                                val productId = stock.product_id ?: product.id

                                val warehouseId = stock.warehouse_id
                                    ?: stock.warehouse?.id
                                    ?: return@mapNotNull null

                                val batchId = stock.batch_id
                                    ?: stock.batch?.id
                                    ?: return@mapNotNull null

                                val unitId = product.unit?.id
                                    ?: return@mapNotNull null

                                val physicalQuantity = line.physicalQuantity
                                    .replace(",", ".")
                                    .toDoubleOrNull()
                                    ?: return@mapNotNull null

                                StockAdjustmentDetailRequest(
                                    productId = productId,
                                    warehouseId = warehouseId,
                                    batchId = batchId,
                                    unitId = unitId,
                                    physicalQuantity = physicalQuantity
                                )
                            }

                            if (details.size == itemLines.size) {
                                onSave(
                                    StockAdjustmentRequest(
                                        transactionDate = transactionDate,
                                        reason = reason.trim(),
                                        description = description.trim()
                                            .takeIf { it.isNotBlank() },
                                        details = details
                                    )
                                )
                            } else {
                                validationError =
                                    "Data stok belum lengkap. Periksa kembali produk, gudang, dan batch."
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp),
                    enabled = !isSaving && !isLoadingStocks,
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdjPink
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(AdjButtonBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Simpan Penyesuaian",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdjustmentFormSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = AdjSurface),
        border = BorderStroke(1.dp, AdjBorder),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdjCardBrush)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AdjText
            )

            HorizontalDivider(color = AdjBorder)

            content()
        }
    }
}

@Composable
internal fun AdjustmentFieldLabel(text: String) {
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = AdjText
    )
}

@Composable
internal fun adjustmentTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = AdjText,
        unfocusedTextColor = AdjText,
        disabledTextColor = AdjMuted,
        focusedBorderColor = AdjPink,
        unfocusedBorderColor = AdjBorder,
        disabledBorderColor = AdjBorder.copy(alpha = 0.6f),
        focusedLabelColor = AdjRoseDark,
        unfocusedLabelColor = AdjMuted,
        cursorColor = AdjRoseDark,
        focusedPlaceholderColor = AdjMuted,
        unfocusedPlaceholderColor = AdjMuted,
        focusedContainerColor = AdjSurface.copy(alpha = 0.78f),
        unfocusedContainerColor = AdjSurface.copy(alpha = 0.65f),
        disabledContainerColor = AdjSurface.copy(alpha = 0.45f)
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> AdjustmentStockSelectionField(
    value: String,
    enabled: Boolean,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled) expanded = it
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
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = adjustmentTextFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .heightIn(max = 250.dp)
                .background(AdjSurface)
        ) {
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            "Tidak ada stok tersedia.",
                            fontSize = 11.sp,
                            color = AdjMuted
                        )
                    },
                    onClick = { expanded = false }
                )
            } else {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                optionLabel(option),
                                fontSize = 11.sp,
                                color = AdjText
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
