
package com.example.copera.ui.screens.stockadjustments

import com.example.copera.data.model.StockOutAvailableStockItem
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

internal data class AdjustmentLineDraft(
    val stock: StockOutAvailableStockItem? = null,
    val physicalQuantity: String = ""
)

internal fun adjustmentStockIdentity(
    stock: StockOutAvailableStockItem
): String {
    val productId = stock.product_id ?: stock.product?.id
    val warehouseId = stock.warehouse_id ?: stock.warehouse?.id
    val batchId = stock.batch_id ?: stock.batch?.id

    return "$productId-$warehouseId-$batchId"
}

internal fun formatAdjustmentQuantity(value: Number?): String {
    if (value == null) return "0"

    val normalized = value.toString()
        .toBigDecimalOrNull()
        ?.stripTrailingZeros()
        ?: return "0"

    val formatter = DecimalFormat(
        "#,##0",
        DecimalFormatSymbols(Locale("id", "ID"))
    ).apply {
        isGroupingUsed = true
        minimumFractionDigits = 0
        maximumFractionDigits = maxOf(0, normalized.scale())
        roundingMode = RoundingMode.UNNECESSARY
    }

    return formatter.format(normalized)
}

internal fun adjustmentText(
    value: String?,
    fallback: String = "-"
): String {
    return value
        ?.takeIf {
            it.isNotBlank() && !it.equals("null", ignoreCase = true)
        }
        ?: fallback
}
