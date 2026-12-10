
package com.example.copera.ui.screens.warehouses

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

internal data class WarehouseProductStock(
    val productName: String,
    val sku: String?,
    val statusQuantities: Map<String, Double>
)

internal data class WarehouseBatchGroup(
    val batchId: Int?,
    val products: List<WarehouseProductStock>
)

internal fun formatWarehouseQuantity(value: Double): String {
    if (!value.isFinite()) return "0"

    val number = BigDecimal.valueOf(value).stripTrailingZeros()

    val formatter = DecimalFormat(
        "#,##0",
        DecimalFormatSymbols(Locale("id", "ID"))
    ).apply {
        isGroupingUsed = true
        minimumFractionDigits = 0
        maximumFractionDigits = maxOf(0, number.scale())
        roundingMode = RoundingMode.UNNECESSARY
    }

    return formatter.format(number)
}
