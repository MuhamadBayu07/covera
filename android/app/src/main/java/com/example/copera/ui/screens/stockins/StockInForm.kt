
package com.example.copera.ui.screens.stockins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.Product
import com.example.copera.data.model.ProductUnitConversionsData
import com.example.copera.data.model.StockInDetailRequest
import com.example.copera.data.model.StockInRequest
import com.example.copera.data.model.UnitData
import com.example.copera.data.model.WarehouseData
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// =====================================================
// STOCK IN FORM
// =====================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StockInCreatePage(
    products: List<Product>,
    warehouses: List<WarehouseData>,
    isLoadingOptions: Boolean,
    optionsError: String?,
    isSaving: Boolean,
    errorMessage: String?,
    productUnitConversions: ProductUnitConversionsData?,
    isLoadingConversions: Boolean,
    conversionError: String?,
    onProductSelected: (Int?) -> Unit,
    onBack: () -> Unit,
    onSave: (StockInRequest) -> Unit
) {
    var selectedProduct by remember {
        mutableStateOf<Product?>(null)
    }

    var selectedWarehouse by remember {
        mutableStateOf<WarehouseData?>(null)
    }

    var selectedUnitId by remember {
        mutableStateOf<Int?>(null)
    }

    var supplierName by remember {
        mutableStateOf("")
    }

    var transactionDate by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        )
    }

    var quantity by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var unitMenuExpanded by remember {
        mutableStateOf(false)
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val colorScheme = MaterialTheme.colorScheme

    // =====================================================
    // SELECTED UNIT AND CONVERSION
    // =====================================================

    val baseUnit = selectedProduct?.unit

    val conversionList = productUnitConversions?.conversions.orEmpty()

    val selectedConversion = conversionList.firstOrNull {
        it.unitId == selectedUnitId
    }

    val selectedUnit: UnitData? = when {
        selectedProduct == null -> null

        selectedUnitId == selectedProduct?.unitId -> baseUnit

        else -> selectedConversion?.unit
    }

    val conversionFactor = when {
        selectedProduct == null -> 1.0

        selectedUnitId == selectedProduct?.unitId -> 1.0

        else -> selectedConversion?.conversionFactor ?: 1.0
    }

    val parsedQuantity = quantity
        .replace(",", ".")
        .toDoubleOrNull()

    val convertedQuantity = if (
        parsedQuantity != null &&
        parsedQuantity > 0 &&
        conversionFactor > 0
    ) {
        parsedQuantity * conversionFactor
    } else {
        null
    }

    // =====================================================
    // FORMAT ANGKA
    // =====================================================

    fun formatQuantity(value: Double): String {
        if (!value.isFinite()) return "0"

        val normalized = BigDecimal.valueOf(value)
            .stripTrailingZeros()

        val formatter = DecimalFormat(
            "#,##0",
            DecimalFormatSymbols(Locale.US)
        ).apply {
            isGroupingUsed = true
            minimumFractionDigits = 0
            maximumFractionDigits = maxOf(0, normalized.scale())
            roundingMode = RoundingMode.UNNECESSARY
        }

        return formatter.format(normalized)
    }

    // =====================================================
    // MAIN LAYOUT
    // =====================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InBackground)
    ) {

        // =====================================================
        // HEADER FORM
        // =====================================================

        Surface(
            color = InSurface.copy(alpha = 0.96f),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    enabled = !isSaving,
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            InPinkSoft,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = InRoseDark
                    )
                }

                Spacer(Modifier.width(13.dp))

                Column {
                    Text(
                        "Tambah Barang Masuk",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InText
                    )

                    Text(
                        "Catat penerimaan inventaris baru",
                        fontSize = 10.sp,
                        color = InMuted
                    )
                }
            }
        }

        // =====================================================
        // FORM CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 17.dp)
        ) {

            // =====================================================
            // FORM BANNER
            // =====================================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        InCardBrush,
                        RoundedCornerShape(24.dp)
                    )
                    .padding(19.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "PENERIMAAN INVENTARIS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            color = InRoseDark
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Input Barang Masuk",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = InText
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "Lengkapi informasi barang yang diterima agar tercatat dengan benar dalam sistem.",
                            fontSize = 11.sp,
                            color = InText.copy(alpha = 0.72f),
                            lineHeight = 17.sp
                        )
                    }

                    Spacer(Modifier.width(5.dp))

                    StockInIllustration(
                        modifier = Modifier.size(78.dp)
                    )
                }
            }

            Spacer(Modifier.height(23.dp))

            Text(
                "Informasi Transaksi",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InText
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "Isi detail penerimaan barang di bawah ini.",
                fontSize = 11.sp,
                color = InMuted
            )

            Spacer(Modifier.height(15.dp))

            // =====================================================
            // FORM CARD
            // =====================================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InSurface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {

                    // =====================================================
                    // LOADING OPTIONS
                    // =====================================================

                    if (isLoadingOptions) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 5.dp),
                            color = InPink,
                            trackColor = InPinkSoft
                        )

                        Text(
                            "Memuat pilihan produk dan gudang...",
                            fontSize = 11.sp,
                            color = InMuted
                        )
                    }

                    if (optionsError != null) {
                        Text(
                            optionsError,
                            color = InRed,
                            fontSize = 11.sp
                        )
                    }

                    // =====================================================
                    // PRODUCT
                    // =====================================================

                    FormLabel("Produk")

                    SelectionField(
                        value = selectedProduct?.let {
                            "${it.name} (${it.sku})"
                        } ?: "Pilih produk",
                        enabled = !isLoadingOptions && products.isNotEmpty(),
                        options = products,
                        optionLabel = {
                            "${it.name} (${it.sku})"
                        },
                        onSelected = { product ->
                            selectedProduct = product
                            selectedUnitId = product.unitId
                            quantity = ""
                            validationError = null

                            onProductSelected(product.id)
                        }
                    )

                    // =====================================================
                    // UNIT SELECTION
                    // =====================================================

                    FormLabel("Satuan")

                    ExposedDropdownMenuBox(
                        expanded = unitMenuExpanded,
                        onExpandedChange = {
                            if (
                                selectedProduct != null &&
                                !isLoadingConversions
                            ) {
                                unitMenuExpanded = !unitMenuExpanded
                            }
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedUnit?.let {
                                "${it.name} (${it.symbol})"
                            } ?: if (selectedProduct == null) {
                                "Pilih produk terlebih dahulu"
                            } else if (isLoadingConversions) {
                                "Memuat satuan..."
                            } else {
                                "Satuan tidak tersedia"
                            },
                            onValueChange = {},
                            readOnly = true,
                            enabled = selectedProduct != null &&
                                    !isLoadingConversions &&
                                    baseUnit != null,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = unitMenuExpanded
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(
                                    MenuAnchorType.PrimaryNotEditable
                                ),
                            singleLine = true,
                            shape = RoundedCornerShape(13.dp),
                            colors = pastelFieldColors()
                        )

                        ExposedDropdownMenu(
                            expanded = unitMenuExpanded,
                            onDismissRequest = {
                                unitMenuExpanded = false
                            }
                        ) {
                            baseUnit?.let { unit ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${unit.name} (${unit.symbol}) - Satuan dasar"
                                        )
                                    },
                                    onClick = {
                                        selectedUnitId = unit.id
                                        quantity = ""
                                        validationError = null
                                        unitMenuExpanded = false
                                    }
                                )
                            }

                            conversionList.forEach { conversion ->
                                val unit = conversion.unit

                                if (unit != null) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${unit.name} (${unit.symbol})"
                                            )
                                        },
                                        onClick = {
                                            selectedUnitId = conversion.unitId
                                            quantity = ""
                                            validationError = null
                                            unitMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (isLoadingConversions) {
                        Text(
                            "Mengambil daftar satuan alternatif...",
                            fontSize = 10.sp,
                            color = InMuted
                        )
                    }

                    if (conversionError != null) {
                        Text(
                            "Konversi satuan tidak dapat dimuat: $conversionError",
                            fontSize = 10.sp,
                            color = InRed
                        )
                    }

                    // =====================================================
                    // CONVERSION INFORMATION
                    // =====================================================

                    if (
                        selectedProduct != null &&
                        selectedUnit != null &&
                        baseUnit != null &&
                        selectedUnitId != selectedProduct?.unitId &&
                        selectedConversion != null
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = InPinkSoft,
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    "INFORMASI KONVERSI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = InRoseDark
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    "1 ${selectedUnit.symbol} = ${formatQuantity(conversionFactor)} ${baseUnit.symbol}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InText
                                )
                            }
                        }
                    }

                    // =====================================================
                    // WAREHOUSE
                    // =====================================================

                    FormLabel("Gudang Tujuan")

                    SelectionField(
                        value = selectedWarehouse?.let {
                            "${it.name} (${it.code})"
                        } ?: if (isLoadingOptions) {
                            "Memuat gudang..."
                        } else if (warehouses.isEmpty()) {
                            "Tidak ada gudang aktif"
                        } else {
                            "Pilih gudang"
                        },
                        enabled = !isLoadingOptions && warehouses.isNotEmpty(),
                        options = warehouses,
                        optionLabel = {
                            "${it.name} (${it.code})"
                        },
                        onSelected = {
                            selectedWarehouse = it
                            validationError = null
                        }
                    )

                    if (!isLoadingOptions && warehouses.isEmpty()) {
                        Text(
                            "Belum ada gudang aktif yang berhasil dimuat. Periksa data gudang atau koneksi server.",
                            color = InRed,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(Modifier.height(5.dp))

                    // =====================================================
                    // SUPPLIER
                    // =====================================================

                    FormLabel("Nama Pemasok")

                    OutlinedTextField(
                        value = supplierName,
                        onValueChange = {
                            supplierName = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Masukkan nama pemasok")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(13.dp),
                        colors = pastelFieldColors()
                    )

                    // =====================================================
                    // TRANSACTION DATE
                    // =====================================================

                    FormLabel("Tanggal Transaksi")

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
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        ),
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    showDatePicker = true
                                }
                            ) {
                                Text(
                                    "KALENDER",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InRoseDark
                                )
                            }
                        },
                        shape = RoundedCornerShape(13.dp),
                        colors = pastelFieldColors()
                    )

                    Text(
                        "Gunakan format YYYY-MM-DD atau pilih melalui kalender.",
                        fontSize = 10.sp,
                        color = InMuted
                    )

                    Spacer(Modifier.height(5.dp))

                    // =====================================================
                    // QUANTITY
                    // =====================================================

                    FormLabel(
                        if (selectedUnit != null) {
                            "Jumlah Barang (${selectedUnit.symbol})"
                        } else {
                            "Jumlah Barang"
                        }
                    )

                    OutlinedTextField(
                        value = quantity,
                        onValueChange = {
                            quantity = it
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Masukkan jumlah barang")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        shape = RoundedCornerShape(13.dp),
                        colors = pastelFieldColors()
                    )

                    // =====================================================
                    // CONVERTED QUANTITY PREVIEW
                    // =====================================================

                    if (
                        convertedQuantity != null &&
                        selectedUnit != null &&
                        baseUnit != null
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = InPinkSoft,
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    "JUMLAH SETARA SATUAN DASAR",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = InRoseDark
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    "${formatQuantity(convertedQuantity)} ${baseUnit.symbol}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InText
                                )

                                if (selectedUnitId != selectedProduct?.unitId) {
                                    Text(
                                        "${formatQuantity(parsedQuantity ?: 0.0)} ${selectedUnit.symbol} × ${formatQuantity(conversionFactor)}",
                                        fontSize = 10.sp,
                                        color = InMuted
                                    )
                                }
                            }
                        }
                    }

                    // =====================================================
                    // DESCRIPTION
                    // =====================================================

                    FormLabel("Keterangan")

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Keterangan tambahan (opsional)")
                        },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(13.dp),
                        colors = pastelFieldColors()
                    )

                    // =====================================================
                    // ERROR MESSAGE
                    // =====================================================

                    if (validationError != null || errorMessage != null) {
                        Spacer(Modifier.height(3.dp))

                        Text(
                            validationError ?: errorMessage ?: "",
                            color = InRed,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // =====================================================
            // SAVE BUTTON
            // =====================================================

            Button(
                onClick = {
                    val parsedInputQuantity = quantity
                        .replace(",", ".")
                        .toDoubleOrNull()

                    val dateFormat = SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                    ).apply {
                        isLenient = false
                    }

                    val validDate = try {
                        val parsedDate = dateFormat.parse(transactionDate)

                        parsedDate != null &&
                                dateFormat.format(parsedDate) == transactionDate
                    } catch (_: Exception) {
                        false
                    }

                    validationError = when {
                        selectedProduct == null ->
                            "Silakan pilih produk."

                        selectedWarehouse == null ->
                            "Silakan pilih gudang tujuan."

                        selectedUnitId == null ->
                            "Silakan pilih satuan barang."

                        selectedUnit == null ->
                            "Data satuan tidak tersedia."

                        isLoadingConversions ->
                            "Tunggu sampai data konversi selesai dimuat."

                        selectedUnitId != selectedProduct?.unitId &&
                                selectedConversion == null ->
                            "Konversi satuan yang dipilih tidak tersedia."

                        parsedInputQuantity == null || parsedInputQuantity <= 0 ->
                            "Jumlah barang harus lebih dari 0."

                        !validDate ->
                            "Tanggal tidak valid. Gunakan format YYYY-MM-DD."

                        else -> null
                    }

                    if (validationError == null) {
                        val product = selectedProduct!!
                        val warehouse = selectedWarehouse!!

                        onSave(
                            StockInRequest(
                                supplierName = supplierName
                                    .trim()
                                    .takeIf { it.isNotBlank() },

                                transactionDate = transactionDate,

                                description = description
                                    .trim()
                                    .takeIf { it.isNotBlank() },

                                details = listOf(
                                    StockInDetailRequest(
                                        productId = product.id,
                                        warehouseId = warehouse.id,
                                        unitId = selectedUnitId!!,
                                        quantity = parsedInputQuantity!!
                                    )
                                )
                            )
                        )
                    }
                },
                enabled = !isSaving &&
                        !isLoadingOptions &&
                        !isLoadingConversions &&
                        products.isNotEmpty() &&
                        warehouses.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = InPink,
                    contentColor = colorScheme.onSecondary
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 1.dp
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = colorScheme.onSecondary,
                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(9.dp))

                    Text("Menyimpan...")
                } else {
                    Text(
                        "Simpan Barang Masuk",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // =====================================================
            // CANCEL BUTTON
            // =====================================================

            OutlinedButton(
                onClick = onBack,
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(49.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = InRoseDark
                ),
                border = BorderStroke(
                    1.dp,
                    InPink
                )
            ) {
                Text(
                    "Batal",
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // =====================================================
    // DATE PICKER DIALOG
    // =====================================================

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.US
                            ).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }

                            transactionDate = formatter.format(Date(millis))
                            validationError = null
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(
                        "Pilih",
                        color = InRoseDark
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        "Batal",
                        color = InMuted
                    )
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = InSurface
            )
        ) {
            DatePicker(
                state = datePickerState
            )
        }
    }
}
