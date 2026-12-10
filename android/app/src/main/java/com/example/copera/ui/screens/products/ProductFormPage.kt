
package com.example.copera.ui.screens.products

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.copera.data.model.InitialStockDetailRequest
import com.example.copera.data.model.InitialStockRequest
import com.example.copera.data.model.Product
import com.example.copera.data.model.ProductCategory
import com.example.copera.data.model.ProductRequest
import com.example.copera.data.model.ProductUnitConversion
import com.example.copera.data.model.UnitData
import com.example.copera.data.model.WarehouseData
import java.math.BigDecimal
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class ProductUnitConversionDraft(
    val id: Int?,
    val unitId: Int,
    val conversionFactor: String
)

private data class InitialStockRowDraft(
    val warehouseId: Int,
    val unitId: Int,
    val quantity: String
)

private fun generateSkuPreview(name: String): String {
    val normalized = Normalizer.normalize(
        name,
        Normalizer.Form.NFD
    )
        .replace("\\p{Mn}+".toRegex(), "")
        .uppercase(Locale.ROOT)
        .replace("[^A-Z0-9\\s]".toRegex(), "")

    val words = normalized.trim()
        .split("\\s+".toRegex())
        .filter { it.isNotBlank() }

    val code = StringBuilder()

    for (word in words) {
        if (code.length >= 3) break
        code.append(word.first())
    }

    for (character in normalized.replace(" ", "")) {
        if (code.length >= 3) break

        if (!code.contains(character)) {
            code.append(character)
        }
    }

    while (code.length < 3) {
        code.append('X')
    }

    return "COP-${code.substring(0, 3)}-001"
}

private fun currentDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}

/**
 * Menghilangkan angka nol yang tidak diperlukan di belakang desimal.
 *
 * Contoh:
 * 1.0       -> 1
 * 10.500    -> 10.5
 * 10.250    -> 10.25
 * 0.0       -> 0
 *
 * Nilai asli tidak diubah untuk kebutuhan perhitungan.
 */
private fun formatQuantity(value: Double): String {
    if (!value.isFinite()) return "0"

    return try {
        BigDecimal.valueOf(value)
            .stripTrailingZeros()
            .toPlainString()
    } catch (e: NumberFormatException) {
        "0"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductFormPage(
    product: Product?,
    categories: List<ProductCategory>,
    units: List<UnitData>,
    unitConversions: List<ProductUnitConversion>,
    warehouses: List<WarehouseData>,
    isLoadingConversions: Boolean,
    conversionLoadError: String,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (
        ProductRequest,
        Uri?,
        Boolean,
        List<ProductUnitConversionDraft>,
        InitialStockRequest?
    ) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val isCreateMode = product == null

    val previewBackground = if (isDark) {
        Brush.linearGradient(
            listOf(colors.surfaceVariant, colors.surface, colors.surfaceVariant)
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFFFF1F3), Color(0xFFF1EAF7), Color(0xFFFFF2E9))
        )
    }

    var currentStep by remember(product?.id) { mutableIntStateOf(1) }

    var name by remember(product?.id) { mutableStateOf(product?.name ?: "") }
    val sku = remember(name, product?.id, product?.sku) {
        if (product != null) product.sku else generateSkuPreview(name)
    }

    var brand by remember(product?.id) { mutableStateOf(product?.brand ?: "") }
    var model by remember(product?.id) { mutableStateOf(product?.model ?: "") }
    var type by remember(product?.id) { mutableStateOf(product?.type ?: "") }
    var color by remember(product?.id) { mutableStateOf(product?.color ?: "") }
    var size by remember(product?.id) { mutableStateOf(product?.size ?: "") }
    var specifications by remember(product?.id) {
        mutableStateOf(product?.specifications ?: "")
    }
    var description by remember(product?.id) {
        mutableStateOf(product?.description ?: "")
    }

    var selectedCategoryId by remember(product?.id) {
        mutableIntStateOf(product?.categoryId ?: categories.firstOrNull()?.id ?: 0)
    }

    LaunchedEffect(categories, product?.id) {
        if (product == null &&
            selectedCategoryId == 0 &&
            categories.isNotEmpty()
        ) {
            selectedCategoryId = categories.first().id
        }
    }

    var selectedUnitId by remember(product?.id) {
        mutableIntStateOf(product?.unitId ?: units.firstOrNull()?.id ?: 0)
    }
    var isActive by remember(product?.id) {
        mutableStateOf(product?.isActive ?: true)
    }

    var imageUri by remember(product?.id) { mutableStateOf<Uri?>(null) }
    var removeImage by remember(product?.id) { mutableStateOf(false) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf("") }

    var conversionDrafts by remember(product?.id, unitConversions) {
        mutableStateOf(
            unitConversions.map {
                ProductUnitConversionDraft(
                    id = it.id,
                    unitId = it.unitId,
                    conversionFactor = formatQuantity(it.conversionFactor)
                )
            }
        )
    }

    var enableInitialStock by remember(product?.id) {
        mutableStateOf(false)
    }
    var supplierName by remember(product?.id) { mutableStateOf("") }
    var stockDate by remember(product?.id) { mutableStateOf(currentDateString()) }
    var stockDescription by remember(product?.id) {
        mutableStateOf("Stok awal saat penambahan produk")
    }
    var stockRows by remember(product?.id) {
        mutableStateOf<List<InitialStockRowDraft>>(emptyList())
    }

    val activeWarehouses = remember(warehouses) {
        warehouses.filter { it.isActive }
    }

    /*
     * Menghubungkan jumlah stok yang diisi pada kartu konversi
     * dengan baris stok awal pertama.
     *
     * Satuan pada baris pertama otomatis mengikuti satuan alternatif
     * yang sedang diisi jumlah stoknya.
     */
    fun updateAlternateInitialStock(
        unitId: Int,
        quantity: String
    ) {
        enableInitialStock = true

        if (stockRows.isEmpty()) {
            val defaultWarehouseId = activeWarehouses.firstOrNull()?.id ?: 0

            stockRows = listOf(
                InitialStockRowDraft(
                    warehouseId = defaultWarehouseId,
                    unitId = unitId,
                    quantity = quantity
                )
            )
        } else {
            stockRows = stockRows.mapIndexed { index, row ->
                if (index == 0) {
                    row.copy(
                        unitId = unitId,
                        quantity = quantity
                    )
                } else {
                    row
                }
            }
        }

        validationMessage = ""
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
            removeImage = false
        }
    }

    val baseUnit = units.find { it.id == selectedUnitId }
    val selectedCategory = categories.find { it.id == selectedCategoryId }
    val hasExistingConversions = product != null && unitConversions.isNotEmpty()

    val stockUnits = remember(units, selectedUnitId, conversionDrafts) {
        val allowedIds = conversionDrafts.map { it.unitId }.toSet() + selectedUnitId
        units.filter { it.id in allowedIds }
    }

    fun validateGeneralInformation(): Boolean {
        return when {
            name.isBlank() -> {
                validationMessage = "Nama produk wajib diisi."
                false
            }
            selectedCategoryId == 0 -> {
                validationMessage = "Pilih kategori produk."
                false
            }
            selectedUnitId == 0 -> {
                validationMessage = "Pilih satuan utama produk."
                false
            }
            else -> {
                validationMessage = ""
                true
            }
        }
    }

    fun validateProductData(): Boolean {
        val invalidFactor = conversionDrafts.any {
            val factor = it.conversionFactor.toDoubleOrNull()
            factor == null || factor <= 0.0
        }

        val duplicateUnits = conversionDrafts.map { it.unitId }.distinct().size !=
                conversionDrafts.size

        return when {
            name.isBlank() -> {
                currentStep = 1
                validationMessage = "Nama produk wajib diisi."
                false
            }
            selectedCategoryId == 0 -> {
                currentStep = 1
                validationMessage = "Pilih kategori produk."
                false
            }
            selectedUnitId == 0 -> {
                currentStep = 1
                validationMessage = "Pilih satuan utama produk."
                false
            }
            isLoadingConversions -> {
                validationMessage = "Tunggu sampai data konversi selesai dimuat."
                false
            }
            conversionLoadError.isNotBlank() -> {
                validationMessage = "Data konversi gagal dimuat. Kembali dan coba lagi."
                false
            }
            conversionDrafts.any { it.unitId == selectedUnitId } -> {
                validationMessage = "Satuan alternatif tidak boleh sama dengan satuan utama."
                false
            }
            duplicateUnits -> {
                validationMessage = "Satuan alternatif tidak boleh duplikat."
                false
            }
            invalidFactor -> {
                validationMessage = "Faktor konversi harus lebih besar dari 0."
                false
            }
            enableInitialStock && activeWarehouses.isEmpty() -> {
                validationMessage = "Belum ada gudang aktif untuk menerima stok awal."
                false
            }
            enableInitialStock && stockDate.isBlank() -> {
                validationMessage = "Tanggal stok awal wajib diisi."
                false
            }
            enableInitialStock && stockRows.isEmpty() -> {
                validationMessage = "Tambahkan minimal satu lokasi stok awal."
                false
            }
            enableInitialStock && stockRows.any {
                it.warehouseId == 0 || it.unitId == 0 ||
                        (it.quantity.toDoubleOrNull() ?: 0.0) <= 0.0
            } -> {
                validationMessage = "Lengkapi gudang, satuan, dan jumlah stok dengan benar."
                false
            }
            enableInitialStock && stockRows.groupBy { it.warehouseId }.any {
                it.value.size > 1
            } -> {
                validationMessage = "Gudang yang sama tidak boleh ditambahkan lebih dari sekali."
                false
            }
            else -> {
                validationMessage = ""
                true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(colors.background, colors.surface))
            )
    ) {
        ProductGalaxyBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            ProductPageHeader(
                title = if (isCreateMode) "Tambah Produk" else "Edit Produk",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            if (currentStep == 1) "Informasi Umum" else "Atribut Produk",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            if (currentStep == 1) {
                                "Tahap 1 dari 2 · Data dasar produk"
                            } else {
                                "Tahap 2 dari 2 · Detail dan pengaturan produk"
                            },
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Text(
                        "$currentStep/2",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(2) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (index < currentStep) colors.primary
                                    else colors.surfaceVariant
                                )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (currentStep == 1) {
                    FormSection(
                        title = "Foto Produk",
                        iconType = GalaxyIconType.IMAGE
                    ) {
                        val previewModel: Any? = when {
                            imageUri != null -> imageUri
                            removeImage -> null
                            else -> product?.imageUrl?.takeIf { it.isNotBlank() }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(previewBackground)
                                .clickable(enabled = !isSaving) {
                                    imagePicker.launch("image/*")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewModel != null) {
                                AsyncImage(
                                    model = previewModel,
                                    contentDescription = "Foto produk",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Ketuk foto untuk mengganti",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.primary.copy(alpha = 0.13f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "+",
                                            fontSize = 42.sp,
                                            fontWeight = FontWeight.Light,
                                            color = colors.primary
                                        )
                                    }

                                    Text(
                                        "Tambah Foto Produk",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface
                                    )

                                    Text(
                                        "Ketuk untuk memilih foto dari galeri",
                                        fontSize = 11.sp,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { imagePicker.launch("image/*") },
                                enabled = !isSaving,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.outline)
                            ) {
                                Text(
                                    if (previewModel == null) "Pilih Foto" else "Ganti Foto",
                                    color = colors.primary
                                )
                            }

                            if (previewModel != null) {
                                OutlinedButton(
                                    onClick = {
                                        imageUri = null
                                        removeImage = true
                                    },
                                    enabled = !isSaving,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        colors.error.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Text("Hapus Foto", color = colors.error)
                                }
                            }
                        }
                    }

                    FormSection(
                        title = "Informasi Umum",
                        iconType = GalaxyIconType.PRODUCT
                    ) {
                        FormLabel("Nama Produk")
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                validationMessage = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSaving,
                            placeholder = { Text("Masukkan nama produk") },
                            singleLine = true,
                            shape = RoundedCornerShape(13.dp),
                            colors = productTextFieldColors()
                        )

                        FormLabel("SKU Produk")
                        OutlinedTextField(
                            value = sku,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            singleLine = true,
                            shape = RoundedCornerShape(13.dp),
                            colors = productTextFieldColors()
                        )
                        Text(
                            "SKU dibuat otomatis dan tidak dapat diubah manual.",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )

                        FormLabel("Kategori")
                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { expanded ->
                                if (!isSaving) {
                                    categoryExpanded = expanded
                                }
                            }
                        ) {
                            OutlinedTextField(
                                value = selectedCategory?.name ?: "Pilih kategori",
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSaving,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp),
                                colors = productTextFieldColors()
                            )

                            ExposedDropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = {
                                    categoryExpanded = false
                                }
                            ) {
                                if (categories.isEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text("Kategori belum tersedia")
                                        },
                                        onClick = {},
                                        enabled = false
                                    )
                                } else {
                                    categories.forEach { category ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(category.name)
                                            },
                                            onClick = {
                                                selectedCategoryId = category.id
                                                categoryExpanded = false
                                                validationMessage = ""
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        FormLabel("Satuan Utama")
                        ExposedDropdownMenuBox(
                            expanded = unitExpanded,
                            onExpandedChange = {
                                if (!hasExistingConversions && !isSaving) {
                                    unitExpanded = !unitExpanded
                                }
                            }
                        ) {
                            OutlinedTextField(
                                value = baseUnit?.let { "${it.name} (${it.symbol})" }
                                    ?: "Pilih satuan",
                                onValueChange = {},
                                readOnly = true,
                                enabled = !hasExistingConversions && !isSaving,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(unitExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp),
                                colors = productTextFieldColors()
                            )
                            ExposedDropdownMenu(
                                expanded = unitExpanded,
                                onDismissRequest = { unitExpanded = false }
                            ) {
                                units.forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text("${unit.name} (${unit.symbol})") },
                                        onClick = {
                                            selectedUnitId = unit.id
                                            unitExpanded = false
                                            validationMessage = ""
                                        }
                                    )
                                }
                            }
                        }

                        if (hasExistingConversions) {
                            Text(
                                "Satuan utama tidak dapat diubah selama produk memiliki data konversi.",
                                fontSize = 11.sp,
                                color = colors.onSurfaceVariant
                            )
                        }

                        FormLabel("Spesifikasi")
                        OutlinedTextField(
                            value = specifications,
                            onValueChange = { specifications = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSaving,
                            placeholder = {
                                Text("Masukkan spesifikasi umum produk (opsional)")
                            },
                            minLines = 2,
                            shape = RoundedCornerShape(13.dp),
                            colors = productTextFieldColors()
                        )
                        Text(
                            "Contoh: bahan, kapasitas, ukuran teknis, atau keterangan spesifikasi lainnya.",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                if (currentStep == 2) {
                    FormSection(
                        title = "Atribut Produk",
                        iconType = GalaxyIconType.DESCRIPTION
                    ) {
                        Text(
                            "Atribut berikut bersifat opsional. Isi sesuai informasi yang tersedia pada produk.",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )

                        @Composable
                        fun attributeField(
                            label: String,
                            value: String,
                            placeholder: String,
                            onValueChange: (String) -> Unit,
                            multiline: Boolean = false
                        ) {
                            FormLabel(label)
                            OutlinedTextField(
                                value = value,
                                onValueChange = onValueChange,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isSaving,
                                placeholder = { Text(placeholder) },
                                singleLine = !multiline,
                                minLines = if (multiline) 3 else 1,
                                shape = RoundedCornerShape(13.dp),
                                colors = productTextFieldColors()
                            )
                        }

                        attributeField("Merek", brand, "Contoh: Yamaha, Honda, NGK", { brand = it })
                        attributeField("Model", model, "Masukkan model produk", { model = it })
                        attributeField("Tipe", type, "Masukkan tipe produk", { type = it })
                        attributeField("Warna", color, "Masukkan warna produk", { color = it })
                        attributeField("Ukuran", size, "Masukkan ukuran produk", { size = it })
                        attributeField(
                            "Deskripsi Produk",
                            description,
                            "Tambahkan deskripsi produk (opsional)",
                            { description = it },
                            multiline = true
                        )
                    }

                    FormSection(
                        title = "Konversi Satuan",
                        iconType = GalaxyIconType.PRODUCT
                    ) {
                        Text(
                            "Tambahkan satuan alternatif dan tentukan jumlah stok yang ingin dimasukkan menggunakan satuan tersebut.",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Satuan Alternatif",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface
                                )
                                Text(
                                    "Satuan tambahan selain satuan utama.",
                                    fontSize = 11.sp,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            TextButton(
                                enabled = !isSaving &&
                                        !isLoadingConversions &&
                                        conversionLoadError.isBlank() &&
                                        units.any { unit ->
                                            unit.id != selectedUnitId &&
                                                    conversionDrafts.none { it.unitId == unit.id }
                                        },
                                onClick = {
                                    val available = units.firstOrNull { unit ->
                                        unit.id != selectedUnitId &&
                                                conversionDrafts.none { it.unitId == unit.id }
                                    }
                                    if (available != null) {
                                        conversionDrafts = conversionDrafts + ProductUnitConversionDraft(
                                            id = null,
                                            unitId = available.id,
                                            conversionFactor = "1"
                                        )
                                    }
                                }
                            ) {
                                Text("+ Tambah")
                            }
                        }

                        when {
                            isLoadingConversions -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Text(
                                        "Memuat konversi satuan...",
                                        fontSize = 12.sp,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            conversionLoadError.isNotBlank() -> {
                                MessageCard(conversionLoadError, isError = true)
                            }
                            conversionDrafts.isEmpty() -> {
                                Text(
                                    "Belum ada satuan alternatif.",
                                    fontSize = 12.sp,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            else -> {
                                conversionDrafts.forEachIndexed { index, draft ->
                                    val availableUnits = units.filter { unit ->
                                        unit.id != selectedUnitId &&
                                                conversionDrafts.withIndex().none { other ->
                                                    other.index != index &&
                                                            other.value.unitId == unit.id
                                                }
                                    }
                                    val selectedAlternate = units.find {
                                        it.id == draft.unitId
                                    }
                                    var expanded by remember(index, draft.unitId) {
                                        mutableStateOf(false)
                                    }

                                    val alternateStockRow = stockRows.firstOrNull {
                                        it.unitId == draft.unitId
                                    }

                                    val alternateStockQuantity =
                                        if (stockRows.firstOrNull()?.unitId == draft.unitId) {
                                            stockRows.first().quantity
                                        } else {
                                            alternateStockRow?.quantity ?: ""
                                        }

                                    val conversionFactor =
                                        draft.conversionFactor.toDoubleOrNull()

                                    val alternateQuantity =
                                        alternateStockQuantity.toDoubleOrNull()

                                    val convertedAlternateStock =
                                        if (
                                            alternateQuantity != null &&
                                            conversionFactor != null &&
                                            conversionFactor > 0.0
                                        ) {
                                            alternateQuantity * conversionFactor
                                        } else {
                                            null
                                        }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(colors.surfaceVariant.copy(alpha = 0.45f))
                                            .padding(11.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "Konversi ${index + 1}",
                                                modifier = Modifier.weight(1f),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.onSurface
                                            )
                                            TextButton(
                                                enabled = !isSaving,
                                                onClick = {
                                                    conversionDrafts =
                                                        conversionDrafts.filterIndexed { i, _ ->
                                                            i != index
                                                        }
                                                }
                                            ) {
                                                Text("Hapus", color = colors.error)
                                            }
                                        }

                                        ExposedDropdownMenuBox(
                                            expanded = expanded,
                                            onExpandedChange = {
                                                if (!isSaving) expanded = !expanded
                                            }
                                        ) {
                                            OutlinedTextField(
                                                value = selectedAlternate?.let {
                                                    "${it.name} (${it.symbol})"
                                                } ?: "Pilih satuan alternatif",
                                                onValueChange = {},
                                                readOnly = true,
                                                enabled = !isSaving,
                                                trailingIcon = {
                                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                                                },
                                                modifier = Modifier
                                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                    .fillMaxWidth(),
                                                shape = RoundedCornerShape(11.dp),
                                                colors = productTextFieldColors()
                                            )
                                            ExposedDropdownMenu(
                                                expanded = expanded,
                                                onDismissRequest = { expanded = false }
                                            ) {
                                                availableUnits.forEach { unit ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text("${unit.name} (${unit.symbol})")
                                                        },
                                                        onClick = {
                                                            conversionDrafts =
                                                                conversionDrafts.mapIndexed { i, old ->
                                                                    if (i == index) {
                                                                        old.copy(unitId = unit.id)
                                                                    } else old
                                                                }
                                                            expanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        FormLabel(
                                            "Isi per 1 ${selectedAlternate?.symbol ?: "satuan"} " +
                                                    "dalam ${baseUnit?.symbol ?: "satuan utama"}"
                                        )
                                        OutlinedTextField(
                                            value = draft.conversionFactor,
                                            onValueChange = { value ->
                                                if (value.matches(
                                                        Regex("^\\d{0,12}(\\.\\d{0,6})?$")
                                                    )
                                                ) {
                                                    conversionDrafts =
                                                        conversionDrafts.mapIndexed { i, old ->
                                                            if (i == index) {
                                                                old.copy(conversionFactor = value)
                                                            } else old
                                                        }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            placeholder = { Text("Contoh: 50") },
                                            singleLine = true,
                                            enabled = !isSaving,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Decimal
                                            ),
                                            shape = RoundedCornerShape(11.dp),
                                            colors = productTextFieldColors()
                                        )

                                        Text(
                                            "1 ${selectedAlternate?.symbol ?: "satuan"} = " +
                                                    "${draft.conversionFactor.ifBlank { "..." }} " +
                                                    (baseUnit?.symbol ?: "satuan utama"),
                                            fontSize = 11.sp,
                                            color = colors.primary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        if (isCreateMode) {
                                            HorizontalDivider(
                                                color = colors.outline.copy(alpha = 0.3f)
                                            )

                                            FormLabel(
                                                "Jumlah Stok Awal " +
                                                        "(${selectedAlternate?.symbol ?: "satuan alternatif"})"
                                            )

                                            OutlinedTextField(
                                                value = alternateStockQuantity,
                                                onValueChange = { value ->
                                                    if (value.matches(
                                                            Regex("^\\d{0,12}(\\.\\d{0,3})?$")
                                                        )
                                                    ) {
                                                        updateAlternateInitialStock(
                                                            unitId = draft.unitId,
                                                            quantity = value
                                                        )
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                enabled = !isSaving,
                                                placeholder = {
                                                    Text(
                                                        "Contoh: 4 " +
                                                                (selectedAlternate?.symbol ?: "satuan")
                                                    )
                                                },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Decimal
                                                ),
                                                shape = RoundedCornerShape(11.dp),
                                                colors = productTextFieldColors()
                                            )

                                            Text(
                                                "Masukkan berapa ${selectedAlternate?.name ?: "satuan alternatif"} " +
                                                        "yang ingin ditambahkan saat produk dibuat.",
                                                fontSize = 10.sp,
                                                color = colors.onSurfaceVariant
                                            )

                                            if (
                                                alternateQuantity != null &&
                                                alternateQuantity > 0.0 &&
                                                convertedAlternateStock != null &&
                                                selectedAlternate != null
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            colors.primary.copy(alpha = 0.08f)
                                                        )
                                                        .padding(11.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        "Total Stok Setelah Konversi",
                                                        fontSize = 11.sp,
                                                        color = colors.onSurfaceVariant
                                                    )

                                                    Text(
                                                        "${formatQuantity(alternateQuantity)} " +
                                                                "${selectedAlternate.symbol} = " +
                                                                "${formatQuantity(convertedAlternateStock)} " +
                                                                "${baseUnit?.symbol ?: "satuan utama"}",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isCreateMode) {
                        FormSection(
                            title = "Stok Awal Produk",
                            iconType = GalaxyIconType.PRODUCT
                        ) {
                            Text(
                                "Opsional. Kamu dapat langsung mencatat stok produk di satu atau beberapa gudang. Stok yang ditambahkan akan menunggu pemeriksaan QC.",
                                fontSize = 11.sp,
                                color = colors.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Tambahkan stok awal",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        if (enableInitialStock) {
                                            "Stok awal akan dicatat saat produk dibuat."
                                        } else {
                                            "Produk dibuat tanpa pencatatan stok."
                                        },
                                        fontSize = 11.sp,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = enableInitialStock,
                                    onCheckedChange = { enabled ->
                                        enableInitialStock = enabled
                                        if (enabled && stockRows.isEmpty() &&
                                            activeWarehouses.isNotEmpty()
                                        ) {
                                            stockRows = listOf(
                                                InitialStockRowDraft(
                                                    warehouseId = activeWarehouses.first().id,
                                                    unitId = selectedUnitId,
                                                    quantity = ""
                                                )
                                            )
                                        }
                                    },
                                    enabled = !isSaving
                                )
                            }

                            if (enableInitialStock) {
                                HorizontalDivider(
                                    color = colors.outline.copy(alpha = 0.35f)
                                )

                                FormLabel("Nama Supplier (opsional)")
                                OutlinedTextField(
                                    value = supplierName,
                                    onValueChange = { supplierName = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isSaving,
                                    placeholder = { Text("Masukkan nama supplier") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(13.dp),
                                    colors = productTextFieldColors()
                                )

                                FormLabel("Tanggal Stok Awal")
                                OutlinedTextField(
                                    value = stockDate,
                                    onValueChange = { stockDate = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isSaving,
                                    placeholder = { Text("YYYY-MM-DD") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(13.dp),
                                    colors = productTextFieldColors()
                                )
                                Text(
                                    "Gunakan format tanggal YYYY-MM-DD.",
                                    fontSize = 11.sp,
                                    color = colors.onSurfaceVariant
                                )

                                FormLabel("Keterangan")
                                OutlinedTextField(
                                    value = stockDescription,
                                    onValueChange = { stockDescription = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isSaving,
                                    placeholder = { Text("Keterangan stok awal") },
                                    minLines = 2,
                                    shape = RoundedCornerShape(13.dp),
                                    colors = productTextFieldColors()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Lokasi Stok",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface
                                    )
                                    TextButton(
                                        enabled = !isSaving &&
                                                activeWarehouses.size > stockRows.size,
                                        onClick = {
                                            val usedIds = stockRows.map { it.warehouseId }.toSet()
                                            val nextWarehouse = activeWarehouses.firstOrNull {
                                                it.id !in usedIds
                                            }
                                            if (nextWarehouse != null) {
                                                stockRows = stockRows + InitialStockRowDraft(
                                                    warehouseId = nextWarehouse.id,
                                                    unitId = selectedUnitId,
                                                    quantity = ""
                                                )
                                            }
                                        }
                                    ) {
                                        Text("+ Tambah Gudang")
                                    }
                                }

                                if (activeWarehouses.isEmpty()) {
                                    MessageCard(
                                        "Belum ada gudang aktif. Aktifkan atau tambahkan gudang terlebih dahulu.",
                                        isError = true
                                    )
                                }

                                stockRows.forEachIndexed { index, row ->
                                    var warehouseExpanded by remember(index, row.warehouseId) {
                                        mutableStateOf(false)
                                    }
                                    var stockUnitExpanded by remember(index, row.unitId) {
                                        mutableStateOf(false)
                                    }

                                    val selectedStockUnit = stockUnits.find {
                                        it.id == row.unitId
                                    }

                                    val stockConversionFactor = if (
                                        row.unitId == selectedUnitId
                                    ) {
                                        1.0
                                    } else {
                                        conversionDrafts.firstOrNull {
                                            it.unitId == row.unitId
                                        }?.conversionFactor?.toDoubleOrNull()
                                    }

                                    val enteredQuantity = row.quantity.toDoubleOrNull()

                                    val convertedQuantity = if (
                                        enteredQuantity != null &&
                                        stockConversionFactor != null &&
                                        stockConversionFactor > 0.0
                                    ) {
                                        enteredQuantity * stockConversionFactor
                                    } else {
                                        null
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(colors.surfaceVariant.copy(alpha = 0.45f))
                                            .padding(11.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "Lokasi ${index + 1}",
                                                modifier = Modifier.weight(1f),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.onSurface
                                            )
                                            if (stockRows.size > 1) {
                                                TextButton(
                                                    enabled = !isSaving,
                                                    onClick = {
                                                        stockRows =
                                                            stockRows.filterIndexed { i, _ ->
                                                                i != index
                                                            }
                                                    }
                                                ) {
                                                    Text("Hapus", color = colors.error)
                                                }
                                            }
                                        }

                                        FormLabel("Gudang")
                                        ExposedDropdownMenuBox(
                                            expanded = warehouseExpanded,
                                            onExpandedChange = {
                                                if (!isSaving) {
                                                    warehouseExpanded = !warehouseExpanded
                                                }
                                            }
                                        ) {
                                            OutlinedTextField(
                                                value = activeWarehouses.find {
                                                    it.id == row.warehouseId
                                                }?.let { "${it.name} (${it.code})" }
                                                    ?: "Pilih gudang",
                                                onValueChange = {},
                                                readOnly = true,
                                                enabled = !isSaving,
                                                trailingIcon = {
                                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                                        warehouseExpanded
                                                    )
                                                },
                                                modifier = Modifier
                                                    .menuAnchor(
                                                        MenuAnchorType.PrimaryNotEditable
                                                    )
                                                    .fillMaxWidth(),
                                                shape = RoundedCornerShape(11.dp),
                                                colors = productTextFieldColors()
                                            )
                                            ExposedDropdownMenu(
                                                expanded = warehouseExpanded,
                                                onDismissRequest = {
                                                    warehouseExpanded = false
                                                }
                                            ) {
                                                activeWarehouses
                                                    .filter { warehouse ->
                                                        warehouse.id == row.warehouseId ||
                                                                stockRows.withIndex().none { other ->
                                                                    other.index != index &&
                                                                            other.value.warehouseId == warehouse.id
                                                                }
                                                    }
                                                    .forEach { warehouse ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text("${warehouse.name} (${warehouse.code})")
                                                            },
                                                            onClick = {
                                                                stockRows =
                                                                    stockRows.mapIndexed { i, old ->
                                                                        if (i == index) {
                                                                            old.copy(
                                                                                warehouseId = warehouse.id
                                                                            )
                                                                        } else old
                                                                    }
                                                                warehouseExpanded = false
                                                            }
                                                        )
                                                    }
                                            }
                                        }

                                        FormLabel("Satuan Stok")
                                        ExposedDropdownMenuBox(
                                            expanded = stockUnitExpanded,
                                            onExpandedChange = {
                                                if (!isSaving) {
                                                    stockUnitExpanded = !stockUnitExpanded
                                                }
                                            }
                                        ) {
                                            OutlinedTextField(
                                                value = selectedStockUnit?.let {
                                                    "${it.name} (${it.symbol})"
                                                } ?: "Pilih satuan",
                                                onValueChange = {},
                                                readOnly = true,
                                                enabled = !isSaving,
                                                trailingIcon = {
                                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                                        stockUnitExpanded
                                                    )
                                                },
                                                modifier = Modifier
                                                    .menuAnchor(
                                                        MenuAnchorType.PrimaryNotEditable
                                                    )
                                                    .fillMaxWidth(),
                                                shape = RoundedCornerShape(11.dp),
                                                colors = productTextFieldColors()
                                            )
                                            ExposedDropdownMenu(
                                                expanded = stockUnitExpanded,
                                                onDismissRequest = {
                                                    stockUnitExpanded = false
                                                }
                                            ) {
                                                stockUnits.forEach { unit ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text("${unit.name} (${unit.symbol})")
                                                        },
                                                        onClick = {
                                                            stockRows =
                                                                stockRows.mapIndexed { i, old ->
                                                                    if (i == index) {
                                                                        old.copy(unitId = unit.id)
                                                                    } else old
                                                                }
                                                            stockUnitExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        FormLabel(
                                            "Jumlah ${selectedStockUnit?.name ?: "Stok"}"
                                        )
                                        OutlinedTextField(
                                            value = row.quantity,
                                            onValueChange = { value ->
                                                if (value.matches(
                                                        Regex("^\\d{0,12}(\\.\\d{0,3})?$")
                                                    )
                                                ) {
                                                    stockRows =
                                                        stockRows.mapIndexed { i, old ->
                                                            if (i == index) {
                                                                old.copy(quantity = value)
                                                            } else old
                                                        }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !isSaving,
                                            placeholder = {
                                                Text(
                                                    "Masukkan jumlah " +
                                                            (selectedStockUnit?.name ?: "stok")
                                                )
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Decimal
                                            ),
                                            shape = RoundedCornerShape(11.dp),
                                            colors = productTextFieldColors()
                                        )

                                        if (enteredQuantity != null && enteredQuantity > 0.0) {
                                            if (
                                                convertedQuantity != null &&
                                                selectedStockUnit != null
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            colors.primary.copy(alpha = 0.08f)
                                                        )
                                                        .padding(11.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        "Hasil Konversi Stok",
                                                        fontSize = 11.sp,
                                                        color = colors.onSurfaceVariant
                                                    )

                                                    Text(
                                                        "${formatQuantity(enteredQuantity)} " +
                                                                "${selectedStockUnit.symbol} = " +
                                                                "${formatQuantity(convertedQuantity)} " +
                                                                "${baseUnit?.symbol ?: "satuan utama"}",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.primary
                                                    )

                                                    if (row.unitId != selectedUnitId) {
                                                        Text(
                                                            "${formatQuantity(enteredQuantity)} × " +
                                                                    "${formatQuantity(stockConversionFactor!!)} " +
                                                                    "${baseUnit?.symbol ?: ""} per " +
                                                                    "${selectedStockUnit.symbol}",
                                                            fontSize = 10.sp,
                                                            color = colors.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            } else {
                                                Text(
                                                    "Faktor konversi satuan ini belum diisi dengan benar.",
                                                    fontSize = 11.sp,
                                                    color = colors.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    FormSection(
                        title = "Status Produk",
                        iconType = GalaxyIconType.ACTIVE
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                GalaxyIcon(
                                    if (isActive) GalaxyIconType.ACTIVE
                                    else GalaxyIconType.INACTIVE,
                                    modifier = Modifier.size(32.dp),
                                    accent = if (isActive) colors.tertiary else colors.error
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        "Status Produk",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        if (isActive) "Produk dapat digunakan"
                                        else "Produk dalam keadaan nonaktif",
                                        fontSize = 11.sp,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = isActive,
                                onCheckedChange = { isActive = it },
                                enabled = !isSaving
                            )
                        }
                    }

                    FormSection(
                        title = "Ringkasan Produk",
                        iconType = GalaxyIconType.DESCRIPTION
                    ) {
                        Text(
                            "Periksa kembali informasi produk sebelum disimpan.",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )
                        SummaryItem("Nama Produk", name.ifBlank { "-" })
                        SummaryItem("SKU", sku.ifBlank { "-" })
                        SummaryItem("Kategori", selectedCategory?.name ?: "-")
                        SummaryItem(
                            "Satuan Utama",
                            baseUnit?.let { "${it.name} (${it.symbol})" } ?: "-"
                        )
                        SummaryItem("Merek", brand.ifBlank { "-" })
                        SummaryItem("Model", model.ifBlank { "-" })
                        SummaryItem("Tipe", type.ifBlank { "-" })
                        SummaryItem("Warna", color.ifBlank { "-" })
                        SummaryItem("Ukuran", size.ifBlank { "-" })
                        SummaryItem(
                            "Konversi Satuan",
                            if (conversionDrafts.isEmpty()) {
                                "Tidak ada"
                            } else {
                                "${conversionDrafts.size} satuan alternatif"
                            }
                        )
                        if (isCreateMode) {
                            SummaryItem(
                                "Stok Awal",
                                if (enableInitialStock) {
                                    "${stockRows.size} lokasi gudang"
                                } else {
                                    "Tidak ditambahkan"
                                }
                            )
                        }
                        SummaryItem("Status", if (isActive) "Aktif" else "Nonaktif")
                    }
                }

                if (validationMessage.isNotBlank()) {
                    MessageCard(validationMessage, isError = true)
                }

                Spacer(Modifier.height(5.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surface,
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentStep == 1) {
                        OutlinedButton(
                            onClick = onBack,
                            enabled = !isSaving,
                            modifier = Modifier.weight(0.8f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.outline)
                        ) {
                            Text("Batal", color = colors.onSurface)
                        }

                        Button(
                            onClick = {
                                if (validateGeneralInformation()) {
                                    currentStep = 2
                                    validationMessage = ""
                                }
                            },
                            enabled = !isSaving,
                            modifier = Modifier.weight(1.2f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text("Selanjutnya", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                currentStep = 1
                                validationMessage = ""
                            },
                            enabled = !isSaving,
                            modifier = Modifier.weight(0.8f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.outline)
                        ) {
                            Text("Kembali", color = colors.onSurface)
                        }

                        Button(
                            onClick = {
                                if (validateProductData()) {
                                    val initialStock = if (
                                        isCreateMode && enableInitialStock
                                    ) {
                                        InitialStockRequest(
                                            supplierName = supplierName.trim().ifBlank { null },
                                            transactionDate = stockDate.trim(),
                                            description = stockDescription.trim()
                                                .ifBlank { null },
                                            details = stockRows.map {
                                                InitialStockDetailRequest(
                                                    warehouseId = it.warehouseId,
                                                    unitId = it.unitId,
                                                    quantity = it.quantity.toDouble()
                                                )
                                            }
                                        )
                                    } else {
                                        null
                                    }

                                    onSave(
                                        ProductRequest(
                                            categoryId = selectedCategoryId,
                                            unitId = selectedUnitId,
                                            sku = sku.trim(),
                                            name = name.trim(),
                                            brand = brand.trim().ifBlank { null },
                                            model = model.trim().ifBlank { null },
                                            type = type.trim().ifBlank { null },
                                            color = color.trim().ifBlank { null },
                                            size = size.trim().ifBlank { null },
                                            specifications = specifications.trim()
                                                .ifBlank { null },
                                            description = description.trim()
                                                .ifBlank { null },
                                            isActive = isActive
                                        ),
                                        imageUri,
                                        removeImage,
                                        conversionDrafts,
                                        initialStock
                                    )
                                }
                            },
                            enabled = !isSaving,
                            modifier = Modifier.weight(1.2f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(19.dp),
                                    color = colors.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Simpan Produk", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryItem(
    label: String,
    value: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(label, fontSize = 11.sp, color = colors.onSurfaceVariant)
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface
        )
        HorizontalDivider(color = colors.outline.copy(alpha = 0.35f))
    }
}
