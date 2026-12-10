
package com.example.copera.ui.screens

import java.math.BigDecimal

internal enum class QcVisualType {
    PENDING,
    AVAILABLE,
    FAILED,
    REINSPECTION
}

internal fun formatDashboardQuantity(value: Float): String {
    if (!value.isFinite()) return "0"

    return try {
        BigDecimal(value.toString())
            .stripTrailingZeros()
            .toPlainString()
    } catch (e: NumberFormatException) {
        "0"
    }
}
