
package com.example.copera.ui.screens.stockouts

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.copera.data.model.StockOutAvailableStockItem
import com.example.copera.data.model.StockOutDetailRequest
import com.example.copera.data.model.StockOutRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================
// COPERA - PASTEL GALAXY DESIGN SYSTEM
// DYNAMIC LIGHT & DARK THEME
// =====================================================

internal val OutBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background

internal val OutSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

internal val OutPink: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

internal val OutPinkSoft: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

internal val OutPinkPale: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)

internal val OutRoseDark: Color
    @Composable get() = MaterialTheme.colorScheme.primary

internal val OutPeach: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

internal val OutPeachDark: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

internal val OutLavender: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

internal val OutLavenderDark: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

internal val OutCream: Color
    @Composable get() = MaterialTheme.colorScheme.surface

internal val OutText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

internal val OutMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

internal val OutBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outline

internal val OutRed: Color
    @Composable get() = MaterialTheme.colorScheme.error

// =====================================================
// DESIGN BRUSHES
// =====================================================

internal val OutButtonBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            listOf(
                colors.secondary,
                colors.primary,
                colors.tertiary
            )
        )
    }

internal val OutCardBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            listOf(
                colors.surfaceVariant,
                colors.surface,
                colors.tertiary.copy(alpha = 0.16f)
            )
        )
    }

internal val OutSoftBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            listOf(
                colors.surfaceVariant.copy(alpha = 0.85f),
                colors.surface,
                colors.tertiary.copy(alpha = 0.12f)
            )
        )
    }

internal val OutIconBrush: Brush
    @Composable get() {
        val colors = MaterialTheme.colorScheme

        return Brush.linearGradient(
            listOf(
                colors.secondary.copy(alpha = 0.8f),
                colors.tertiary.copy(alpha = 0.75f),
                colors.surfaceVariant
            )
        )
    }

// =====================================================
// STOCK OUT FORM DATA
// =====================================================

internal data class StockOutLineDraft(
    val stock: StockOutAvailableStockItem? = null,
    val quantity: String = ""
)

// =====================================================
// STOCK IDENTITY
// =====================================================

internal fun stockIdentity(
    stock: StockOutAvailableStockItem
): String {
    val productId = stock.product_id ?: stock.product?.id
    val warehouseId = stock.warehouse_id ?: stock.warehouse?.id
    val batchId = stock.batch_id ?: stock.batch?.id

    return "$productId-$warehouseId-$batchId"
}

// =====================================================
// TRANSACTION TYPES
// =====================================================

internal val stockOutTransactionTypes = listOf(
    "sale" to "Penjualan",
    "internal_use" to "Penggunaan Internal",
    "supplier_return" to "Retur Pemasok",
    "adjustment" to "Penyesuaian"
)

// =====================================================
// DATE HELPERS
// =====================================================

internal fun currentStockOutDate(): String {
    return SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(Date())
}

internal fun isValidStockOutDate(date: String): Boolean {
    return try {
        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }

        val parsedDate = formatter.parse(date)

        parsedDate != null &&
                formatter.format(parsedDate) == date
    } catch (_: Exception) {
        false
    }
}

// =====================================================
// QUANTITY HELPERS
// =====================================================

internal fun parseStockOutQuantity(value: String): Double? {
    val quantity = value
        .trim()
        .replace(",", ".")
        .toDoubleOrNull()

    return quantity?.takeIf { it.isFinite() }
}

// =====================================================
// VALIDATION RESULT
// =====================================================

internal data class StockOutValidationResult(
    val errorMessage: String? = null,
    val details: List<StockOutDetailRequest> = emptyList()
) {
    val isValid: Boolean
        get() = errorMessage == null && details.isNotEmpty()
}

// =====================================================
// STOCK OUT REQUEST BUILDER
// =====================================================

internal fun buildStockOutRequest(
    itemLines: List<StockOutLineDraft>,
    transactionDate: String,
    selectedType: String,
    reason: String,
    description: String
): StockOutValidationResult {

    // MINIMUM ITEM VALIDATION

    if (itemLines.isEmpty()) {
        return StockOutValidationResult(
            errorMessage = "Tambahkan minimal satu barang."
        )
    }

    // ITEM VALIDATION

    val invalidLineIndex = itemLines.indexOfFirst { line ->
        val stock = line.stock
        val quantity = parseStockOutQuantity(line.quantity)

        stock == null ||
                stock.product?.unit?.id == null ||
                quantity == null ||
                quantity <= 0 ||
                quantity > stock.quantity
    }

    if (invalidLineIndex >= 0) {
        val line = itemLines[invalidLineIndex]
        val stock = line.stock
        val quantity = parseStockOutQuantity(line.quantity)

        val message = when {
            stock == null ->
                "Silakan pilih stok untuk Item ${invalidLineIndex + 1}."

            stock.product?.unit?.id == null ->
                "Satuan dasar Item ${invalidLineIndex + 1} tidak tersedia."

            quantity == null || quantity <= 0 ->
                "Jumlah Item ${invalidLineIndex + 1} harus lebih dari 0."

            quantity > stock.quantity ->
                "Jumlah Item ${invalidLineIndex + 1} melebihi stok tersedia."

            else ->
                "Periksa kembali Item ${invalidLineIndex + 1}."
        }

        return StockOutValidationResult(
            errorMessage = message
        )
    }

    // DUPLICATE STOCK VALIDATION

    val selectedStockIdentities = itemLines.mapNotNull { line ->
        line.stock?.let(::stockIdentity)
    }

    if (
        selectedStockIdentities.size !=
        selectedStockIdentities.distinct().size
    ) {
        return StockOutValidationResult(
            errorMessage = "Stok yang sama tidak boleh dipilih lebih dari satu kali."
        )
    }

    // DATE VALIDATION

    if (!isValidStockOutDate(transactionDate)) {
        return StockOutValidationResult(
            errorMessage = "Tanggal tidak valid. Gunakan format YYYY-MM-DD."
        )
    }

    // TRANSACTION TYPE VALIDATION

    if (selectedType !in stockOutTransactionTypes.map { it.first }) {
        return StockOutValidationResult(
            errorMessage = "Jenis transaksi tidak valid."
        )
    }

    // ADJUSTMENT REASON VALIDATION

    if (selectedType == "adjustment" && reason.isBlank()) {
        return StockOutValidationResult(
            errorMessage = "Alasan penyesuaian wajib diisi."
        )
    }

    // BUILD TRANSACTION DETAILS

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

        val productId = stock.product_id
            ?: product.id

        val quantity = parseStockOutQuantity(line.quantity)
            ?: return@mapNotNull null

        StockOutDetailRequest(
            product_id = productId,
            warehouse_id = warehouseId,
            batch_id = batchId,
            unit_id = unitId,
            quantity = quantity
        )
    }

    // DETAIL COMPLETENESS VALIDATION

    if (details.size != itemLines.size) {
        return StockOutValidationResult(
            errorMessage = "Data salah satu barang tidak lengkap. Periksa pilihan stok."
        )
    }

    return StockOutValidationResult(
        details = details
    )
}

// =====================================================
// REQUEST CREATION
// =====================================================

internal fun createStockOutRequest(
    itemLines: List<StockOutLineDraft>,
    transactionDate: String,
    selectedType: String,
    reason: String,
    description: String
): Result<StockOutRequest> {

    val validation = buildStockOutRequest(
        itemLines = itemLines,
        transactionDate = transactionDate,
        selectedType = selectedType,
        reason = reason,
        description = description
    )

    val error = validation.errorMessage

    if (error != null) {
        return Result.failure(
            IllegalArgumentException(error)
        )
    }

    return Result.success(
        StockOutRequest(
            transaction_date = transactionDate,
            type = selectedType,
            reason = reason.trim().takeIf { it.isNotBlank() },
            description = description.trim().takeIf { it.isNotBlank() },
            details = validation.details
        )
    )
}
